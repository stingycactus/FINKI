import java.util.*;

class Heap<E extends Comparable<E>> {

    private E elements[];
    private int size;

    @SuppressWarnings("unchecked")
    public Heap(int capacity) {
        elements = (E[]) new Comparable[capacity];
        size = 0;
    }

    public int getParent(int i) {
        return (i + 1) / 2 - 1;
    }

    public int getLeft(int i) {
        return (i + 1) * 2 - 1;
    }

    public int getRight(int i) {
        return (i + 1) * 2;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public E getAt(int i) {
        return elements[i];
    }

    void swap(int i, int j) {
        E tmp = elements[i];
        elements[i] = elements[j];
        elements[j] = tmp;
    }

    // go dodava x vo heap-ot
    public void insert(E x) {
        // vashiot kod ovde
        int index = size;
        elements[index] = x;
        size++;
        while (index > 0 && elements[index].compareTo(elements[getParent(index)]) > 0) {
            swap(index, getParent(index));
            index = getParent(index);
        }
    }

    // go vrakja najgolemiot element (bez da go otstrani)
    public E getMax() {
        // vashiot kod ovde
        if (isEmpty()) {
            System.out.println("PRAZNO");
            return null;
        }
        return elements[0];
    }

    // go otstranuva i vrakja najgolemiot element
    public E removeMax() {
        // vashiot kod ovde
        if (isEmpty()) {
            System.out.println("PRAZNO");
            return null;
        }
        E tempMax = elements[0];
        elements[0] = elements[size - 1];
        size--;
        int index = 0;
        while (true) {
            int left = getLeft(index);
            int right = getRight(index);
            if (left >= size) break;

            int bigger = left;
            if (right < size && elements[right].compareTo(elements[left]) > 0) bigger = right;

            if (elements[index].compareTo(elements[bigger]) >= 0) break;

            swap(index, bigger);
            index = bigger;
        }
        return tempMax;
    }
}

@SuppressWarnings("unchecked")
public class SlowQueries {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();
        Heap<Integer> heap = new Heap<>(n);
        for (int i = 0; i < n; i++) {
            String op = sc.next();
            // vashiot kod ovde
            if (op.equals("DODADI")) {
                int x = sc.nextInt();
                heap.insert(x);
            } else if (op.equals("NAJBAVNO")) {
                if (heap.getMax()!=null) System.out.println(heap.getMax());
            } else if (op.equals("OPTIMIZIRAJ")) {
                Integer removed = heap.removeMax();
                if (removed!=null) System.out.println(removed);
            }
        }

        // pechatenje na nizata na krajot
        if (heap.isEmpty()) {
            System.out.println("PRAZNO");
        } else {
            for (int i = 0; i < heap.size(); i++) {
                System.out.printf("%d ",heap.getAt(i));
            }
        }
    }
}
