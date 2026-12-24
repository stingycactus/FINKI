import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Queue;
import java.util.Scanner;

public class Step6Distances {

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

    // SOLVED: the number of stops from start to every station, -1 if you can't get there.
    static int[] distancesFrom(List<List<Integer>> graph, int start) {
        int[] distance = new int[graph.size()];
        Arrays.fill(distance, -1);
        distance[start] = 0;
        Queue<Integer> queue = new ArrayDeque<>();
        queue.add(start);

        while (!queue.isEmpty()) {
            int current = queue.poll();
            for (Integer neighbor : graph.get(current)) {
                if (distance[neighbor] == -1) {
                    distance[neighbor] = distance[current] + 1;
                    queue.add(neighbor);
                }
            }
        }
        return distance;
    }

    // EXERCISE 6: the fewest stops from start to end, -1 if you can't get there.
    // Write the BFS again yourself, don't call distancesFrom.
    static int fewestStops(List<List<Integer>> graph, int start, int end) {
        // TODO
        int[] distance = new int[graph.size()];
        Arrays.fill(distance, -1);                          // nobody visited yet
        distance[start] = 0;
        Queue<Integer> queue = new ArrayDeque<>();
        queue.add(start);

        while (!queue.isEmpty()) {
            int current = queue.poll();
            if (current == end) {
                return distance[current];
            }
            for (int neighbor : graph.get(current)) {
                if (distance[neighbor] == -1) {             // your missing visited check
                    distance[neighbor] = distance[current] + 1;
                    queue.add(neighbor);
                }
            }
        }
        return -1;
    }

    public static void main(String[] args) {
        List<List<Integer>> map = readGraph(new Scanner(MAP));

        System.out.println(Arrays.toString(distancesFrom(map, 0)));  // [0, 1, 1, 2, 3, -1, -1, -1]
        System.out.println(Arrays.toString(distancesFrom(map, 6)));  // [-1, -1, -1, -1, -1, 1, 0, -1]

        System.out.println(fewestStops(map, 0, 4));  // 3
        System.out.println(fewestStops(map, 4, 2));  // 2
        System.out.println(fewestStops(map, 0, 6));  // -1
        System.out.println(fewestStops(map, 7, 7));  // 0
    }
}
