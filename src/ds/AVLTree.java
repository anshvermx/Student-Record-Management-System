package ds;

import util.Json;

import java.util.ArrayList;
import java.util.List;

/**
 * Generic AVL tree: a self-balancing binary search tree.
 *
 * Invariant: for every node, |height(left) - height(right)| <= 1.
 * Whenever an insert or delete breaks this, we restore it with rotations, so
 * the height always stays O(log n) and search / insert / delete are O(log n)
 * even for the worst-case input (e.g. already-sorted roll numbers).
 *
 * Rotation names (named after where the extra height sits):
 *   LL case -> single right rotation
 *   RR case -> single left rotation
 *   LR case -> left rotation on the left child, then right rotation
 *   RL case -> right rotation on the right child, then left rotation
 */
public class AVLTree<K extends Comparable<K>, V> {

    private static class Node<K, V> {
        K key;
        V value;
        int height;          // height of the subtree rooted here (leaf = 1)
        Node<K, V> left;
        Node<K, V> right;

        Node(K key, V value) {
            this.key = key;
            this.value = value;
            this.height = 1;
        }
    }

    private Node<K, V> root;
    private int size;

    // Statistics used by the "tree info" screen and the tests.
    private int llRotations;
    private int rrRotations;
    private int lrRotations;
    private int rlRotations;
    private int lastSearchSteps;

    // ------------------------------------------------------------------
    // Basic information
    // ------------------------------------------------------------------

    public int size()          { return size; }
    public boolean isEmpty()   { return size == 0; }
    public int height()        { return height(root); }
    public K rootKey()         { return root == null ? null : root.key; }

    public int getLlRotations() { return llRotations; }
    public int getRrRotations() { return rrRotations; }
    public int getLrRotations() { return lrRotations; }
    public int getRlRotations() { return rlRotations; }

    /** Number of key comparisons done by the most recent search. */
    public int getLastSearchSteps() { return lastSearchSteps; }

    public void clear() {
        root = null;
        size = 0;
        llRotations = rrRotations = lrRotations = rlRotations = 0;
        lastSearchSteps = 0;
    }

    /** Smallest possible height of any binary tree with n nodes: ceil(log2(n+1)). */
    public static int minPossibleHeight(int n) {
        int h = 0;
        long capacity = 0;                 // nodes a perfect tree of height h holds
        while (capacity < n) {
            h++;
            capacity = (1L << h) - 1;
        }
        return h;
    }

    /**
     * Largest possible height of an AVL tree with n nodes. The sparsest AVL
     * tree of height h has N(h) = N(h-1) + N(h-2) + 1 nodes (Fibonacci-like),
     * which is where the 1.44 * log2(n) bound comes from.
     */
    public static int maxPossibleHeight(int n) {
        if (n <= 0) return 0;
        long prev = 0;   // N(h-1)
        long cur = 1;    // N(h)
        int h = 1;
        while (true) {
            long next = cur + prev + 1;
            if (next > n) break;
            prev = cur;
            cur = next;
            h++;
        }
        return h;
    }

    // ------------------------------------------------------------------
    // Search: O(log n)
    // ------------------------------------------------------------------

    public V search(K key) {
        Node<K, V> n = findNode(key);
        return n == null ? null : n.value;
    }

    public boolean containsKey(K key) {
        return findNode(key) != null;
    }

    private Node<K, V> findNode(K key) {
        requireKey(key);
        int steps = 0;
        Node<K, V> n = root;
        while (n != null) {
            steps++;
            int cmp = key.compareTo(n.key);
            if (cmp == 0) {
                lastSearchSteps = steps;
                return n;
            }
            n = cmp < 0 ? n.left : n.right;
        }
        lastSearchSteps = steps;
        return null;
    }

    // ------------------------------------------------------------------
    // Insert: O(log n). Returns false if the key already exists.
    // ------------------------------------------------------------------

    public boolean insert(K key, V value) {
        requireKey(key);
        if (containsKey(key)) return false;
        root = insert(root, key, value);
        size++;
        return true;
    }

    private Node<K, V> insert(Node<K, V> node, K key, V value) {
        if (node == null) return new Node<K, V>(key, value);
        if (key.compareTo(node.key) < 0) {
            node.left = insert(node.left, key, value);
        } else {
            node.right = insert(node.right, key, value);
        }
        return rebalance(node);
    }

