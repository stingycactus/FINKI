import java.util.*;

public class PreviousValue {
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
    static final String TREE_2 = "4\n4\n4 9 L\n4 2 R\n9 1 R";   // inorder: 9 1 4 2

    static Integer previous = null;      // null = nothing visited yet
    static int ascents = 0;
    static int descents = 0;

    // solved example
    static void countAscents(BNode<Integer> node) {
        if (node == null) return;
        countAscents(node.left);
        if (previous != null && node.info > previous) ascents++;
        previous = node.info;
        countAscents(node.right);
    }

    static int previousInt = Integer.MAX_VALUE;

    // exercise: count descents the same way (also needs its own reset, see main)
    static void countDescents(BNode<Integer> node) {
        // TODO
        if (node == null) return;
        countDescents(node.left);
        if (previousInt != Integer.MAX_VALUE && node.info < previousInt) descents++;
        previousInt = node.info;
        countDescents(node.right);
    }

    static void collectInorder(BNode<Integer> node, List<Integer> values) {
        if (node == null) return;
        collectInorder(node.left, values);
        values.add(node.info);
        collectInorder(node.right, values);
    } // then iter over list

    public static void main(String[] args) {
        BTree<Integer> tree2 = buildTree(TREE_2);
        countAscents(tree2.root);
        System.out.println(ascents);      // 1
        previous = null;
        countDescents(tree2.root);
        System.out.println(descents);     // 2

        // tree1: reset everything first
        previous = null;
        ascents = 0;
        descents = 0;
        BTree<Integer> tree1 = buildTree(TREE_1);
        countAscents(tree1.root);
        countDescents(tree1.root);
        System.out.println(ascents + " " + descents);   // 6 0
    }
}
