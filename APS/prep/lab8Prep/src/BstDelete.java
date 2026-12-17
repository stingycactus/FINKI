public class BstDelete {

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
            // TODO: paste your insert from BstBasics
            if (node == null) return new BNode<>(value);
            int c = value.compareTo(node.info);
            if (c < 0) node.left = insert(value, node.left);
            if (c > 0) node.right = insert(value, node.right);
            return node;
        }

        BNode<E> findMinNode(BNode<E> node) {
            // TODO 4.1 (walk left)
            if (node.left == null) return node;
            return findMinNode(node.left);
        }

        void remove(E value) {
            root = remove(value, root);
        }

        // 4.2: returns what should stand at this spot after removing value
        private BNode<E> remove(E value, BNode<E> node) {
            // TODO 4.2
            if (node == null) return null;
            int c = value.compareTo(node.info);
            if (c == 0) {
                // case 1: leaf → nothing replaces it
                if (node.left == null && node.right == null) return null;

                // case 2: one child → that child moves up into this spot
                if (node.left == null) return node.right;
                if (node.right == null) return node.left;

                // case 3: two children → keep the node, swap in the next bigger value
                BNode<E> smallestOnRight = findMinNode(node.right);
                node.info = smallestOnRight.info;                 // copy 3 into node 2's spot
                node.right = remove(node.info, node.right);       // delete the old 3 down there
                return node;
            }
            if (c<0) node.left = remove(value, node.left);
            if (c<0) node.right = remove(value, node.right);
            return node;
        }

        void printPreorder() {
            printPreorder(root);
            System.out.println();
        }

        private void printPreorder(BNode<E> node) {
            if (node == null) return;
            System.out.print(node.info + " ");
            printPreorder(node.left);
            printPreorder(node.right);
        }
    }

    public static void main(String[] args) {
        BinarySearchTree<Integer> tree = new BinarySearchTree<>();
        int[] values = {8, 2, 11, 1, 5, 19, 3, 6, 13};
        for (int value : values) {
            tree.insert(value);
        }
        tree.printPreorder();   // 8 2 1 5 3 6 11 19 13

        tree.remove(13);        // case 1: leaf
        tree.printPreorder();   // 8 2 1 5 3 6 11 19

        tree.remove(11);        // case 2: one child (19 moves up)
        tree.printPreorder();   // 8 2 1 5 3 6 19

        tree.remove(2);         // case 3: two children (replaced by 3, the min of its right subtree)
        tree.printPreorder();   // 8 3 1 5 6 19

        tree.remove(8);         // case 3 on the root
        tree.printPreorder();   // 19 3 1 5 6

        tree.remove(100);       // not in the tree: nothing happens
        tree.printPreorder();   // 19 3 1 5 6
    }
}
