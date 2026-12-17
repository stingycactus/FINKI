public class BstBasics {

    // ===== starter classes (static nested, like the aud's BNode / BinarySearchTree) =====

    static class BNode<E extends Comparable<E>> {
        E info;
        BNode<E> left, right;

        BNode(E info) {
            this.info = info;
        }
    }

    static class BinarySearchTree<E extends Comparable<E>> {
        BNode<E> root;

        // public method = "wrapper": it starts the recursion at the root
        void insert(E value) {
            root = insert(value, root);
        }

        // 1.2: returns the node that should stand at this spot after inserting
        private BNode<E> insert(E value, BNode<E> node) {
            // TODO 1.2
            if (node == null) {
                return new BNode<>(value);
            }
            int c = value.compareTo(node.info);
            if (c < 0) node.left = insert(value, node.left);
            if (c > 0) node.right = insert(value, node.right);
            return node;
        }

        boolean contains(E value) {
            return contains(value, root);
        }

        // 1.1: solved in the README, type it in yourself
        private boolean contains(E value, BNode<E> node) {
            // TODO 1.1
            if (node == null) return false;
            int c = value.compareTo(node.info);
            if (c < 0) return contains(value, node.left);
            if (c > 0) return contains(value, node.right);
            return true;
        }

        // 1.3: no recursion needed, just walk
        E findMin() {
            // TODO 1.3
            BNode<E> current = root;
            if (current == null) return null;
            while (current.left != null) current = current.left;
            return current.info;
        }

        E findMax() {
            // TODO 1.3
            if (root == null) return null;
            return findMaxNode(root).info;
        }

        private BNode<E> findMaxNode(BNode<E> node) {
            if (node.right == null) return node;
            return findMaxNode(node.right);
        }

        void printInorder() {
            printInorder(root);
            System.out.println();
        }

        // 1.4: left subtree, this node, right subtree
        private void printInorder(BNode<E> node) {
            // TODO 1.4
            if (node == null) return;
            printInorder(node.left);
            System.out.print(node.info + " ");
            printInorder(node.right);
        }
    }

    // ===== your tests =====

    public static void main(String[] args) {
        BinarySearchTree<Integer> tree = new BinarySearchTree<>();
        int[] values = {8, 2, 11, 1, 5, 19, 3, 6, 13};
        for (int value : values) {
            tree.insert(value);
        }

        System.out.println(tree.contains(5));   // true
        System.out.println(tree.contains(7));   // false
        tree.printInorder();                    // 1 2 3 5 6 8 11 13 19
        System.out.println(tree.findMin());     // 1
        System.out.println(tree.findMax());     // 19

        tree.insert(5);                         // duplicate: ignored
        tree.printInorder();                    // 1 2 3 5 6 8 11 13 19

        BinarySearchTree<String> words = new BinarySearchTree<>();
        for (String word : new String[]{"mango", "apple", "pear", "banana", "kiwi"}) {
            words.insert(word);
        }
        words.printInorder();                   // apple banana kiwi mango pear
        System.out.println(words.findMin());    // apple

        BinarySearchTree<Integer> empty = new BinarySearchTree<>();
        System.out.println(empty.findMin());    // null
    }
}
