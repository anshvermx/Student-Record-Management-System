package util;

import db.StudentDAO;
import ds.AVLTree;
import model.Student;
import service.StudentService;

import java.io.PrintStream;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Shows WHY the balancing matters.
 *
 * Part 1 (in memory): sorted roll numbers go into an AVL tree, a plain
 * unbalanced BST and a list. Sorted input is the worst case for a plain BST:
 * it turns into a linked list, so its height and search time grow with n,
 * while the AVL height stays near log2(n).
 *
 * Part 2 (needs the database): the same lookups through the AVL index versus
 * one SQL query per lookup over JDBC.
 *
 * The measure... methods return numbers (used by the web page); the run...
 * methods print them as text (used by the console menu).
 */
public final class Benchmark {

    private static final int[] SIZES = {1000, 5000, 10000, 20000};
    private static final int LOOKUPS = 2000;

    private static volatile int sink;   // keeps the JIT from deleting the lookups

    private Benchmark() {}

    private interface Finder {
        boolean find(String key);
    }

    /** One result row of part 1. */
    public static final class MemoryRow {
        public final int n;
        public final int avlHeight;
        public final int bstHeight;
        public final double avlNs;
        public final double bstNs;
        public final double listNs;

        MemoryRow(int n, int avlHeight, int bstHeight, double avlNs, double bstNs, double listNs) {
            this.n = n;
            this.avlHeight = avlHeight;
            this.bstHeight = bstHeight;
            this.avlNs = avlNs;
            this.bstNs = bstNs;
            this.listNs = listNs;
        }
    }

    // ------------------------------------------------------------------
    // Part 1: balanced vs unbalanced, in memory
    // ------------------------------------------------------------------

    public static List<MemoryRow> measureInMemory() {
        List<MemoryRow> rows = new ArrayList<MemoryRow>();
        for (int n : SIZES) {
            final List<String> keys = new ArrayList<String>(n);
            for (int i = 1; i <= n; i++) {
                keys.add(String.format("25BCS%05d", i));
            }

            final AVLTree<String, String> avl = new AVLTree<String, String>();
            final UnbalancedBST<String> bst = new UnbalancedBST<String>();
            for (String k : keys) {
                avl.insert(k, k);
                bst.insert(k);
            }

            Random rnd = new Random(42);
            String[] probes = new String[LOOKUPS];
            for (int i = 0; i < LOOKUPS; i++) {
                probes[i] = keys.get(rnd.nextInt(n));
            }

            double avlNs = time(new Finder() {
                public boolean find(String key) { return avl.search(key) != null; }
            }, probes);
            double bstNs = time(new Finder() {
                public boolean find(String key) { return bst.contains(key); }
            }, probes);
            double listNs = time(new Finder() {
                public boolean find(String key) {
                    for (String k : keys) {
                        if (k.equals(key)) return true;
                    }
                    return false;
                }
            }, probes);

            rows.add(new MemoryRow(n, avl.height(), bst.height(), avlNs, bstNs, listNs));
        }
        return rows;
    }

    public static void runInMemory(PrintStream out) {
        out.println("Keys: roll numbers inserted in SORTED order (worst case for a plain BST).");
        out.println("Timings: average nanoseconds per search over " + LOOKUPS + " random lookups.");
        out.println();
        String header = String.format("%8s | %10s | %10s | %12s | %12s | %12s",
                "N", "AVL height", "BST height", "AVL (ns)", "BST (ns)", "List (ns)");
        out.println(header);
        out.println(Text.repeat('-', header.length()));

        for (MemoryRow r : measureInMemory()) {
            out.println(String.format("%8d | %10d | %10d | %12.0f | %12.0f | %12.0f",
                    r.n, r.avlHeight, r.bstHeight, r.avlNs, r.bstNs, r.listNs));
        }
        out.println();
        out.println("Read it like this: as N grows 20x, the AVL height and search time barely move,");
        out.println("while the unbalanced BST and the list slow down sharply - O(log n) versus O(n).");
    }

    // ------------------------------------------------------------------
    // Part 2: AVL index vs one SQL query per lookup
    // ------------------------------------------------------------------

    /**
     * @return {avlNanosPerLookup, sqlNanosPerLookup, distinctKeysTried}, or null if there are no records
     */
    public static double[] measureSql(StudentService service, StudentDAO dao) throws SQLException {
        List<Student> all = service.allSorted();
        if (all.isEmpty()) return null;

        int count = Math.min(all.size(), 200);
        String[] probes = new String[count];
        for (int i = 0; i < count; i++) {
            probes[i] = all.get((int) ((long) i * all.size() / count)).getRollNo();
        }

        int rounds = 1000;
        int hits = 0;
        for (int w = 0; w < 200; w++) {                       // warm-up
            for (String p : probes) if (service.findByRoll(p) != null) hits++;
        }
        long start = System.nanoTime();
        for (int r = 0; r < rounds; r++) {
            for (String p : probes) if (service.findByRoll(p) != null) hits++;
        }
        double avlNs = (double) (System.nanoTime() - start) / ((double) rounds * count);

        for (int w = 0; w < Math.min(count, 10); w++) {       // warm up the connection / statement cache
            if (dao.findById(probes[w]) != null) hits++;
        }
        start = System.nanoTime();
        for (String p : probes) if (dao.findById(p) != null) hits++;
        double sqlNs = (double) (System.nanoTime() - start) / count;
        sink += hits;

        return new double[] {avlNs, sqlNs, count};
    }

    /** AVL index lookups versus one SQL query per lookup. */
    public static void compareWithSql(StudentService service, StudentDAO dao, PrintStream out)
            throws SQLException {
        double[] r = measureSql(service, dao);
        if (r == null) {
            out.println("No students loaded, so there is nothing to compare. Add some records first.");
            return;
        }
        out.println("Lookup of existing students (" + service.getIdIndex().size() + " records, "
                + (int) r[2] + " distinct keys tried):");
        out.println(String.format("  AVL index (in memory)        : %10.2f microseconds per lookup", r[0] / 1000.0));
        out.println(String.format("  SQL query by primary key/JDBC: %10.2f microseconds per lookup", r[1] / 1000.0));
        out.println("The SQL number includes a network round trip, so it is slower at any table size;");
        out.println("that is the reason the project keeps an index in memory for reads.");
    }

    private static double time(Finder finder, String[] probes) {
        int hits = 0;
        for (int w = 0; w < 3; w++) {                         // warm-up passes
            for (String p : probes) if (finder.find(p)) hits++;
        }
        long start = System.nanoTime();
        for (String p : probes) if (finder.find(p)) hits++;
        long elapsed = System.nanoTime() - start;
        sink += hits;
        return (double) elapsed / probes.length;
    }
}
