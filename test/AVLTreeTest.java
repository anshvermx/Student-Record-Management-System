import ds.AVLTree;
import model.CgpaKey;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;

/**
 * Self-contained tests for the AVL tree (no JUnit needed).
 * Run:  java -cp out AVLTreeTest
 */
public class AVLTreeTest {

    private static int checks = 0;

    private static void check(boolean condition, String message) {
        checks++;
        if (!condition) throw new AssertionError("FAILED: " + message);
    }

    public static void main(String[] args) {
        testFourRotationCases();
        testAscendingInsertStaysBalanced();
        testDuplicatesAndMissingKeys();
        testDeleteCases();
        testRandomOperationsAgainstTreeMap();
        testRangeAndLargest();
        testCgpaKeyRange();
        testHeightBounds();
        System.out.println("ALL " + checks + " CHECKS PASSED");
    }

    private static AVLTree<Integer, Integer> treeOf(int... keys) {
        AVLTree<Integer, Integer> t = new AVLTree<Integer, Integer>();
        for (int k : keys) t.insert(k, k);
        return t;
    }

    private static void testFourRotationCases() {
        AVLTree<Integer, Integer> rr = treeOf(1, 2, 3);
        check(rr.getRrRotations() == 1 && rr.getLlRotations() + rr.getLrRotations() + rr.getRlRotations() == 0, "1,2,3 is a single RR case");
        check(rr.rootKey() == 2 && rr.height() == 2, "RR rotation makes 2 the root");

        AVLTree<Integer, Integer> ll = treeOf(3, 2, 1);
        check(ll.getLlRotations() == 1 && ll.getRrRotations() + ll.getLrRotations() + ll.getRlRotations() == 0, "3,2,1 is a single LL case");
        check(ll.rootKey() == 2, "LL rotation makes 2 the root");

        AVLTree<Integer, Integer> lr = treeOf(3, 1, 2);
        check(lr.getLrRotations() == 1 && lr.getLlRotations() + lr.getRrRotations() + lr.getRlRotations() == 0, "3,1,2 is an LR case");
        check(lr.rootKey() == 2, "LR rotation makes 2 the root");

        AVLTree<Integer, Integer> rl = treeOf(1, 3, 2);
        check(rl.getRlRotations() == 1 && rl.getLlRotations() + rl.getRrRotations() + rl.getLrRotations() == 0, "1,3,2 is an RL case");
        check(rl.rootKey() == 2, "RL rotation makes 2 the root");
    }

    private static void testAscendingInsertStaysBalanced() {
        AVLTree<Integer, Integer> t = new AVLTree<Integer, Integer>();
        for (int i = 1; i <= 1023; i++) t.insert(i, i);
        check(t.size() == 1023, "size after 1023 inserts");
        check(t.checkInvariants(), "valid AVL after 1023 ascending inserts");
        check(t.height() == 10, "ascending 1..1023 gives a perfect tree of height 10, got " + t.height());

        AVLTree<Integer, Integer> big = new AVLTree<Integer, Integer>();
        for (int i = 1; i <= 100000; i++) big.insert(i, i);
        check(big.checkInvariants(), "valid AVL after 100000 ascending inserts");
        check(big.height() <= AVLTree.maxPossibleHeight(100000), "height within AVL bound for 100000 keys, got " + big.height());
        check(big.height() <= 20, "100000 sorted keys stay at height <= 20, got " + big.height());
    }

    private static void testDuplicatesAndMissingKeys() {
        AVLTree<Integer, String> t = new AVLTree<Integer, String>();
        check(t.insert(5, "five"), "first insert succeeds");
        check(!t.insert(5, "again"), "duplicate insert is rejected");
        check(t.size() == 1 && "five".equals(t.search(5)), "duplicate did not overwrite or grow the tree");
        check(t.search(99) == null, "search for a missing key returns null");
        check(!t.delete(99), "delete of a missing key returns false");
        check(t.update(5, "FIVE") && "FIVE".equals(t.search(5)), "update replaces the value");
        check(!t.update(99, "x"), "update of a missing key returns false");
        check(t.getLastSearchSteps() >= 1, "search step counter is recorded");
        boolean threw = false;
        try { t.insert(null, "x"); } catch (IllegalArgumentException e) { threw = true; }
        check(threw, "null keys are rejected");
    }

    private static void testDeleteCases() {
        AVLTree<Integer, Integer> t = treeOf(50, 30, 70, 20, 40, 60, 80, 10, 25, 35, 45);
        check(t.delete(10), "delete a leaf");
        check(t.delete(20), "delete a node with one child");
        check(t.delete(50), "delete the root (two children)");
        check(t.checkInvariants(), "still a valid AVL tree after deletes");
        check(t.size() == 8, "size after 3 deletes");
        check(t.search(50) == null && t.search(30) != null, "deleted key gone, others remain");

        AVLTree<Integer, Integer> all = treeOf(1, 2, 3, 4, 5, 6, 7);
        for (int k = 1; k <= 7; k++) {
            check(all.delete(k) && all.checkInvariants(), "delete " + k + " keeps the tree valid");
        }
        check(all.isEmpty() && all.height() == 0 && all.rootKey() == null, "tree empty after deleting everything");

        // Deleting from one side forces rotations on the other side.
        AVLTree<Integer, Integer> skew = treeOf(10, 5, 15, 3, 7, 12, 20, 1);
        int before = skew.getLlRotations() + skew.getLrRotations() + skew.getRrRotations() + skew.getRlRotations();
        skew.delete(20);
        skew.delete(15);
        skew.delete(12);
        int after = skew.getLlRotations() + skew.getLrRotations() + skew.getRrRotations() + skew.getRlRotations();
        check(after > before && skew.checkInvariants(), "deletes trigger rebalancing rotations and keep the tree valid");
    }

