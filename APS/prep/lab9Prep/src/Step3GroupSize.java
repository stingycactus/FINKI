import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

public class Step3GroupSize {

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

    // SOLVED: how many people live on all islands reachable from current (current included).
    static int totalResidents(int current, List<List<Integer>> graph, int[] residents, Set<Integer> visited) {
        visited.add(current);
        int total = residents[current];
        for (int neighbor : graph.get(current)) {
            if (!visited.contains(neighbor)) {
                total += totalResidents(neighbor, graph, residents, visited);
            }
        }
        return total;
    }

    // EXERCISE 3: how many islands are reachable from current (current included).
    static int groupSize(int current, List<List<Integer>> graph, Set<Integer> visited) {
        // TODO
        visited.add(current);
        int total = 1;                                              // this island
        for (Integer neighbor : graph.get(current)) {
            if (!visited.contains(neighbor)) {
                total += groupSize(neighbor, graph, visited);       // no "1 +" here
            }
        }
        return total;
    }

    public static void main(String[] args) {
        List<List<Integer>> map = readGraph(new Scanner(MAP));
        int[] residents = {10, 20, 30, 40, 50, 60, 70, 80};   // island 0 has 10 people, island 1 has 20...

        System.out.println(totalResidents(0, map, residents, new HashSet<>()));  // 150
        System.out.println(totalResidents(5, map, residents, new HashSet<>()));  // 130

        System.out.println(groupSize(0, map, new HashSet<>()));  // 5
        System.out.println(groupSize(6, map, new HashSet<>()));  // 2
        System.out.println(groupSize(7, map, new HashSet<>()));  // 1
    }
}
