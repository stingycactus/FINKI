import java.util.*;

public class Traversals {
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
    static void preorder(BNode<Integer> node) {
        if (node == null) return;
        System.out.print(node.info + " ");   // node first
        preorder(node.left);
        preorder(node.right);
    }

    // exercise
    static void inorder(BNode<Integer> node) {
        // TODO
        if (node == null) return;
        inorder(node.left);
        System.out.printf("%s ", node.info);
        inorder(node.right);
    }

    static void postorder(BNode<Integer> node) {
        // TODO
        if (node == null) return;
        postorder(node.left);
        postorder(node.right);
        System.out.printf("%s ", node.info);
    }

    static void collectPreorder(BNode<Integer> node, List<Integer> values) {
        // TODO
        if (node == null) return;
        values.add(node.info);
        collectPreorder(node.left, values);
        collectPreorder(node.right, values);
    }

    public static void main(String[] args) {
        BTree<Integer> tree = buildTree(TREE_1);
        preorder(tree.root);                          // 10 5 3 7 6 20 30
        System.out.println();
        inorder(tree.root);                           // 3 5 6 7 10 20 30
        System.out.println();
        postorder(tree.root);                         // 3 6 7 5 30 20 10
        System.out.println();

        List<Integer> values = new ArrayList<>();
        collectPreorder(tree.root, values);
        System.out.println(values.size());            // 7
        System.out.println(values);                   // [10, 5, 3, 7, 6, 20, 30]
    }
}
