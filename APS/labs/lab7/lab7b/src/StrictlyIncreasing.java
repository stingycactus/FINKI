import java.util.*;

public class StrictlyIncreasing {
    static class BNode<E> {
        public E info;
        public BNode<E> left;
        public BNode<E> right;
        public BNode<E> parent;

        static int LEFT = 1;
        static int RIGHT = 2;

        public BNode(E info) {
            this.info = info;
            left = null;
            right = null;
            parent = null;
        }

        public BNode(E info, BNode<E> parent) {
            this.info = info;
            left = null;
            right = null;
            this.parent = parent;
        }
    }

    static class BTree<E> {
        public BNode<E> root;

        public BTree() {
            root = null;
        }

        public BTree(E info) {
            root = new BNode<E>(info);
        }

        public void makeRoot(E elem) {
            root = new BNode<E>(elem);
        }

        public BNode<E> addChild(BNode<E> node, int where, E elem) {
            BNode<E> tmp = new BNode<E>(elem, node);
            if (where == BNode.LEFT) {
                if (node.left != null) return null;
                node.left = tmp;
            } else {
                if (node.right != null) return null;
                node.right = tmp;
            }
            return tmp;
        }
    }

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        int n = Integer.parseInt(in.nextLine());
        int value = Integer.parseInt(in.nextLine());
        BTree<Integer> tree = new BTree<>();
        Map<Integer, BNode<Integer>> nodes = new HashMap<>();
        tree.makeRoot(value);
        nodes.put(value, tree.root);
        for (int i = 0; i < n - 1; i++) {
            String line = in.nextLine();
            String[] parts = line.trim().split("\\s+");
            int upper = Integer.parseInt(parts[0]);
            int lower = Integer.parseInt(parts[1]);
            String side = parts[2];
            int where = side.equals("L") ? StrictlyIncreasing.BNode.LEFT : StrictlyIncreasing.BNode.RIGHT;
            StrictlyIncreasing.BNode<Integer> lowerNode = tree.addChild(nodes.get(upper), where, lower);
            nodes.put(lower, lowerNode);
        }
        inorder(tree.root);
        System.out.println(increasing);
    }

    static Integer previous = null;
    static boolean increasing = true;

    static void inorder(BNode<Integer> node) {
        if (node == null) return;
        inorder(node.left);
        if (previous != null && node.info <= previous) increasing = false;
        previous = node.info;
        inorder(node.right);
    }
}
