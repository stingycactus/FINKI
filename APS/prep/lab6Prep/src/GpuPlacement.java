import java.util.*;
import java.util.stream.Collectors;

public class GpuPlacement {

    // each test: { input, expected output }
    static final String[][] TESTS = {
            {"2\ncuda-0 8 8 8 8\ngpgpu-1 0 16 16 16\n4\nSTATUS cuda-0 12\nPLACE gpgpu-1 12\nSTATUS gpgpu-1 12\nPLACE cuda-0 8\n", "FRAGMENTED\n1\nINSUFFICIENT\n1"},
            {"1\nn1 10 4 4\n5\nPLACE n1 6\nPLACE n1 6\nPLACE n1 7\nSTATUS n1 7\nSTATUS n1 19\n", "2\n3\nWAIT\nFRAGMENTED\nINSUFFICIENT"},
            {"1\nx 16 0\n3\nPLACE x 16\nSTATUS x 1\nPLACE x 1\n", "2\nINSUFFICIENT\nWAIT"},
    };

    // Reading is done; fill in the TODOs. "in" works like System.in in the lab.
    static String solve(String input) {
        Scanner in = new Scanner(input);
        StringBuilder out = new StringBuilder();

        Map<String, List<Integer>> cluster = new HashMap<>();

        int clusterCount = Integer.parseInt(in.nextLine().trim());
        for (int clusterIndex = 0; clusterIndex < clusterCount; clusterIndex++) {
            String[] parts = in.nextLine().trim().split("\\s+");
            String clusterName = parts[0];
            for (int gpuIndex = 1; gpuIndex < parts.length; gpuIndex++) {
                int occupied = Integer.parseInt(parts[gpuIndex]);
                cluster.computeIfAbsent(clusterName, k -> new ArrayList<>()).add(occupied);
            }
        }

        int operationCount = Integer.parseInt(in.nextLine().trim());
        for (int operationIndex = 0; operationIndex < operationCount; operationIndex++) {
            String[] parts = in.nextLine().trim().split("\\s+");
            String operation = parts[0];       // "STATUS" or "PLACE"
            String clusterName = parts[1];
            int requiredMemory = Integer.parseInt(parts[2]);
            List<Integer> gpus = cluster.get(clusterName);

            if (operation.equals("STATUS")) {
                int maxFree = 0;
                int totalFree = 0;
                for (int occupied : gpus) {
                    int free = 16 - occupied;
                    maxFree = Math.max(maxFree, free);
                    totalFree += free;
                }
                String status;
                if (maxFree >= requiredMemory) {
                    status = "AVAILABLE";
                } else if (totalFree >= requiredMemory) {
                    status = "FRAGMENTED";
                } else {
                    status = "INSUFFICIENT";
                }
                out.append(status).append("\n");
            } else {
                int position = 0;
                for (int gpuIndex = 1; gpuIndex < gpus.size(); gpuIndex++) {
                    if (16 - gpus.get(gpuIndex) > 16 - gpus.get(position)) {   // strictly greater keeps the first on ties
                        position = gpuIndex;
                    }
                }
                int maxFreeVram = 16 - gpus.get(position);

                if (maxFreeVram >= requiredMemory) {
                    gpus.set(position, gpus.get(position) + requiredMemory);   // occupied goes up by X
                    out.append(position + 1).append("\n");                     // 1-based position
                } else {
                    out.append("WAIT\n");
                }
            }
        }

        return out.toString();
    }

    public static void main(String[] args) {
        int passed = 0;
        for (int testIndex = 0; testIndex < TESTS.length; testIndex++) {
            String actual = solve(TESTS[testIndex][0]).trim();
            String expected = TESTS[testIndex][1].trim();
            if (actual.equals(expected)) {
                passed++;
                System.out.println("Test " + (testIndex + 1) + ": PASS");
            } else {
                System.out.println("Test " + (testIndex + 1) + ": FAIL\n  expected:\n" + expected + "\n  got:\n" + actual);
            }
        }
        System.out.println(passed + "/" + TESTS.length + " passed");
    }
}