    private static void testRandomOperationsAgainstTreeMap() {
        Random rnd = new Random(2026);
        AVLTree<Integer, Integer> avl = new AVLTree<Integer, Integer>();
        TreeMap<Integer, Integer> ref = new TreeMap<Integer, Integer>();

        for (int op = 1; op <= 30000; op++) {
            int key = rnd.nextInt(3000);
            if (rnd.nextInt(100) < 55) {
                boolean a = avl.insert(key, op);
                boolean r = !ref.containsKey(key);
                if (r) ref.put(key, op);
                check(a == r, "insert result matches TreeMap for key " + key);
            } else {
                boolean a = avl.delete(key);
                boolean r = ref.remove(key) != null;
                check(a == r, "delete result matches TreeMap for key " + key);
            }
            if (op % 500 == 0) {
                check(avl.checkInvariants(), "AVL invariants hold after " + op + " random operations");
                check(avl.size() == ref.size(), "size matches TreeMap after " + op + " operations");
                check(avl.keys().equals(new ArrayList<Integer>(ref.keySet())), "in-order keys match TreeMap after " + op + " operations");
            }
        }
        for (Map.Entry<Integer, Integer> e : ref.entrySet()) {
            check(e.getValue().equals(avl.search(e.getKey())), "value for key " + e.getKey() + " matches");
        }
    }

    private static void testRangeAndLargest() {
        Random rnd = new Random(7);
        AVLTree<Integer, Integer> avl = new AVLTree<Integer, Integer>();
        TreeMap<Integer, Integer> ref = new TreeMap<Integer, Integer>();
        for (int i = 0; i < 2000; i++) {
            int k = rnd.nextInt(5000);
            if (avl.insert(k, k)) ref.put(k, k);
        }
        for (int trial = 0; trial < 200; trial++) {
            int a = rnd.nextInt(5000);
            int b = a + rnd.nextInt(800);
            List<Integer> expected = new ArrayList<Integer>(ref.subMap(a, true, b, true).values());
            check(avl.range(a, b).equals(expected), "range [" + a + "," + b + "] matches TreeMap");
        }
        check(avl.range(10, 5).isEmpty(), "inverted range is empty");

        List<Integer> expectedTop = new ArrayList<Integer>(ref.values());
        Collections.reverse(expectedTop);
        check(avl.largest(5).equals(expectedTop.subList(0, 5)), "largest(5) matches");
        check(avl.largest(100000).size() == avl.size(), "largest(more than size) returns everything");
        check(avl.largest(0).isEmpty(), "largest(0) is empty");
        check(avl.minKey().equals(ref.firstKey()) && avl.maxKey().equals(ref.lastKey()), "min / max keys");
    }

    private static void testCgpaKeyRange() {
        AVLTree<CgpaKey, String> t = new AVLTree<CgpaKey, String>();
        // Several students deliberately share the same CGPA.
        t.insert(new CgpaKey(8.50, "R3"), "R3");
        t.insert(new CgpaKey(8.50, "R1"), "R1");
        t.insert(new CgpaKey(8.50, "R2"), "R2");
        t.insert(new CgpaKey(7.99, "R4"), "R4");
        t.insert(new CgpaKey(9.00, "R5"), "R5");
        t.insert(new CgpaKey(9.01, "R6"), "R6");
        t.insert(new CgpaKey(6.00, "R7"), "R7");

        check(t.size() == 7, "equal CGPAs do not collide because the roll number breaks ties");
        List<String> r = t.range(CgpaKey.lowerBound(8.0), CgpaKey.upperBound(9.0));
        check(r.equals(java.util.Arrays.asList("R1", "R2", "R3", "R5")), "CGPA range [8.0, 9.0] inclusive, got " + r);
        List<String> exact = t.range(CgpaKey.lowerBound(8.50), CgpaKey.upperBound(8.50));
        check(exact.equals(java.util.Arrays.asList("R1", "R2", "R3")), "range on a single CGPA value, got " + exact);
        check(t.largest(2).equals(java.util.Arrays.asList("R6", "R5")), "top-2 by CGPA");
    }

    private static void testHeightBounds() {
        check(AVLTree.minPossibleHeight(0) == 0 && AVLTree.minPossibleHeight(1) == 1
                && AVLTree.minPossibleHeight(3) == 2 && AVLTree.minPossibleHeight(4) == 3, "minPossibleHeight");
        check(AVLTree.maxPossibleHeight(0) == 0 && AVLTree.maxPossibleHeight(1) == 1
                && AVLTree.maxPossibleHeight(3) == 2 && AVLTree.maxPossibleHeight(4) == 3, "maxPossibleHeight");

        Random rnd = new Random(99);
        for (int n : new int[] {10, 100, 1000, 10000}) {
            AVLTree<Integer, Integer> t = new AVLTree<Integer, Integer>();
            while (t.size() < n) {
                int k = rnd.nextInt(Integer.MAX_VALUE);
                t.insert(k, k);
            }
            check(t.height() >= AVLTree.minPossibleHeight(n) && t.height() <= AVLTree.maxPossibleHeight(n),
                    "random tree of " + n + " keys: height " + t.height() + " within ["
                            + AVLTree.minPossibleHeight(n) + ", " + AVLTree.maxPossibleHeight(n) + "]");
        }
    }
}
