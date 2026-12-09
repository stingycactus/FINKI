import java.util.*;

public class LevelOrder {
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

    // solved example: one line, no level separation
    static void levelOrder(BNode<Integer> root) {
        Queue<BNode<Integer>> queue = new ArrayDeque<>();
        queue.add(root);
        while (!queue.isEmpty()) {
            BNode<Integer> node = queue.poll();
            System.out.printf("%s ", node.info);
            if (node.left != null) queue.add(node.left);
            if (node.right != null) queue.add(node.right);
        }
    }

    // exercise: rewrite with the levelSize snapshot loop
    static void levelStats(BNode<Integer> root) {
        // TODO: print level count (4), widest level (3),
        Queue<BNode<Integer>> queue = new ArrayDeque<>();
        queue.add(root);
        int levelCount = 0;
        int widestLevel = 0;
        while (!queue.isEmpty()) {
            int levelSize = queue.size();
            for (int i = 0; i < levelSize; i++) {
                BNode<Integer> node = queue.poll();
                if (i == levelSize - 1) System.out.println(node.info);
                if (node.left != null) queue.add(node.left);
                if (node.right != null) queue.add(node.right);
            }
            levelCount++;
            widestLevel = Math.max(widestLevel, levelSize);
            System.out.println(levelCount);
            System.out.println(widestLevel);
        }
        // then the last node of each level: 10, 20, 30, 6 (one per line)
    }

    public static void main(String[] args) {
        BTree<Integer> tree = buildTree(TREE_1);
        levelOrder(tree.root);            // 10 5 20 3 7 30 6
        levelStats(tree.root);
    }
}
