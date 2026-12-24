import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

public class Step4LargestGroup {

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

    // SOLVED: how many separate groups there are.
    static int countGroups(List<List<Integer>> graph) {
        Set<Integer> visited = new HashSet<>();   // one set, shared by all the DFS calls
        int groups = 0;
        for (int start = 0; start < graph.size(); start++) {
            if (!visited.contains(start)) {       // not in any group we already walked
                markGroup(start, graph, visited);
                groups++;
            }
        }
        return groups;
    }

    // Plain DFS: marks everything reachable from current.
    static void markGroup(int current, List<List<Integer>> graph, Set<Integer> visited) {
        visited.add(current);
        for (int neighbor : graph.get(current)) {
            if (!visited.contains(neighbor)) {
                markGroup(neighbor, graph, visited);
            }
        }
    }

    static int groupSize(int current, List<List<Integer>> graph, Set<Integer> visited) {
        // TODO: paste your groupSize from Step 3
        visited.add(current);
        int total = 1;
        for (Integer neighbor : graph.get(current)) {
            if (!visited.contains(neighbor)) {
                total += groupSize(neighbor, graph, visited);
            }
        }
        return total;
    }

    // EXERCISE 4: the size of the largest group.
    static int largestGroup(List<List<Integer>> graph) {
        // TODO
        int maxGroup = 0;                               // 0 is safer than MIN_VALUE
        Set<Integer> visited = new HashSet<>();         // one set for the whole loop
        for (int i = 0; i < graph.size(); i++) {
            if (!visited.contains(i)) {                 // start of a new group
                maxGroup = Math.max(maxGroup, groupSize(i, graph, visited));
            }
        }
        return maxGroup;
    }

    public static void main(String[] args) {
        List<List<Integer>> map = readGraph(new Scanner(MAP));
        List<List<Integer>> threeGroups = readGraph(new Scanner(THREE_GROUPS));

        System.out.println(countGroups(map));           // 3
        System.out.println(countGroups(threeGroups));   // 3

        System.out.println(largestGroup(map));          // 5
        System.out.println(largestGroup(threeGroups));  // 3   (not the group of island 0)
    }
}
