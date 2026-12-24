import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Step1ReadGraph {

    static final String MAP = "8\n6\n0 1\n0 2\n1 3\n2 3\n3 4\n5 6\n";

    // SOLVED: one-way lines. "0 1" means you can go from 0 to 1, but not back.
    static List<List<Integer>> readOneWay(Scanner scanner) {
        int vertexCount = scanner.nextInt();
        int edgeCount = scanner.nextInt();

        List<List<Integer>> graph = new ArrayList<>();
        for (int vertex = 0; vertex < vertexCount; vertex++) {
            graph.add(new ArrayList<>());
        }

        for (int edge = 0; edge < edgeCount; edge++) {
            int from = scanner.nextInt();
            int to = scanner.nextInt();
            graph.get(from).add(to);
        }
        return graph;
    }

    // EXERCISE 1: two-way lines. "0 1" means 0 to 1 and also 1 to 0.
    static List<List<Integer>> readGraph(Scanner scanner) {
        // TODO
        int vertexCount = scanner.nextInt();
        int edgeCount = scanner.nextInt();

        List<List<Integer>> graph = new ArrayList<>();
        for (int vertex = 0; vertex < vertexCount; vertex++) {
            graph.add(new ArrayList<>());
        }

        for (int edge = 0; edge < edgeCount; edge++) {
            int first = scanner.nextInt();
            int second = scanner.nextInt();
            graph.get(first).add(second);    // 0 to 1
            graph.get(second).add(first);    // and 1 to 0
        }
        return graph;
    }

    public static void main(String[] args) {
        System.out.println(readOneWay(new Scanner(MAP)));
        // [[1, 2], [3], [3], [4], [], [6], [], []]

        System.out.println(readGraph(new Scanner(MAP)));
        // [[1, 2], [0, 3], [0, 3], [1, 2, 4], [3], [6], [5], []]
    }
}
