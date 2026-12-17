public class BstHeight {

    static class BNode<E extends Comparable<E>> {
        E info;
        BNode<E> left, right;

        BNode(E info) {
            this.info = info;
        }
    }

    static class BinarySearchTree<E extends Comparable<E>> {
        BNode<E> root;

        void insert(E value) {
            root = insert(value, root);
        }

        private BNode<E> insert(E value, BNode<E> node) {
            if (node == null) return new BNode<>(value);
            int c = value.compareTo(node.info);
            if (c < 0) node.left = insert(value, node.left);
            if (c > 0) node.right = insert(value, node.right);
            return node;
        }

        // 3.1: empty tree = -1, single node = 0
        int height(BNode<E> node) {
            // TODO 3.1
            if (node == null) return -1;
            return 1 + Math.max(height(node.left), height(node.right));
        }

        // 3.2
        int countNodes(BNode<E> node) {
            // TODO 3.2
            if (node == null) return 0;
            return 1 + countNodes(node.left) + countNodes(node.right);
        }

        // 3.3: every node: |height(left) - height(right)| <= 1
        boolean isBalanced(BNode<E> node) {
            // TODO 3.3
            if (node == null) return true;

            int leftHeight = height(node.left);
            int rightHeight = height(node.right);
            boolean thisNodeOk = Math.abs(leftHeight - rightHeight) <= 1;

            return thisNodeOk && isBalanced(node.left) && isBalanced(node.right);
        }
    }

    static BinarySearchTree<Integer> build(int... values) {
        BinarySearchTree<Integer> tree = new BinarySearchTree<>();
        for (int value : values) {
            tree.insert(value);
        }
        return tree;
    }

    static void describe(String name, BinarySearchTree<Integer> tree) {
        System.out.println(name + ": height " + tree.height(tree.root)
                + ", nodes " + tree.countNodes(tree.root)
                + ", balanced " + tree.isBalanced(tree.root));
    }

    public static void main(String[] args) {
        describe("lab tree", build(8, 2, 11, 1, 5, 19, 3, 6, 13)); // lab tree: height 3, nodes 9, balanced false
        describe("sorted", build(1, 2, 3, 4, 5, 6, 7));            // sorted: height 6, nodes 7, balanced false
        describe("perfect", build(4, 2, 6, 1, 3, 5, 7));           // perfect: height 2, nodes 7, balanced true
        describe("empty", build());                                // empty: height -1, nodes 0, balanced true
    }
}