    /** Replace the value stored under an existing key. Returns false if absent. */
    public boolean update(K key, V value) {
        Node<K, V> n = findNode(key);
        if (n == null) return false;
        n.value = value;
        return true;
    }

    // ------------------------------------------------------------------
    // Delete: O(log n). Returns false if the key does not exist.
    // ------------------------------------------------------------------

    public boolean delete(K key) {
        requireKey(key);
        if (!containsKey(key)) return false;
        root = delete(root, key);
        size--;
        return true;
    }

    private Node<K, V> delete(Node<K, V> node, K key) {
        if (node == null) return null;
        int cmp = key.compareTo(node.key);
        if (cmp < 0) {
            node.left = delete(node.left, key);
        } else if (cmp > 0) {
            node.right = delete(node.right, key);
        } else {
            if (node.left == null) return node.right;     // 0 or 1 child
            if (node.right == null) return node.left;
            Node<K, V> successor = minNode(node.right);   // 2 children: copy in-order successor
            node.key = successor.key;
            node.value = successor.value;
            node.right = delete(node.right, successor.key);
        }
        return rebalance(node);
    }

    // ------------------------------------------------------------------
    // Balancing
    // ------------------------------------------------------------------

    private int height(Node<K, V> n) {
        return n == null ? 0 : n.height;
    }

    private void updateHeight(Node<K, V> n) {
        n.height = 1 + Math.max(height(n.left), height(n.right));
    }

    private int balanceFactor(Node<K, V> n) {
        return n == null ? 0 : height(n.left) - height(n.right);
    }

    /** Right rotation around y (fixes the LL case). */
    private Node<K, V> rotateRight(Node<K, V> y) {
        Node<K, V> x = y.left;
        y.left = x.right;
        x.right = y;
        updateHeight(y);
        updateHeight(x);
        return x;
    }

    /** Left rotation around x (fixes the RR case). */
    private Node<K, V> rotateLeft(Node<K, V> x) {
        Node<K, V> y = x.right;
        x.right = y.left;
        y.left = x;
        updateHeight(x);
        updateHeight(y);
        return y;
    }

    private Node<K, V> rebalance(Node<K, V> n) {
        updateHeight(n);
        int bf = balanceFactor(n);

        if (bf > 1) {                                   // left heavy
            if (balanceFactor(n.left) >= 0) {           // LL
                llRotations++;
                return rotateRight(n);
            }
            lrRotations++;                              // LR
            n.left = rotateLeft(n.left);
            return rotateRight(n);
        }
        if (bf < -1) {                                  // right heavy
            if (balanceFactor(n.right) <= 0) {          // RR
                rrRotations++;
                return rotateLeft(n);
            }
            rlRotations++;                              // RL
            n.right = rotateRight(n.right);
            return rotateLeft(n);
        }
        return n;
    }

    private Node<K, V> minNode(Node<K, V> n) {
        while (n.left != null) n = n.left;
        return n;
    }

    // ------------------------------------------------------------------
    // Traversals and range queries
    // ------------------------------------------------------------------

    public K minKey() {
        return root == null ? null : minNode(root).key;
    }

    public K maxKey() {
        if (root == null) return null;
        Node<K, V> n = root;
        while (n.right != null) n = n.right;
        return n.key;
    }

    /** All values in ascending key order (in-order traversal), O(n). */
    public List<V> inOrder() {
        List<V> out = new ArrayList<V>(size);
        collectValues(root, out);
        return out;
    }

    /** All keys in ascending order, O(n). */
    public List<K> keys() {
        List<K> out = new ArrayList<K>(size);
        collectKeys(root, out);
        return out;
    }

    private void collectValues(Node<K, V> n, List<V> out) {
        if (n == null) return;
        collectValues(n.left, out);
        out.add(n.value);
        collectValues(n.right, out);
    }

    private void collectKeys(Node<K, V> n, List<K> out) {
        if (n == null) return;
        collectKeys(n.left, out);
        out.add(n.key);
        collectKeys(n.right, out);
    }

    /**
     * All values whose key lies in [lo, hi], ascending. Subtrees that cannot
     * contain a match are skipped, so this costs O(log n + m) for m results.
     */
    public List<V> range(K lo, K hi) {
        requireKey(lo);
        requireKey(hi);
        List<V> out = new ArrayList<V>();
        range(root, lo, hi, out);
        return out;
    }

