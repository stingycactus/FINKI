import java.util.Arrays;

public class HeapSort {

    // 0-indexed array: children of index are 2*index+1 and 2*index+2
    // (the lecture is 1-indexed: children of j are 2j and 2j+1)

    static void swap(int[] array, int first, int second) {
        int temp = array[first];
        array[first] = array[second];
        array[second] = temp;
    }

    // 6.1 (lecture: ADJUST): push array[index] down until both children are smaller.
    // Only look at positions < size.
    static void siftDown(int[] array, int index, int size) {
        // TODO 6.1
    }

    // 6.2: call siftDown on every non-leaf, from the last one back to the root
    static void buildMaxHeap(int[] array) {
        // TODO 6.2
    }

    // 6.3 (lecture: HSORT): build the heap, then repeatedly move the max to the end
    static void heapSort(int[] array) {
        // TODO 6.3
    }

    public static void main(String[] args) {
        int[] small = {4, 10, 3, 5, 1};
        buildMaxHeap(small);
        System.out.println(Arrays.toString(small));   // [10, 5, 3, 4, 1]

        int[] lecture = {32, 9, 75, 5, 63, 12, 58, 20, 46, 27};
        buildMaxHeap(lecture);
        System.out.println(Arrays.toString(lecture)); // [75, 63, 58, 46, 27, 12, 32, 20, 5, 9]

        int[] toSort = {32, 9, 75, 5, 63, 12, 58, 20, 46, 27};
        heapSort(toSort);
        System.out.println(Arrays.toString(toSort));  // [5, 9, 12, 20, 27, 32, 46, 58, 63, 75]

        int[] edge = {};
        heapSort(edge);
        System.out.println(Arrays.toString(edge));    // []
    }
}
