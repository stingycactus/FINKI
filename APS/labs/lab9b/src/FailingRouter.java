import java.util.*;

public class FailingRouter {

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        int n = Integer.parseInt(in.nextLine());
        int m = Integer.parseInt(in.nextLine());
        Map<Integer, Set<Integer>> graph = new TreeMap<>();
        for (int i = 0; i < n; i++) {
            graph.computeIfAbsent(i, k -> new HashSet<>());
        }
        for (int i = 0; i < m; i++) {
            String line = in.nextLine();
            String[] parts = line.trim().split("\\s+");
            int first = Integer.parseInt(parts[0]);
            int second = Integer.parseInt(parts[1]);
            graph.get(first).add(second);
            graph.get(second).add(first);
        }
        int failedRouter = Integer.parseInt(in.nextLine());
        Set<Integer> visited = new HashSet<>();
        visited.add(failedRouter);
        int largestSize = 0;
        for (Integer router : graph.keySet()) {
            if (!visited.contains(router)) {
                largestSize = Math.max(largestSize, groupSize(router, graph, visited));
            }
        }
        System.out.println(largestSize);
    }

    private static int groupSize(Integer router, Map<Integer, Set<Integer>> graph, Set<Integer> visited) {
        visited.add(router);
        int total = 1;
        for (Integer neighbor : graph.get(router)) {
            if (!visited.contains(neighbor)) {
                total += groupSize(neighbor, graph, visited);
            }
        }
        return total;
    }
}
