import java.util.*;

public class SortedValues {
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
        Scanner in = new Scanner(System.in);
        int n = Integer.parseInt(in.nextLine());
        int value = Integer.parseInt(in.nextLine());
        BTree<Integer> tree = new BTree<>();
        tree.makeRoot(value);
        Map<Integer, BNode<Integer>> nodes = new HashMap<>();
        nodes.put(value, tree.root);
        for (int i = 0; i < n - 1; i++) {
            String line = in.nextLine();
            String[] parts = line.trim().split("\\s+");
            int upper = Integer.parseInt(parts[0]);
            int lower = Integer.parseInt(parts[1]);
            String side = parts[2];
            int where = side.equals("L") ? BNode.LEFT : BNode.RIGHT;
            BNode<Integer> lowerNode = tree.addChild(nodes.get(upper), where, lower);
            nodes.put(lower, lowerNode);
        }
        List<Integer> values = new ArrayList<>();
        collect(tree.root, values);
        Collections.sort(values);
        StringBuilder out = new StringBuilder();
        for (int value : values) out.append(out.length() == 0 ? "" : " ").append(value);
        System.out.println(out);
    }

    static void collect(BNode<Integer> node, List<Integer> values) {
        if (node == null) return;
        values.add(node.info);
        collect(node.left, values);
        collect(node.right, values);
    }
}