    private void range(Node<K, V> n, K lo, K hi, List<V> out) {
        if (n == null) return;
        if (lo.compareTo(n.key) < 0) range(n.left, lo, hi, out);
        if (lo.compareTo(n.key) <= 0 && hi.compareTo(n.key) >= 0) out.add(n.value);
        if (hi.compareTo(n.key) > 0) range(n.right, lo, hi, out);
    }

    /** The 'count' values with the largest keys, largest first. O(log n + count). */
    public List<V> largest(int count) {
        List<V> out = new ArrayList<V>();
        collectLargest(root, count, out);
        return out;
    }

    private void collectLargest(Node<K, V> n, int count, List<V> out) {
        if (n == null || out.size() >= count) return;
        collectLargest(n.right, count, out);
        if (out.size() < count) out.add(n.value);
        collectLargest(n.left, count, out);
    }

    // ------------------------------------------------------------------
    // Verification and display
    // ------------------------------------------------------------------

    /**
     * Checks everything that makes this a valid AVL tree: BST ordering,
     * stored heights are correct, and every balance factor is -1, 0 or +1.
     */
    public boolean checkInvariants() {
        return check(root, null, null) >= 0;
    }

    /** Returns the subtree height, or -1 if any invariant is violated. */
    private int check(Node<K, V> n, K lo, K hi) {
        if (n == null) return 0;
        if (lo != null && n.key.compareTo(lo) <= 0) return -1;
        if (hi != null && n.key.compareTo(hi) >= 0) return -1;
        int lh = check(n.left, lo, n.key);
        if (lh < 0) return -1;
        int rh = check(n.right, n.key, hi);
        if (rh < 0) return -1;
        if (Math.abs(lh - rh) > 1) return -1;
        int h = 1 + Math.max(lh, rh);
        return n.height == h ? h : -1;
    }

    /**
     * Sideways picture of the tree (right subtree on top, left on the bottom;
     * tilt your head left to read it as a normal tree). Each node shows its
     * balance factor (bf) and height (h). Levels deeper than maxDepth are
     * collapsed into "...".
     */
    public String toTreeString(int maxDepth) {
        if (root == null) return "(empty tree)\n";
        StringBuilder sb = new StringBuilder();
        print(root, 0, maxDepth, sb);
        return sb.toString();
    }

    private void print(Node<K, V> n, int depth, int maxDepth, StringBuilder sb) {
        if (n == null) return;
        if (depth >= maxDepth) {
            indent(sb, depth);
            sb.append("...\n");
            return;
        }
        print(n.right, depth + 1, maxDepth, sb);
        indent(sb, depth);
        sb.append(n.key).append("  [bf=").append(balanceFactor(n))
          .append(", h=").append(n.height).append("]\n");
        print(n.left, depth + 1, maxDepth, sb);
    }

    private void indent(StringBuilder sb, int depth) {
        for (int i = 0; i < depth; i++) sb.append("      ");
    }

    /**
     * The tree as nested JSON, for drawing in the browser. Nodes deeper than
     * maxDepth are cut off and marked "cut": true if they had children.
     */
    public String toJson(int maxDepth) {
        if (root == null) return "null";
        StringBuilder sb = new StringBuilder();
        writeJson(root, 1, maxDepth, sb);
        return sb.toString();
    }

    private void writeJson(Node<K, V> n, int depth, int maxDepth, StringBuilder sb) {
        if (n == null) {
            sb.append("null");
            return;
        }
        sb.append("{\"key\":").append(Json.quote(String.valueOf(n.key)))
          .append(",\"bf\":").append(balanceFactor(n))
          .append(",\"h\":").append(n.height);
        if (depth >= maxDepth) {
            sb.append(",\"cut\":").append(n.left != null || n.right != null).append('}');
            return;
        }
        sb.append(",\"left\":");
        writeJson(n.left, depth + 1, maxDepth, sb);
        sb.append(",\"right\":");
        writeJson(n.right, depth + 1, maxDepth, sb);
        sb.append('}');
    }

    private void requireKey(K key) {
        if (key == null) throw new IllegalArgumentException("AVL key must not be null");
    }
}
