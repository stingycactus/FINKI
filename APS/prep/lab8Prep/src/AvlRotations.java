public class AvlRotations {

    // AVL node: like a BST node, plus its height (leaf = 0)
    static class AvlNode {
        int info;
        int height;
        AvlNode left, right;

        AvlNode(int info) {
            this.info = info;
        }
    }

    static class AvlTree {
        AvlNode root;

        static int height(AvlNode node) {
            return (node == null) ? -1 : node.height;
        }

        static void updateHeight(AvlNode node) {
            node.height = 1 + Math.max(height(node.left), height(node.right));
        }

        // 5.1: left child goes up, node goes down to the right. Return the new top.
        static AvlNode rotateRight(AvlNode node) {
            return node; // TODO 5.1
        }

        // 5.1: mirror image of rotateRight
        static AvlNode rotateLeft(AvlNode node) {
            return node; // TODO 5.1
        }

        void insert(int value) {
            root = insert(value, root);
        }

        // 5.2: normal BST insert, then fix the height and rebalance on the way back up
        private AvlNode insert(int value, AvlNode node) {
            return node; // TODO 5.2
        }

        void printPreorder() {
            printPreorder(root);
            System.out.println("(height " + height(root) + ")");
        }

        private void printPreorder(AvlNode node) {
            if (node == null) return;
            System.out.print(node.info + " ");
            printPreorder(node.left);
            printPreorder(node.right);
        }
    }

    static AvlTree build(int... values) {
        AvlTree tree = new AvlTree();
        for (int value : values) {
            tree.insert(value);
        }
        return tree;
    }

    public static void main(String[] args) {
        build(30, 20, 10).printPreorder();   // 20 10 30 (height 1)   left-left:   one right rotation
        build(10, 20, 30).printPreorder();   // 20 10 30 (height 1)   right-right: one left rotation
        build(30, 10, 20).printPreorder();   // 20 10 30 (height 1)   left-right:  double rotation
        build(10, 30, 20).printPreorder();   // 20 10 30 (height 1)   right-left:  double rotation

        build(1, 2, 3, 4, 5, 6, 7).printPreorder();
        // 4 2 1 3 6 5 7 (height 2)   (a plain BST would be a chain of height 6)

        build(1, 2, 3, 4, 5, 6, 7, 13, 12, 11, 10, 9, 8).printPreorder();
        // 7 4 2 1 3 6 5 10 9 8 12 11 13 (height 3)
    }
}
