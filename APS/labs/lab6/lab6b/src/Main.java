import java.util.*;

public class Main {
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        int n = Integer.parseInt(in.nextLine());
        Map<String, String> statuses = new HashMap<>();
        for (int i = 0; i < n; i++) {
            String line = in.nextLine();
            int X = Integer.parseInt(in.nextLine());
            String[] parts = line.trim().split("\\s+");
            String clusterName = parts[0];
            List<Integer> freeVram = new ArrayList<>();
            for (int j = 1; j < parts.length; j++) {
                freeVram.add(16 - Integer.parseInt(parts[j]));
            }
            String status = null;
            int totalFreeVram = 0;
            for (Integer gpuVram : freeVram) {
                if (gpuVram >= X) {
                    status = "AVAILABLE";
                    break;
                }
                totalFreeVram += gpuVram;
            }
            if (status == null && totalFreeVram >= X) {
                status = "FRAGMENTED";
            } else if (status == null) {
                status = "INSUFFICIENT";
            }
            statuses.put(clusterName, status);
        }
        int m = Integer.parseInt(in.nextLine());
        for (int i = 0; i < m; i++) {
            String key = in.nextLine();
            System.out.printf("%s%n", statuses.get(key));
        }
    }
}
