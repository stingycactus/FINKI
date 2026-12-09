import java.util.*;

public class LabIncreasing {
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
                "7\n8\n8 3 L\n8 10 R\n3 1 L\n3 6 R\n10 14 R\n6 4 L");
        BTree<Integer> tree = new BTree<Integer>();
        Map<Integer, BNode<Integer>> nodes = new HashMap<>();

        int n = sc.nextInt();

        Integer rootValue = sc.nextInt();
        tree.makeRoot(rootValue);
        nodes.put(rootValue, tree.root);

        for (int lineIndex = 1; lineIndex < n; lineIndex++) {
            Integer upper = sc.nextInt(), lower = sc.nextInt();
            String side = sc.next();
            BNode<Integer> upperNode = nodes.get(upper);
            int where = side.equals("L") ? BNode.LEFT : BNode.RIGHT;
            BNode<Integer> lowerNode = tree.addChild(upperNode, where, lower);
            nodes.put(lower, lowerNode);
        }
        // your code here
    }
}
