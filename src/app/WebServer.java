package app;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import db.DbErrors;
import db.EnrollmentDAO;
import db.ReportDAO;
import db.StudentDAO;
import ds.AVLTree;
import model.Student;
import service.StudentException;
import service.StudentService;
import util.Benchmark;
import util.Json;
import util.ReportTable;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * The browser front end: a small web server built into the JDK (no libraries).
 *
 *   GET  /            the page, web/index.html
 *   GET  /api/...     read data as JSON
 *   POST /api/...     change data (form-encoded body)
 *
 * It uses the very same StudentService, AVL trees and DAOs as the console menu.
 *
 * Safety: it listens on 127.0.0.1 only (nobody else on the network can reach
 * it), rejects requests whose Host header is not localhost (blocks DNS
 * rebinding), and POSTs must carry a custom header that a web page on another
 * site cannot send (blocks cross-site form posts).
 *
 * Requests are handled one at a time (default executor), so the service and
 * the single JDBC connection never see two threads at once.
 */
public class WebServer {

    private final StudentService service;
    private final StudentDAO dao;
    private final ReportDAO reports;          // null in offline mode
    private final EnrollmentDAO enrollments;  // null in offline mode
    private final boolean offline;
    private final String modeLabel;
    private final Path pageFile = Paths.get("web", "index.html");

    private HttpServer server;
    private Set<String> allowedHosts = new HashSet<String>();

    public WebServer(StudentService service, StudentDAO dao, ReportDAO reports,
                     EnrollmentDAO enrollments, boolean offline, String modeLabel) {
        this.service = service;
        this.dao = dao;
        this.reports = reports;
        this.enrollments = enrollments;
        this.offline = offline;
        this.modeLabel = modeLabel;
    }

