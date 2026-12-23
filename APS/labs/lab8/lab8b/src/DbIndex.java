import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class DbIndex {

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
            // TODO: insert value (ignore duplicates)
            root = insert(value, root);
        }

        public BNode<E> insert(E value, BNode<E> node) {
            if (node == null) return new BNode<>(value);
            int c = value.compareTo(node.info);
            if (c < 0) node.left = insert(value, node.left);
            if (c > 0) node.right = insert(value, node.right);
            return node;
        }

        List<E> valuesInRange(E low, E high) {
            List<E> result = new ArrayList<>();
            // TODO: fill result with every value in [low, high], in increasing order
            collectInRange(root, low, high, result);
            return result;
        }
        public void collectInRange(BNode<E> node, E low, E high, List<E> result) {
            if (node == null) return;
            collectInRange(node.left, low, high, result);
            if (node.info.compareTo(low) >= 0 && node.info.compareTo(high) <= 0) result.add(node.info);
            collectInRange(node.right, low, high, result);
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int count = scanner.nextInt();
        BinarySearchTree<Integer> tree = new BinarySearchTree<>();
        for (int index = 0; index < count; index++) {
            tree.insert(scanner.nextInt());
        }
        int low = scanner.nextInt();
        int high = scanner.nextInt();

        // TODO: print the count, then the IDs on the second line if the count > 0
        List<Integer> inRange = tree.valuesInRange(low, high);
        System.out.println(inRange.size());
        if (!inRange.isEmpty()) {
            for (Integer i : inRange) {
                System.out.printf("%d ", i);
            }
        }
    }
}
