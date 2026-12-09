import java.util.*;

public class TreeRecursion {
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

    static BTree<Integer> buildTree(String input) {
        Scanner sc = new Scanner(input);
        BTree<Integer> tree = new BTree<>();
        Map<Integer, BNode<Integer>> nodes = new HashMap<>();
        int nodeCount = sc.nextInt();
        int rootValue = sc.nextInt();
        tree.makeRoot(rootValue);
        nodes.put(rootValue, tree.root);
        for (int lineIndex = 1; lineIndex < nodeCount; lineIndex++) {
            int upper = sc.nextInt(), lower = sc.nextInt();
            String side = sc.next();
            int where = side.equals("L") ? BNode.LEFT : BNode.RIGHT;
            nodes.put(lower, tree.addChild(nodes.get(upper), where, lower));
        }
        return tree;
    }

    static final String TREE_1 = "7\n10\n10 5 L\n10 20 R\n5 3 L\n5 7 R\n7 6 L\n20 30 R";

    // solved example
    static int countNodes(BNode<Integer> node) {
        if (node == null) return 0;                       // base case
        return 1 + countNodes(node.left) + countNodes(node.right);
    }

    // exercise: replace the placeholder bodies
    static int sumValues(BNode<Integer> node) {
        if (node == null) return 0;
        return node.info + sumValues(node.left) + sumValues(node.right);
    }

    static int countEven(BNode<Integer> node) {
        if (node == null) return 0;
        if (node.info % 2 == 0) {
            return 1 + countEven(node.left) + countEven(node.right);
        }
        return countEven(node.left) + countEven(node.right);
    }

    static int maxValue(BNode<Integer> node) {
        if (node == null) return Integer.MIN_VALUE;
        return Math.max(node.info, Math.max(maxValue(node.left), maxValue(node.right)));
    }

    public static void main(String[] args) {
        BTree<Integer> tree = buildTree(TREE_1);
        System.out.println(countNodes(tree.root));   // 7
        System.out.println(sumValues(tree.root));    // 81
        System.out.println(countEven(tree.root));    // 4
        System.out.println(maxValue(tree.root));     // 30
    }
}
