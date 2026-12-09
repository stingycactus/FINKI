import java.util.*;

public class TreeFromInput {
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
        Scanner in = new Scanner(input);
        BTree<Integer> tree = new BTree<>();
        Map<Integer, BNode<Integer>> nodes = new HashMap<>();
        int nodeCount = in.nextInt();
        int rootValue = in.nextInt();
        tree.makeRoot(rootValue);
        nodes.put(rootValue, tree.root);
        for (int i = 1; i < nodeCount; i++) {
            int parent = in.nextInt();
            int child = in.nextInt();
            String side = in.next();
            int where = side.equals("L") ? BNode.LEFT : BNode.RIGHT;
            BNode<Integer> parentNode = nodes.get(parent);                    // 1. find the parent node by its value
            BNode<Integer> childNode  = tree.addChild(parentNode, where, child); // 2. create the child and attach it
            nodes.put(child, childNode);                                      // 3. remember it, it may be a parent later
        }
        return tree;
    }

    static final String TREE_1 = "7\n10\n10 5 L\n10 20 L\n5 3 L\n5 7 R\n7 6 L\n20 30 R";

    public static void main(String[] args) {
        BTree<Integer> tree = buildTree(TREE_1);
        System.out.println(tree.root.left.info);
        System.out.println(tree.root.right.left);
        System.out.println(tree.root.left.right.left.parent.info);
        // step 2: change "10 20 R" to "10 20 L" in TREE_1 and read the exception
    }
}