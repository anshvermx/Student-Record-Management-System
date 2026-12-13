package util;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * A plain binary search tree with NO balancing. It exists only for the
 * benchmark: feed it sorted keys (like consecutive roll numbers) and it
 * degenerates into a linked list with O(n) height, which is exactly the
 * problem AVL rotations solve. Everything here is iterative so a 20,000-deep
 * tree cannot overflow the stack.
 */
public class UnbalancedBST<K extends Comparable<K>> {

    private static class Node<K> {
        final K key;
        Node<K> left;
        Node<K> right;

        Node(K key) {
            this.key = key;
        }
    }

    private Node<K> root;

    public void insert(K key) {
        Node<K> fresh = new Node<K>(key);
        if (root == null) {
            root = fresh;
            return;
        }
        Node<K> cur = root;
        while (true) {
            int cmp = key.compareTo(cur.key);
            if (cmp == 0) return;
            if (cmp < 0) {
                if (cur.left == null) { cur.left = fresh; return; }
                cur = cur.left;
            } else {
                if (cur.right == null) { cur.right = fresh; return; }
                cur = cur.right;
            }
        }
    }

    public boolean contains(K key) {
        Node<K> cur = root;
        while (cur != null) {
            int cmp = key.compareTo(cur.key);
            if (cmp == 0) return true;
            cur = cmp < 0 ? cur.left : cur.right;
        }
        return false;
    }

    /** Height by level-order walk (iterative). */
    public int height() {
        if (root == null) return 0;
        int h = 0;
        Deque<Node<K>> level = new ArrayDeque<Node<K>>();
        level.add(root);
        while (!level.isEmpty()) {
            h++;
            for (int i = level.size(); i > 0; i--) {
                Node<K> n = level.poll();
                if (n.left != null) level.add(n.left);
                if (n.right != null) level.add(n.right);
            }
        }
        return h;
    }
}
