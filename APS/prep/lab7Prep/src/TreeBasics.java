public class TreeBasics {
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
        BTree<Integer> tree = new BTree<>();
        tree.makeRoot(10);
        BNode<Integer> five = tree.addChild(tree.root, BNode.LEFT, 5);
        BNode<Integer> three = tree.addChild(five, BNode.LEFT, 3);
        BNode<Integer> seven = tree.addChild(five, BNode.RIGHT, 7);
        BNode<Integer> six = tree.addChild(seven, BNode.LEFT, 6);
        BNode<Integer> twenty = tree.addChild(tree.root, BNode.RIGHT, 20);
        BNode<Integer> thirty = tree.addChild(twenty, BNode.RIGHT, 30);
        System.out.println(tree.root.left.info);
        System.out.println(tree.root.right.left);
        System.out.println(tree.root.left.right.left.parent.info);
    }
}
