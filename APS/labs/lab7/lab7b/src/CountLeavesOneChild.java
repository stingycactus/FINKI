import java.util.*;

public class CountLeavesOneChild {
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

    static int leafCount = 0;
    static int oneChildCount = 0;

    static void count(BNode<String> node) {
        if (node == null) return;
        if (node.left == null && node.right == null) leafCount++;
        else if (node.left == null || node.right == null) oneChildCount++;
        count(node.left);
        count(node.right);
    }

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        int n = Integer.parseInt(in.nextLine().trim());
        String rootName = in.nextLine().trim();
        BTree<String> tree = new BTree<>();
        tree.makeRoot(rootName);
        Map<String, BNode<String>> nodes = new HashMap<>();
        nodes.put(rootName, tree.root);
        for (int i = 0; i < n - 1; i++) {
            String line = in.nextLine();
            String[] parts = line.trim().split("\\s+");
            String upper = parts[0];
            String lower = parts[1];
            String side = parts[2];
            int where = side.equals("L") ? BNode.LEFT : BNode.RIGHT;
            BNode<String> lowerNode = tree.addChild(nodes.get(upper), where, lower);
            nodes.put(lower, lowerNode);
        }
        count(tree.root);
        System.out.println(leafCount + " " + oneChildCount);
    }
}