    public void start(int port) throws IOException {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getByName("127.0.0.1"), port), 0);
        allowedHosts.add("localhost:" + port);
        allowedHosts.add("127.0.0.1:" + port);
        server.createContext("/", ex -> route(ex));
        server.setExecutor(null);
        server.start();
    }

    // ------------------------------------------------------------------
    // Routing
    // ------------------------------------------------------------------

    private void route(HttpExchange ex) throws IOException {
        try {
            String host = ex.getRequestHeaders().getFirst("Host");
            if (host == null || !allowedHosts.contains(host.toLowerCase())) {
                send(ex, 403, "text/plain; charset=utf-8", "Forbidden");
                return;
            }
            String path = ex.getRequestURI().getPath();
            if (!path.startsWith("/api/")) {
                servePage(ex, path);
                return;
            }
            boolean post = "POST".equals(ex.getRequestMethod());
            if (post && !"StudentUI".equals(ex.getRequestHeaders().getFirst("X-Requested-With"))) {
                send(ex, 403, "text/plain; charset=utf-8", "Forbidden");
                return;
            }
            Map<String, String> p = params(ex, post);
            send(ex, 200, "application/json; charset=utf-8", api(path.substring(5), post, p));
        } catch (StudentException e) {
            error(ex, 400, e.getMessage());
        } catch (java.sql.SQLException e) {
            error(ex, 400, DbErrors.friendly(e));
        } catch (NumberFormatException e) {
            error(ex, 400, "Please enter a valid number.");
        } catch (IllegalArgumentException e) {
            error(ex, 400, e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            error(ex, 500, "Internal error: " + e);
        }
    }

    private String api(String name, boolean post, Map<String, String> p) throws Exception {
        switch (name) {
            case "info":       return info();
            case "students":   return studentsJson(service.allSorted());
            case "student":    return findOne(p);
            case "range":      return range(p);
            case "top":        return studentsJson(service.topByCgpa(clamp(Integer.parseInt(get(p, "n")), 1, 100)));
            case "tree":       return tree(p);
            case "reports":    return report(p);
            case "courses":    return tableJson(needDb().listCourses());
            case "benchmark":  return benchmark();

            case "add": {
                requirePost(post);
                Student s = service.addStudent(fromParams(p));
                return changed(s);
            }
            case "update": {
                requirePost(post);
                Student s = service.updateStudent(fromParams(p));
                return changed(s);
            }
            case "delete": {
                requirePost(post);
                service.deleteStudent(get(p, "roll"));
                return changed(null);
            }
            case "reload": {
                requirePost(post);
                int n = service.loadFromDatabase();
                return "{\"ok\":true,\"count\":" + n + "}";
            }
            case "course": {
                requirePost(post);
                needDb().addCourse(get(p, "id").toUpperCase(), get(p, "name"), Integer.parseInt(get(p, "credits")));
                return "{\"ok\":true}";
            }
            case "enroll": {
                requirePost(post);
                String roll = StudentService.normalizeRoll(get(p, "roll"));
                if (!service.exists(roll)) throw new StudentException("Roll number " + roll + " does not exist.");
                String m = get(p, "marks");
                needDb().enroll(roll, get(p, "course").toUpperCase(), m.isEmpty() ? null : Double.valueOf(m));
                return "{\"ok\":true}";
            }
            case "marks": {
                requirePost(post);
                boolean done = needDb().updateMarks(StudentService.normalizeRoll(get(p, "roll")),
                        get(p, "course").toUpperCase(), Double.parseDouble(get(p, "marks")));
                if (!done) throw new StudentException("That student is not enrolled in that course.");
                return "{\"ok\":true}";
            }
            default:
                throw new IllegalArgumentException("Unknown request: " + name);
        }
    }

    // ------------------------------------------------------------------
    // API handlers
    // ------------------------------------------------------------------

    private String info() {
        List<Student> all = service.allSorted();
        double sum = 0;
        Map<String, double[]> byBranch = new TreeMap<String, double[]>();   // {count, sum of cgpa}
        for (Student s : all) {
            sum += s.getCgpa();
            double[] b = byBranch.get(s.getBranch());
            if (b == null) {
                b = new double[2];
                byBranch.put(s.getBranch(), b);
            }
            b[0]++;
            b[1] += s.getCgpa();
        }
        int n = all.size();
        StringBuilder sb = new StringBuilder();
        sb.append("{\"mode\":").append(Json.quote(modeLabel))
          .append(",\"offline\":").append(offline)
          .append(",\"count\":").append(n)
          .append(",\"avgCgpa\":").append(Json.number(n == 0 ? 0 : Math.round(sum / n * 100.0) / 100.0))
          .append(",\"idHeight\":").append(service.getIdIndex().height())
          .append(",\"cgpaHeight\":").append(service.getCgpaIndex().height())
          .append(",\"minHeight\":").append(AVLTree.minPossibleHeight(n))
          .append(",\"maxHeight\":").append(AVLTree.maxPossibleHeight(n))
          .append(",\"branches\":[");
        boolean first = true;
        for (Map.Entry<String, double[]> e : byBranch.entrySet()) {
            if (!first) sb.append(',');
            first = false;
            double[] b = e.getValue();
            sb.append("{\"branch\":").append(Json.quote(e.getKey()))
              .append(",\"count\":").append((int) b[0])
              .append(",\"avg\":").append(Json.number(Math.round(b[1] / b[0] * 100.0) / 100.0)).append('}');
        }
        sb.append("],\"top\":").append(studentsJson(service.topByCgpa(5))).append('}');
        return sb.toString();
    }

    private String findOne(Map<String, String> p) {
        Student s = service.findByRoll(get(p, "roll"));
        AVLTree<String, Student> t = service.getIdIndex();
        return "{\"found\":" + (s != null)
                + ",\"student\":" + (s == null ? "null" : studentJson(s))
                + ",\"steps\":" + t.getLastSearchSteps()
                + ",\"size\":" + t.size()
                + ",\"height\":" + t.height() + "}";
    }

    private String range(Map<String, String> p) throws StudentException {
        if ("roll".equals(get(p, "type"))) {
            return studentsJson(service.rangeByRoll(get(p, "from"), get(p, "to")));
        }
        double lo = Double.parseDouble(get(p, "lo"));
        double hi = Double.parseDouble(get(p, "hi"));
        if (lo > hi) {
            double t = lo;
            lo = hi;
            hi = t;
        }
        return studentsJson(service.rangeByCgpa(lo, hi));
    }

    private String tree(Map<String, String> p) {
        boolean byCgpa = "cgpa".equals(get(p, "index"));
        AVLTree<?, ?> t = byCgpa ? service.getCgpaIndex() : service.getIdIndex();
        String d = get(p, "depth");
        int depth = clamp(d.isEmpty() ? 5 : Integer.parseInt(d), 1, 8);
        int n = t.size();
        return "{\"index\":" + Json.quote(byCgpa ? "cgpa" : "id")
                + ",\"size\":" + n
                + ",\"height\":" + t.height()
                + ",\"minHeight\":" + AVLTree.minPossibleHeight(n)
                + ",\"maxHeight\":" + AVLTree.maxPossibleHeight(n)
                + ",\"ll\":" + t.getLlRotations()
                + ",\"rr\":" + t.getRrRotations()
                + ",\"lr\":" + t.getLrRotations()
                + ",\"rl\":" + t.getRlRotations()
                + ",\"valid\":" + t.checkInvariants()
                + ",\"depth\":" + depth
                + ",\"tree\":" + t.toJson(depth) + "}";
    }

    private String report(Map<String, String> p) throws java.sql.SQLException {
        if (reports == null) {
            throw new IllegalArgumentException("SQL reports need the database. Start the program without --offline.");
        }
        ReportTable t;
        switch (get(p, "id")) {
            case "1": t = reports.topStudents(clamp(Integer.parseInt(get(p, "n")), 1, 100)); break;
            case "2": t = reports.courseAverages(); break;
            case "3": t = reports.studentsInCourse(get(p, "course").toUpperCase()); break;
            case "4": t = reports.branchSummary(Integer.parseInt(get(p, "min"))); break;
            case "5": t = reports.aboveAverage(); break;
            case "6": t = reports.transcript(StudentService.normalizeRoll(get(p, "roll"))); break;
            case "7": t = reports.performanceView(); break;
            default:  throw new IllegalArgumentException("Unknown report.");
        }
        return tableJson(t);
    }

    private String benchmark() throws java.sql.SQLException {
        StringBuilder sb = new StringBuilder("{\"memory\":[");
        boolean first = true;
        for (Benchmark.MemoryRow r : Benchmark.measureInMemory()) {
            if (!first) sb.append(',');
            first = false;
            sb.append("{\"n\":").append(r.n)
              .append(",\"avlHeight\":").append(r.avlHeight)
              .append(",\"bstHeight\":").append(r.bstHeight)
              .append(",\"avlNs\":").append(Json.number(Math.round(r.avlNs)))
              .append(",\"bstNs\":").append(Json.number(Math.round(r.bstNs)))
              .append(",\"listNs\":").append(Json.number(Math.round(r.listNs))).append('}');
        }
        sb.append("],\"sql\":");
        double[] s = offline ? null : Benchmark.measureSql(service, dao);
        if (s == null) {
            sb.append("null");
        } else {
            sb.append("{\"avlUs\":").append(Json.number(Math.round(s[0]) / 1000.0))
              .append(",\"sqlUs\":").append(Json.number(Math.round(s[1]) / 1000.0))
              .append(",\"keys\":").append((int) s[2]).append('}');
        }
        return sb.append('}').toString();
    }

    /** Reply after add / update / delete: current tree numbers so the page can show them. */
    private String changed(Student s) {
        AVLTree<String, Student> t = service.getIdIndex();
        return "{\"ok\":true,\"student\":" + (s == null ? "null" : studentJson(s))
                + ",\"size\":" + t.size() + ",\"height\":" + t.height()
                + ",\"rotations\":" + (t.getLlRotations() + t.getRrRotations() + t.getLrRotations() + t.getRlRotations())
                + "}";
    }

    // ------------------------------------------------------------------
    // JSON building
    // ------------------------------------------------------------------

    private static String studentJson(Student s) {
        return "{\"roll\":" + Json.quote(s.getRollNo())
                + ",\"name\":" + Json.quote(s.getName())
                + ",\"email\":" + Json.quote(s.getEmail())
                + ",\"branch\":" + Json.quote(s.getBranch())
                + ",\"cgpa\":" + Json.number(s.getCgpa()) + "}";
    }

    private static String studentsJson(List<Student> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(studentJson(list.get(i)));
        }
        return sb.append(']').toString();
    }

    private static String tableJson(ReportTable t) {
        StringBuilder sb = new StringBuilder("{\"headers\":[");
        String[] h = t.getHeaders();
        for (int i = 0; i < h.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(Json.quote(h[i]));
        }
        sb.append("],\"rows\":[");
        List<String[]> rows = t.getRows();
        for (int r = 0; r < rows.size(); r++) {
            if (r > 0) sb.append(',');
            sb.append('[');
            String[] row = rows.get(r);
            for (int c = 0; c < row.length; c++) {
                if (c > 0) sb.append(',');
                sb.append(Json.quote(row[c]));
            }
            sb.append(']');
        }
        return sb.append("],\"sql\":").append(Json.quote(t.getSql())).append('}').toString();
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private Student fromParams(Map<String, String> p) {
        return new Student(get(p, "roll"), get(p, "name"), get(p, "email"), get(p, "branch"),
                Double.parseDouble(get(p, "cgpa").trim()));
    }

    private EnrollmentDAO needDb() {
        if (enrollments == null) {
            throw new IllegalArgumentException("This needs the database. Start the program without --offline.");
        }
        return enrollments;
    }

    private static void requirePost(boolean post) {
        if (!post) throw new IllegalArgumentException("This action must be sent as POST.");
    }

    private static String get(Map<String, String> p, String key) {
        String v = p.get(key);
        return v == null ? "" : v.trim();
    }

    private static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    private Map<String, String> params(HttpExchange ex, boolean post) throws IOException {
        Map<String, String> m = new HashMap<String, String>();
        parseForm(ex.getRequestURI().getRawQuery(), m);
        if (post) {
            InputStream in = ex.getRequestBody();
            ByteArrayOutputStream buf = new ByteArrayOutputStream();
            byte[] chunk = new byte[4096];
            int n;
            while ((n = in.read(chunk)) > 0) {
                buf.write(chunk, 0, n);
                if (buf.size() > 100000) throw new IllegalArgumentException("Request too large.");
            }
            parseForm(new String(buf.toByteArray(), StandardCharsets.UTF_8), m);
        }
        return m;
    }

    private static void parseForm(String text, Map<String, String> into) throws IOException {
        if (text == null || text.isEmpty()) return;
        for (String pair : text.split("&")) {
            int i = pair.indexOf('=');
            String k = URLDecoder.decode(i < 0 ? pair : pair.substring(0, i), "UTF-8");
            String v = i < 0 ? "" : URLDecoder.decode(pair.substring(i + 1), "UTF-8");
            into.put(k, v);
        }
    }

    private void servePage(HttpExchange ex, String path) throws IOException {
        if (!path.equals("/") && !path.equals("/index.html")) {
            send(ex, 404, "text/plain; charset=utf-8", "Not found");
            return;
        }
        if (!Files.exists(pageFile)) {
            send(ex, 500, "text/plain; charset=utf-8",
                    "web/index.html not found. Start the program from the project folder (the one that contains the web folder).");
            return;
        }
        byte[] page = Files.readAllBytes(pageFile);
        send(ex, 200, "text/html; charset=utf-8", page);
    }

    private void error(HttpExchange ex, int code, String message) throws IOException {
        send(ex, code, "application/json; charset=utf-8", "{\"error\":" + Json.quote(message) + "}");
    }

    private void send(HttpExchange ex, int code, String type, String body) throws IOException {
        send(ex, code, type, body.getBytes(StandardCharsets.UTF_8));
    }

    private void send(HttpExchange ex, int code, String type, byte[] body) throws IOException {
        ex.getResponseHeaders().set("Content-Type", type);
        ex.getResponseHeaders().set("Cache-Control", "no-store");
        ex.sendResponseHeaders(code, body.length);
        OutputStream out = ex.getResponseBody();
        out.write(body);
        out.close();
    }
}
