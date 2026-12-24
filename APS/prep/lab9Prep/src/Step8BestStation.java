import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Queue;
import java.util.Scanner;

public class Step8BestStation {

    static final String MAP = "8\n6\n0 1\n0 2\n1 3\n2 3\n3 4\n5 6\n";
    static final String THREE_GROUPS = "6\n3\n0 1\n2 3\n3 4\n";   // 0-1   2-3-4   5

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

    // SOLVED: the station with the most stations EXACTLY "stops" stops away.
    // On a tie, the LARGEST number.
    static int bestExactly(List<List<Integer>> graph, int stops) {
        int bestStation = 0;
        int bestCount = -1;
        for (int start = 0; start < graph.size(); start++) {
            int count = countExactly(graph, start, stops);   // a new BFS for every start
            if (count >= bestCount) {                        // >= : a later station wins a tie
                bestCount = count;
                bestStation = start;
            }
        }
        return bestStation;
    }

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
                continue;
            }
            for (Integer neighbor : graph.get(current)) {
                if (distance[neighbor] == -1) {
                    distance[neighbor] = distance[current] + 1;
                    queue.add(neighbor);
                }
            }
        }
        return count;
    }

    static int countWithin(List<List<Integer>> graph, int start, int stops) {
        // TODO: paste your countWithin from Step 7
        int[] distance = new int[graph.size()];
        Arrays.fill(distance, -1);
        distance[start] = 0;
        Queue<Integer> queue = new ArrayDeque<>();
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
        return count -1;
    }

    // EXERCISE 8 (mock lab 2): read the graph, then the number of stops on the ticket,
    // and return the station that reaches the most OTHER stations. On a tie, the SMALLEST number.
    static int solve(Scanner scanner) {
        // TODO
        List<List<Integer>> graph = readGraph(scanner);
        int stops = scanner.nextInt();

        int bestStation = 0;
        int bestCount = -1;
        for (int start = 0; start < graph.size(); start++) {
            int count = countWithin(graph, start, stops);
            if (count > bestCount) {          // > keeps the smallest number on a tie
                bestCount = count;
                bestStation = start;
            }
        }
        return bestStation;
    }
    public static void main(String[] args) {
        List<List<Integer>> map = readGraph(new Scanner(MAP));
        System.out.println(bestExactly(map, 2));                     // 4   (1, 2 and 4 tie)

        System.out.println(solve(new Scanner(MAP + "2")));           // 1   (1, 2 and 3 tie with 4 stations)
        System.out.println(solve(new Scanner(MAP + "1")));           // 3
        System.out.println(solve(new Scanner(MAP + "0")));           // 0   (nobody goes anywhere: all tie)
        System.out.println(solve(new Scanner(THREE_GROUPS + "2")));  // 2
    }
}
