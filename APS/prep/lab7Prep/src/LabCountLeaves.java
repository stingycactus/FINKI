import java.util.*;

public class LabCountLeaves {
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
        // for the real lab: Scanner sc = new Scanner(System.in);
        Scanner sc = new Scanner(
                "6\nA\nA B L\nA C R\nB D L\nC E R\nD F R");
        BTree<String> tree = new BTree<String>();
        Map<String, BNode<String>> nodes = new HashMap<>();

        int n = sc.nextInt();

        String rootValue = sc.next();
        tree.makeRoot(rootValue);
        nodes.put(rootValue, tree.root);

        for (int lineIndex = 1; lineIndex < n; lineIndex++) {
            String upper = sc.next(), lower = sc.next();
            String side = sc.next();
            BNode<String> upperNode = nodes.get(upper);
            int where = side.equals("L") ? BNode.LEFT : BNode.RIGHT;
            BNode<String> lowerNode = tree.addChild(upperNode, where, lower);
            nodes.put(lower, lowerNode);
        }
        // your code here
    }
}
