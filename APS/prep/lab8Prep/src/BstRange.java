import java.util.ArrayList;
import java.util.List;

public class BstRange {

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
            if (node == null) {
                return new BNode<>(value);
            }
            int c = value.compareTo(node.info);
            if (c < 0) node.left = insert(value, node.left);
            if (c > 0) node.right = insert(value, node.right);
            return node;
        }

        List<E> valuesInRange(E low, E high) {
            List<E> result = new ArrayList<>();
            collectInRange(root, low, high, result);
            return result;
        }

        // 2.1: add every value in [low, high] to result, in increasing order
        private void collectInRange(BNode<E> node, E low, E high, List<E> result) {
            // TODO 2.1
            if (node == null) return;
            collectInRange(node.left, low, high, result);
            if (node.info.compareTo(low) >= 0 && node.info.compareTo(high) <= 0) result.add(node.info);
            collectInRange(node.right, low, high, result);
        }
    }

    // 2.2: print in the lab's format: count on line 1, values on line 2 only if count > 0
    static void report(BinarySearchTree<Integer> tree, int low, int high) {
        // TODO 2.2
        List<Integer> found = tree.valuesInRange(low, high);
        System.out.println(found.size());
        if (!found.isEmpty()) {
            for (int value : found) System.out.print(value + " ");
            System.out.println();
        }
    }

    public static void main(String[] args) {
        BinarySearchTree<Integer> tree = new BinarySearchTree<>();
        int[] ids = {50, 30, 70, 20, 40, 60, 80, 30, 65, 35};   // 30 twice: second one ignored
        for (int id : ids) {
            tree.insert(id);
        }

        System.out.println(tree.valuesInRange(35, 65));  // [35, 40, 50, 60, 65]
        System.out.println(tree.valuesInRange(10, 20));  // [20]
        System.out.println(tree.valuesInRange(81, 90));  // []

        report(tree, 35, 65);
        // 5
        // 35 40 50 60 65
        report(tree, 81, 90);
        // 0
    }
}
