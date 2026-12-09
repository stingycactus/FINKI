import java.util.*;

public class LevelByLevel {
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
        String name = in.nextLine();
        BTree<String> tree = new BTree<>();
        tree.makeRoot(name);
        Map<String, BNode<String>> nodes = new HashMap<>();
        nodes.put(name, tree.root);
        for (int i = 0; i < n - 1; i++) {
            String line = in.nextLine();
            String[] parts = line.trim().split("\\s+");
            String upper = parts[0];
            String lower = parts[1];
            String side = parts[2];
            int where = side.equals("L") ? BNode.LEFT : BNode.RIGHT;
            BNode<String> lowerNode = tree.addChild(nodes.get(upper), where, lower);
            nodes.put(lower, lowerNode);
        }

        Queue<BNode<String>> queue = new ArrayDeque<>();
        queue.add(tree.root);
        while (!queue.isEmpty()) {
            int levelSize = queue.size();
            List<String> levelNames = new ArrayList<>();
            for (int i = 0; i < levelSize; i++) {
                BNode<String> node = queue.poll();
                levelNames.add(node.info);
                if (node.left != null) queue.add(node.left);
                if (node.right != null) queue.add(node.right);
            }
            System.out.println(String.join(" ", levelNames));
        }
    }
}
