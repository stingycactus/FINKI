import java.util.*;

public class HopLimit {

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        int n = Integer.parseInt(in.nextLine().trim());
        int m = Integer.parseInt(in.nextLine().trim());

        Map<Integer, Set<Integer>> graph = new TreeMap<>();
        for (int i = 0; i < n; i++) {
            graph.computeIfAbsent(i, key -> new HashSet<>());
        }
        for (int i = 0; i < m; i++) {
            String[] parts = in.nextLine().trim().split("\\s+");
            int first = Integer.parseInt(parts[0]);
            int second = Integer.parseInt(parts[1]);
            graph.get(first).add(second);
            graph.get(second).add(first);
        }

        int k = Integer.parseInt(in.nextLine().trim());
        int bestRouterHops = 0;
        Integer bestRouter = null;
        for (Integer router : graph.keySet()) {
            int reachCount = countReaches(router, graph, k);
            if (bestRouter == null || reachCount > bestRouterHops) {
                bestRouterHops = reachCount;
                bestRouter = router;
            }
        }
        System.out.println(bestRouter);
    }

    private static int countReaches(Integer router, Map<Integer, Set<Integer>> graph, int k) {
        int[] distance = new int[graph.size()];
        Arrays.fill(distance, -1);                 // -1 = not reached
        distance[router] = 0;

        Queue<Integer> queue = new ArrayDeque<>();
        queue.add(router);
        int count = 0;

        while (!queue.isEmpty()) {
            int current = queue.poll();
            if (distance[current] <= k) {
                count++;
            }
            for (int neighbor : graph.get(current)) {
                if (distance[neighbor] == -1) {
                    distance[neighbor] = distance[current] + 1;
                }
                queue.add(neighbor);
            }
        }
        return count;
    }
}
