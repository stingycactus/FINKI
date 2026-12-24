import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Queue;
import java.util.Scanner;

public class Step7StopLimit {

    static final String MAP = "8\n6\n0 1\n0 2\n1 3\n2 3\n3 4\n5 6\n";

    // Given from here on. Compare it with your Step 1.
    static List<List<Integer>> readGraph(Scanner scanner) {
        int vertexCount = scanner.nextInt();
        int edgeCount = scanner.nextInt();

        List<List<Integer>> graph = new ArrayList<>();
        for (int vertex = 0; vertex < vertexCount; vertex++) {
            graph.add(new ArrayList<>());
        }

        for (int edge = 0; edge < edgeCount; edge++) {
            int first = scanner.nextInt();
            int second = scanner.nextInt();
            graph.get(first).add(second);
            graph.get(second).add(first);
        }
        return graph;
    }

    // SOLVED: how many stations are EXACTLY "stops" stops away from start.
    static int countExactly(List<List<Integer>> graph, int start, int stops) {
        int[] distance = new int[graph.size()];
        Arrays.fill(distance, -1);
        Queue<Integer> queue = new ArrayDeque<>();
        distance[start] = 0;
        queue.add(start);
        int count = 0;

        while (!queue.isEmpty()) {
            int current = queue.poll();
            if (distance[current] == stops) {
                count++;
                continue;                         // the ticket ends here: don't look at the neighbors
            }
            for (int neighbor : graph.get(current)) {
                if (distance[neighbor] == -1) {
                    distance[neighbor] = distance[current] + 1;
                    queue.add(neighbor);
                }
            }
        }
        return count;
    }

    // EXERCISE 7: how many OTHER stations are AT MOST "stops" stops away from start.
    static int countWithin(List<List<Integer>> graph, int start, int stops) {
        // TODO
        int[] distance = new int[graph.size()];
        Arrays.fill(distance, -1);
        Queue<Integer> queue = new ArrayDeque<>();
        distance[start] = 0;
        queue.add(start);
        int count = 0;
        while (!queue.isEmpty()) {
            int current = queue.poll();
            if (distance[current] <= stops) {
                count++;
            }
            for (Integer neighbor : graph.get(current)) {
                if (distance[neighbor] == -1) {
                    distance[neighbor] = distance[current] + 1;
                    queue.add(neighbor);
                }
            }
        }
        return count - 1;
    }

    public static void main(String[] args) {
        List<List<Integer>> map = readGraph(new Scanner(MAP));

        System.out.println(countExactly(map, 0, 2));   // 1   (station 3)
        System.out.println(countExactly(map, 1, 2));   // 2   (stations 2 and 4)

        System.out.println(countWithin(map, 0, 2));    // 3   (1, 2, 3)
        System.out.println(countWithin(map, 1, 2));    // 4   (0, 3, 2, 4)
        System.out.println(countWithin(map, 0, 100));  // 4   (5, 6 and 7 are never reachable)
        System.out.println(countWithin(map, 7, 2));    // 0
        System.out.println(countWithin(map, 0, 0));    // 0   (start doesn't count)
    }
}
