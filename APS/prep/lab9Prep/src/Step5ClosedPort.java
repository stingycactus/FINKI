import java.util.*;

public class Step5ClosedPort {

    static final String MAP = "8\n6\n0 1\n0 2\n1 3\n2 3\n3 4\n5 6\n";
    static final String STAR = "4\n3\n0 1\n0 2\n0 3\n";   // 0 in the middle, 1, 2 and 3 around it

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

    // SOLVED: how many groups are left when the port on island "closed" shuts down.
    static int countGroupsWithout(List<List<Integer>> graph, int closed) {
        Set<Integer> visited = new HashSet<>();
        visited.add(closed);                      // the only new line compared to countGroups
        int groups = 0;
        for (int start = 0; start < graph.size(); start++) {
            if (!visited.contains(start)) {
                markGroup(start, graph, visited);
                groups++;
            }
        }
        return groups;
    }

    static void markGroup(int current, List<List<Integer>> graph, Set<Integer> visited) {
        visited.add(current);
        for (int neighbor : graph.get(current)) {
            if (!visited.contains(neighbor)) {
                markGroup(neighbor, graph, visited);
            }
        }
    }

    static int groupSize(int current, Map<Integer, Set<Integer>> graph, Set<Integer> visited) {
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

    // EXERCISE 5 (mock lab 1): read the graph, then the closed island,
    // and return the size of the largest group that is left.
    static int solve(Scanner scanner) {
        // TODO
        int vertexCount = scanner.nextInt();
        int edgeCount = scanner.nextInt();

        Map<Integer, Set<Integer>> graph = new TreeMap<>();
        for (int i = 0; i < vertexCount; i++) {
            graph.computeIfAbsent(i, k -> new HashSet<>());
        }

        for (int i = 0; i < edgeCount; i++) {
            int first = scanner.nextInt();
            int second = scanner.nextInt();
            graph.get(first).add(second);
            graph.get(second).add(first);
        }
        int P = scanner.nextInt();
        Set<Integer> visited = new HashSet<>();
        visited.add(P); // add so it doesnt get counted
        int largest = 0;
        for (Integer island : graph.keySet()) {
            if (!visited.contains(island)) {
                largest = Math.max(largest, groupSize(island, graph, visited));
            }
        }
        return largest;
    }

    public static void main(String[] args) {
        List<List<Integer>> map = readGraph(new Scanner(MAP));
        System.out.println(countGroupsWithout(map, 3));      // 4   {0,1,2} {4} {5,6} {7}
        System.out.println(countGroupsWithout(map, 7));      // 2   {0,1,2,3,4} {5,6}

        System.out.println(solve(new Scanner(MAP + "3")));   // 3
        System.out.println(solve(new Scanner(MAP + "7")));   // 5
        System.out.println(solve(new Scanner(MAP + "0")));   // 4   (1, 2, 3, 4 still hold together)
        System.out.println(solve(new Scanner(STAR + "0")));  // 1
        System.out.println(solve(new Scanner("1\n0\n0")));   // 0   (the only island is closed)
    }
}
