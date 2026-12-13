package app;

import db.DBConnection;
import db.DbErrors;
import db.EnrollmentDAO;
import db.InMemoryStudentDAO;
import db.JdbcStudentDAO;
import db.ReportDAO;
import db.SampleData;
import db.StudentDAO;
import ds.AVLTree;
import model.Student;
import service.StudentException;
import service.StudentService;
import util.Benchmark;
import util.Text;

import java.io.IOException;
import java.net.BindException;
import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Menu-driven console front end.
 *
 *   java -cp "out;lib/*" app.Main              (Oracle or MySQL, Windows)
 *   java -cp "out:lib/*" app.Main              (Oracle or MySQL, Linux / macOS)
 *   java -cp out app.Main --offline            (demo with no database)
 *
 * Add --web to open the browser interface instead of the menu (http://localhost:8080):
 *   java -cp "out;lib/*" app.Main --web [--port=9000] [--no-browser] [--offline]
 */
public class Main {

    private static final Scanner IN = new Scanner(System.in);

    private static StudentService service;
    private static StudentDAO dao;
    private static ReportDAO reports;
    private static EnrollmentDAO enrollments;
    private static boolean offline;
    private static boolean webRunning;

    public static void main(String[] args) {
        boolean web = false;
        boolean noBrowser = false;
        int port = 8080;
        for (String a : args) {
            if ("--offline".equalsIgnoreCase(a)) {
                offline = true;
            } else if ("--web".equalsIgnoreCase(a)) {
                web = true;
            } else if ("--no-browser".equalsIgnoreCase(a)) {
                noBrowser = true;
            } else if (a.toLowerCase().startsWith("--port=")) {
                try {
                    port = Integer.parseInt(a.substring(7).trim());
                } catch (NumberFormatException e) {
                    System.out.println("Ignoring bad port '" + a.substring(7) + "', using 8080.");
                }
            }
        }
        try {
            if (!offline && !connectToDatabase()) {
                return;
            }
            if (offline) {
                dao = new InMemoryStudentDAO(SampleData.students());
            }
            service = new StudentService(dao);
            int loaded = service.loadFromDatabase();

            System.out.println();
            System.out.println("Mode   : " + (offline
                    ? "OFFLINE demo (in-memory store; SQL reports and enrollments are disabled)"
                    : dbName() + " database"));
            System.out.println("Loaded : " + loaded + " student(s) into the AVL indexes "
                    + "(height " + service.getIdIndex().height() + ")");
            if (web) {
                runWeb(port, noBrowser);
            } else {
                menuLoop();
            }
        } catch (NoSuchElementException e) {
            System.out.println("\nInput closed. Bye.");
        } catch (StudentException e) {
            System.out.println("Startup failed: " + e.getMessage());
        } finally {
            if (!webRunning) {
                DBConnection.close();
            }
        }
    }

    // ------------------------------------------------------------------
    // Browser interface
    // ------------------------------------------------------------------

    private static void runWeb(int port, boolean noBrowser) {
        WebServer web = new WebServer(service, dao, reports, enrollments, offline,
                offline ? "Offline demo" : dbName());
        try {
            web.start(port);
        } catch (BindException e) {
            System.out.println("Port " + port + " is already in use. Close the other copy, or use another port:");
            System.out.println("    run-web.bat --port=" + (port + 1));
            return;
        } catch (IOException e) {
            System.out.println("Could not start the web server: " + e.getMessage());
            return;
        }
        webRunning = true;
        Runtime.getRuntime().addShutdownHook(new Thread(new Runnable() {
            public void run() {
                DBConnection.close();
            }
        }));

        String url = "http://localhost:" + port + "/";
        System.out.println();
        System.out.println("Web interface is running at  " + url);
        System.out.println("Keep this window open while you use it. Press Ctrl+C here to stop.");
        if (!noBrowser) {
            try {
                if (java.awt.Desktop.isDesktopSupported()
                        && java.awt.Desktop.getDesktop().isSupported(java.awt.Desktop.Action.BROWSE)) {
                    java.awt.Desktop.getDesktop().browse(new java.net.URI(url));
                }
            } catch (Throwable ignored) {
                // no browser could be opened automatically; the URL above still works
            }
        }
        try {
            new CountDownLatch(1).await();       // keep the program alive until Ctrl+C
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** @return false if the user chose to quit instead of falling back to offline mode */
    private static boolean connectToDatabase() {
        try {
            DBConnection.getConnection();
            dao = new JdbcStudentDAO();
            reports = new ReportDAO();
            enrollments = new EnrollmentDAO();
            return true;
        } catch (SQLException e) {
            System.out.println("Could not connect to the database: " + DbErrors.friendly(e));
            String answer = ask("Continue in OFFLINE demo mode instead? (y/n): ");
            if (answer.trim().equalsIgnoreCase("y")) {
                offline = true;
                return true;
            }
            return false;
        }
    }

    // ------------------------------------------------------------------
    // Main menu
    // ------------------------------------------------------------------

    private static void menuLoop() {
        while (true) {
            System.out.println();
            System.out.println("===== Student Record Management (AVL index + " + dbName() + ") =====");
            System.out.println(" 1. Add student");
            System.out.println(" 2. Search by roll number         (AVL, O(log n))");
            System.out.println(" 3. Update student");
            System.out.println(" 4. Delete student");
            System.out.println(" 5. Display all students          (sorted, in-order traversal)");
            System.out.println(" 6. Range search by CGPA");
            System.out.println(" 7. Range search by roll number");
            System.out.println(" 8. Top N students by CGPA");
            System.out.println(" 9. AVL tree info                 (height, balance, rotations)");
            System.out.println("10. SQL reports                   (database)");
            System.out.println("11. Courses & enrollments         (database)");
            System.out.println("12. Benchmark                     (AVL vs BST vs list vs SQL)");
            System.out.println("13. Reload indexes from database");
            System.out.println(" 0. Exit");
            String choice = ask("Choose: ").trim();
            System.out.println();

            try {
                switch (choice) {
                    case "1":  addStudent();      break;
                    case "2":  searchStudent();   break;
                    case "3":  updateStudent();   break;
                    case "4":  deleteStudent();   break;
                    case "5":  displayAll();      break;
                    case "6":  rangeByCgpa();     break;
                    case "7":  rangeByRoll();     break;
                    case "8":  topN();            break;
                    case "9":  treeInfo();        break;
                    case "10": sqlReports();      break;
                    case "11": courseMenu();      break;
                    case "12": benchmark();       break;
                    case "13": reload();          break;
                    case "0":
                        System.out.println("Bye.");
                        return;
                    default:
                        System.out.println("Please enter a number from the menu.");
                }
            } catch (StudentException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("Database error: " + DbErrors.friendly(e));
            } catch (NumberFormatException e) {
                System.out.println("That was not a valid number.");
            }
        }
    }

    // ------------------------------------------------------------------
    // Student operations
    // ------------------------------------------------------------------

    private static void addStudent() throws StudentException {
        String roll = ask("Roll number : ");
        String name = ask("Name        : ");
        String email = ask("Email (optional): ");
        String branch = ask("Branch (e.g. CSE): ");
        double cgpa = askDouble("CGPA (0-10)  : ");
        Student saved = service.addStudent(new Student(roll, name, email, branch, cgpa));
        System.out.println("Added " + saved.getRollNo() + ". AVL tree now has "
                + service.getIdIndex().size() + " node(s), height " + service.getIdIndex().height() + ".");
    }

    private static void searchStudent() {
        String roll = ask("Roll number to search: ");
        Student s = service.findByRoll(roll);
        AVLTree<String, Student> tree = service.getIdIndex();
        if (s == null) {
            System.out.println("Not found (" + tree.getLastSearchSteps() + " comparison(s), tree height "
                    + tree.height() + ").");
            return;
        }
        printStudents(java.util.Collections.singletonList(s));
        System.out.println("Found in " + tree.getLastSearchSteps() + " comparison(s); the tree holds "
                + tree.size() + " students and has height " + tree.height() + ".");
    }

    private static void updateStudent() throws StudentException {
        String roll = ask("Roll number to update: ");
        Student old = service.findByRoll(roll);
        if (old == null) {
            System.out.println("No student with that roll number.");
            return;
        }
        System.out.println("Press Enter to keep the current value (type - to clear the email).");
        String name = askKeep("Name", old.getName());
        String email = askKeep("Email", old.getEmail() == null ? "" : old.getEmail());
        if (email.equals("-")) email = "";
        String branch = askKeep("Branch", old.getBranch());
        String cgpaText = askKeep("CGPA", String.format("%.2f", old.getCgpa()));
        double cgpa = Double.parseDouble(cgpaText);
        service.updateStudent(new Student(old.getRollNo(), name, email, branch, cgpa));
        System.out.println("Updated " + old.getRollNo() + ".");
    }

    private static void deleteStudent() throws StudentException {
        String roll = ask("Roll number to delete: ");
        Student s = service.findByRoll(roll);
        if (s == null) {
            System.out.println("No student with that roll number.");
            return;
        }
        String sure = ask("Delete " + s.getRollNo() + " (" + s.getName() + ")? (y/n): ");
        if (!sure.trim().equalsIgnoreCase("y")) {
            System.out.println("Cancelled.");
            return;
        }
        service.deleteStudent(roll);
        System.out.println("Deleted. AVL tree now has " + service.getIdIndex().size()
                + " node(s), height " + service.getIdIndex().height() + ".");
    }

    private static void displayAll() {
        printStudents(service.allSorted());
    }

    private static void rangeByCgpa() throws StudentException {
        double lo = askDouble("Minimum CGPA: ");
        double hi = askDouble("Maximum CGPA: ");
        if (lo > hi) { double t = lo; lo = hi; hi = t; }
        printStudents(service.rangeByCgpa(lo, hi));
    }

    private static void rangeByRoll() {
        String from = ask("From roll number: ");
        String to = ask("To roll number  : ");
        if (StudentService.normalizeRoll(from).compareTo(StudentService.normalizeRoll(to)) > 0) {
            String t = from; from = to; to = t;
        }
        printStudents(service.rangeByRoll(from, to));
    }

    private static void topN() {
        int n = Integer.parseInt(ask("How many students? ").trim());
        printStudents(service.topByCgpa(n));
    }

    private static void reload() throws StudentException {
        int n = service.loadFromDatabase();
        System.out.println("Rebuilt both AVL indexes from the database: " + n + " student(s), height "
                + service.getIdIndex().height() + ".");
    }

    // ------------------------------------------------------------------
    // AVL tree info
    // ------------------------------------------------------------------

    private static void treeInfo() {
        String which = ask("Which index? 1 = roll number, 2 = CGPA: ").trim();
        if (which.equals("2")) {
            System.out.println("CGPA index (keys look like  cgpa|rollNo)");
            describe(service.getCgpaIndex());
        } else {
            System.out.println("Roll-number index");
            describe(service.getIdIndex());
        }
    }

    private static void describe(AVLTree<?, ?> tree) {
        int n = tree.size();
        System.out.println("  Nodes            : " + n);
        System.out.println("  Height           : " + tree.height()
                + "   (best possible " + AVLTree.minPossibleHeight(n)
                + ", worst an AVL tree can reach " + AVLTree.maxPossibleHeight(n) + ")");
        System.out.println("  Rotations so far : LL=" + tree.getLlRotations() + "  RR=" + tree.getRrRotations()
                + "  LR=" + tree.getLrRotations() + "  RL=" + tree.getRlRotations());
        System.out.println("  Valid AVL tree   : " + (tree.checkInvariants() ? "yes (every balance factor is -1, 0 or +1)" : "NO - invariant broken"));
        System.out.println();
        System.out.println("Tree sideways (larger keys on top; bf = balance factor, h = height; first 4 levels):");
        System.out.print(tree.toTreeString(4));
    }

    // ------------------------------------------------------------------
    // SQL reports and enrollments (need a real database)
    // ------------------------------------------------------------------

    private static boolean needDatabase() {
        if (offline) {
            System.out.println("This feature needs the SQL database. Start without --offline to use it.");
            return false;
        }
        return true;
    }

    private static void sqlReports() throws SQLException {
        if (!needDatabase()) return;
        System.out.println("SQL reports");
        System.out.println(" 1. Top N students by CGPA                (inline view + ROWNUM)");
        System.out.println(" 2. Course-wise average marks             (LEFT JOIN + GROUP BY)");
        System.out.println(" 3. Students enrolled in a course         (JOIN)");
        System.out.println(" 4. Branch summary                        (GROUP BY + HAVING)");
        System.out.println(" 5. Students above average CGPA           (subquery)");
        System.out.println(" 6. Transcript of one student             (3-table JOIN)");
        System.out.println(" 7. Performance of every student          (view)");
        String c = ask("Choose: ").trim();
        System.out.println();
        switch (c) {
            case "1":
                System.out.print(reports.topStudents(Integer.parseInt(ask("How many? ").trim())).render());
                break;
            case "2":
                System.out.print(reports.courseAverages().render());
                break;
            case "3":
                System.out.print(reports.studentsInCourse(ask("Course id (e.g. ADSA201): ").trim().toUpperCase()).render());
                break;
            case "4":
                System.out.print(reports.branchSummary(Integer.parseInt(ask("Minimum students per branch: ").trim())).render());
                break;
            case "5":
                System.out.print(reports.aboveAverage().render());
                break;
            case "6":
                System.out.print(reports.transcript(StudentService.normalizeRoll(ask("Roll number: "))).render());
                break;
            case "7":
                System.out.print(reports.performanceView().render());
                break;
            default:
                System.out.println("Please enter a number from the list.");
        }
    }

    private static void courseMenu() throws SQLException {
        if (!needDatabase()) return;
        System.out.println("Courses & enrollments");
        System.out.println(" 1. List courses");
        System.out.println(" 2. Add a course");
        System.out.println(" 3. Enroll a student in a course");
        System.out.println(" 4. Record / change marks");
        String c = ask("Choose: ").trim();
        System.out.println();
        switch (c) {
            case "1":
                System.out.print(enrollments.listCourses().render());
                break;
            case "2": {
                String id = ask("Course id (e.g. CS401): ").trim().toUpperCase();
                String name = ask("Course name: ").trim();
                int credits = Integer.parseInt(ask("Credits (1-6): ").trim());
                enrollments.addCourse(id, name, credits);
                System.out.println("Course added.");
                break;
            }
            case "3": {
                String roll = StudentService.normalizeRoll(ask("Student roll number: "));
                if (!service.exists(roll)) {                      // checked in the AVL index first
                    System.out.println("No such student in the AVL index.");
                    break;
                }
                String course = ask("Course id: ").trim().toUpperCase();
                String m = ask("Marks 0-100 (blank = not graded yet): ").trim();
                Double marks = m.isEmpty() ? null : Double.valueOf(m);
                enrollments.enroll(roll, course, marks);
                System.out.println("Enrolled " + roll + " in " + course + ".");
                break;
            }
            case "4": {
                String roll = StudentService.normalizeRoll(ask("Student roll number: "));
                String course = ask("Course id: ").trim().toUpperCase();
                double marks = askDouble("Marks 0-100: ");
                System.out.println(enrollments.updateMarks(roll, course, marks)
                        ? "Marks saved." : "That student is not enrolled in that course.");
                break;
            }
            default:
                System.out.println("Please enter a number from the list.");
        }
    }

    // ------------------------------------------------------------------
    // Benchmark
    // ------------------------------------------------------------------

    private static void benchmark() throws SQLException {
        System.out.println("Part 1: balanced vs unbalanced trees (a few seconds)");
        System.out.println();
        Benchmark.runInMemory(System.out);
        System.out.println();
        System.out.println("Part 2: AVL index vs SQL query");
        System.out.println();
        if (offline) {
            System.out.println("Skipped: needs the SQL database (you are in offline mode).");
        } else {
            Benchmark.compareWithSql(service, dao, System.out);
        }
    }

    // ------------------------------------------------------------------
    // Console helpers
    // ------------------------------------------------------------------

    /** "Oracle" or "MySQL" once connected, "SQL" otherwise (offline). */
    private static String dbName() {
        if (offline) return "offline";
        try {
            return DBConnection.getDialect().label();
        } catch (SQLException e) {
            return "SQL";
        }
    }

    private static void printStudents(List<Student> list) {
        if (list.isEmpty()) {
            System.out.println("No records found.");
            return;
        }
        System.out.println(String.format("%-12s %-24s %-8s %5s  %s", "ROLL NO", "NAME", "BRANCH", "CGPA", "EMAIL"));
        System.out.println(Text.repeat('-', 80));
        for (Student s : list) {
            System.out.println(String.format("%-12s %-24s %-8s %5.2f  %s",
                    s.getRollNo(), Text.cut(s.getName(), 24), Text.cut(s.getBranch(), 8),
                    s.getCgpa(), s.getEmail() == null ? "-" : s.getEmail()));
        }
        System.out.println(list.size() + " record(s).");
    }

    /** Reads one line. Throws NoSuchElementException when input ends (handled in main). */
    private static String ask(String prompt) {
        System.out.print(prompt);
        return IN.nextLine();
    }

    private static String askKeep(String label, String current) {
        String v = ask(label + " [" + current + "]: ").trim();
        return v.isEmpty() ? current : v;
    }

    private static double askDouble(String prompt) {
        while (true) {
            String text = ask(prompt).trim();
            try {
                return Double.parseDouble(text);
            } catch (NumberFormatException e) {
                System.out.println("Please type a number (example: 8.5).");
            }
        }
    }
}
