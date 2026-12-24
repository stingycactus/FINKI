import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Step2MostNeighbors {

    static final String MAP = "8\n6\n0 1\n0 2\n1 3\n2 3\n3 4\n5 6\n";
    static final String LINE = "4\n3\n0 1\n1 2\n2 3\n";   // 0 - 1 - 2 - 3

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

    // SOLVED: the island with the FEWEST ferry lines. On a tie, the LARGEST number.
    static int fewestNeighbors(List<List<Integer>> graph) {
        int bestVertex = 0;
        int bestCount = Integer.MAX_VALUE;
        for (int vertex = 0; vertex < graph.size(); vertex++) {
            int neighborCount = graph.get(vertex).size();
            if (neighborCount <= bestCount) {   // <= lets a later vertex win a tie
                bestCount = neighborCount;
                bestVertex = vertex;
            }
        }
        return bestVertex;
    }

    // EXERCISE 2: the island with the MOST ferry lines. On a tie, the SMALLEST number.
    static int mostNeighbors(List<List<Integer>> graph) {
        // TODO
        int bestVertex = 0;
        int bestCount = Integer.MIN_VALUE;
        for (int i = 0; i < graph.size(); i++) {
            int neighborCount = graph.get(i).size();
            if (neighborCount > bestCount) {
                bestCount = neighborCount;
                bestVertex = i;
            }
        }
        return bestVertex;
    }

    public static void main(String[] args) {
        List<List<Integer>> map = readGraph(new Scanner(MAP));
        List<List<Integer>> line = readGraph(new Scanner(LINE));

        System.out.println(fewestNeighbors(map));   // 7
        System.out.println(fewestNeighbors(line));  // 3   (0 and 3 tie)

        System.out.println(mostNeighbors(map));     // 3
        System.out.println(mostNeighbors(line));    // 1   (1 and 2 tie)
    }
}
