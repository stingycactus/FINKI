import java.util.*;

class BNode<E> {
    public E info;
    public BNode<E> left;
    public BNode<E> right;
    public BNode<E> parent;

    static int LEFT = 1;
    static int RIGHT = 2;

    public BNode(E info) {
        this.info = info;
        this.parent = null;
        left = null;
        right = null;
    }

    public BNode(E info, BNode<E> parent) {
        this.info = info;
        this.parent = parent;
        left = null;
        right = null;
    }
}

class BTree<E> {
    public BNode<E> root;

    public BTree() {
        root = null;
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

@SuppressWarnings("unchecked")
public class PathToRouter {
    static int count=0;
    static List<String> elements = new ArrayList<>();
    static void countAndCollect(BNode<String> node, BTree<String> tree) {
        if (node == tree.root) {
            elements.add(node.info);
            return;
        }
        count++;
        elements.add(node.info);
        countAndCollect(node.parent, tree);
    }
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();
        BTree<String> tree = new BTree<String>();
        Map<String, BNode<String>> nodes = new HashMap<>();

        String rootValue = sc.next();
        tree.makeRoot(rootValue);
        nodes.put(rootValue, tree.root);

        for (int i = 1; i < n; i++) {
            String parentValue = sc.next();
            String childValue = sc.next();
            String side = sc.next();
            BNode<String> child = tree.addChild(nodes.get(parentValue),
                    side.equals("L") ? BNode.LEFT : BNode.RIGHT, childValue);
            nodes.put(childValue, child);
        }
        int q = sc.nextInt();
        for (int i = 0; i < q; i++) {
            BNode<String> node = nodes.get(sc.next());
            // vashiot kod ovde
            count = 0;
            elements.clear();
            countAndCollect(node, tree);
            System.out.printf("%d %s%n", count, String.join(" ", elements));
        }
    }

}
