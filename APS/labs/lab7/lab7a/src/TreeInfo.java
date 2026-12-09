import java.util.*;

interface Tree<E> {
    public Node<E> root();
    public Node<E> parent(Node<E> node);
    public int childCount(Node<E> node);
    public void makeRoot(E elem);
    public Node<E> addChild(Node<E> node, E elem);
    public void remove(Node<E> node);
    public Iterator<E> children(Node<E> node);

    public interface Node<E> {
        public E getElement();
        public void setElement(E elem);
    }
}

class SLLTree<E> implements Tree<E> {

    class SLLNode<P> implements Tree.Node<P> {
        SLLNode<P> parent, sibling, firstChild;
        P element;

        public SLLNode(P o) {
            element = o;
            parent = sibling = firstChild = null;
        }

        public P getElement() { return element; }
        public void setElement(P o) { element = o; }
    }

    protected SLLNode<E> root;

    public SLLTree() { root = null; }

    public Tree.Node<E> root() { return root; }

    public Tree.Node<E> parent(Tree.Node<E> node) {
        return ((SLLNode<E>) node).parent;
    }

    public int childCount(Tree.Node<E> node) {
        SLLNode<E> tmp = ((SLLNode<E>) node).firstChild;
        int num = 0;
        while (tmp != null) {
            tmp = tmp.sibling;
            num++;
        }
        return num;
    }

    public void makeRoot(E elem) { root = new SLLNode<E>(elem); }

    public Tree.Node<E> addChild(Tree.Node<E> node, E elem) {
        SLLNode<E> tmp = new SLLNode<E>(elem);
        SLLNode<E> curr = (SLLNode<E>) node;
        tmp.sibling = curr.firstChild;
        curr.firstChild = tmp;
        tmp.parent = curr;
        return tmp;
    }

    public void remove(Tree.Node<E> node) {
        SLLNode<E> curr = (SLLNode<E>) node;
        if (curr.parent != null) {
            if (curr.parent.firstChild == curr) {
                curr.parent.firstChild = curr.sibling;
            } else {
                SLLNode<E> tmp = curr.parent.firstChild;
                while (tmp.sibling != curr) tmp = tmp.sibling;
                tmp.sibling = curr.sibling;
            }
        } else {
            root = null;
        }
    }

    class SLLTreeIterator<T> implements Iterator<T> {
        SLLNode<T> current;

        public SLLTreeIterator(SLLNode<T> node) { current = node; }

        public boolean hasNext() { return current != null; }

        public T next() {
            if (current == null) throw new NoSuchElementException();
            SLLNode<T> tmp = current;
            current = current.sibling;
            return tmp.getElement();
        }
    }

    public Iterator<E> children(Tree.Node<E> node) {
        return new SLLTreeIterator<E>(((SLLNode<E>) node).firstChild);
    }
}

@SuppressWarnings("unchecked")
public class TreeInfo {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();
        SLLTree<String> tree = new SLLTree<String>();
        Map<String, Tree.Node<String>> nodes = new HashMap<>();

        String rootValue = sc.next();
        tree.makeRoot(rootValue);
        nodes.put(rootValue, tree.root);

        for (int i = 1; i < n; i++) {
            String parentValue = sc.next();
            String childValue = sc.next();
            Tree.Node<String> child = tree.addChild(nodes.get(parentValue), childValue);
            nodes.put(childValue, child);
        }
        int q = sc.nextInt();
        for (int i = 0; i < q; i++) {
            Tree.Node<String> node = nodes.get(sc.next());
            // vashiot kod ovde
            Tree.Node<String> pointer = node;
            int steps = 0;
            while (tree.parent(pointer) != null) {
                steps++;
                pointer = tree.parent(pointer);
            }
            int totalDevicesWithoutNetwork = devicesWithoutNetwork(tree, nodes, node);
            int maxHops = hops(tree, nodes, node);
            System.out.printf("%d %d %d%n", steps, totalDevicesWithoutNetwork, maxHops);
            }
        }
    static int devicesWithoutNetwork(SLLTree<String> tree, Map<String, Tree.Node<String>> nodes, Tree.Node<String> node) {
        int total = 1;
        Iterator<String> children = tree.children(node);
        while (children.hasNext()) {
            total += devicesWithoutNetwork(tree, nodes, nodes.get(children.next()));
        }
        return total;
    }
    static int hops(SLLTree<String> tree, Map<String, Tree.Node<String>> nodes, Tree.Node<String> node) {
        int maxHops = 0;
        Iterator<String> children = tree.children(node);
        while (children.hasNext()) {
            int hopCount = 0;
            String child = children.next();
            hopCount += 1 + hops(tree, nodes, nodes.get(child));
            maxHops = Math.max(maxHops, hopCount);
        }
        return maxHops;
    }
}
