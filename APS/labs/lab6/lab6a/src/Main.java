import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.TreeMap;

class Gpu {
    int occupied;
    int capacity;
    int free;
}

public class Main {
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        int n = Integer.parseInt(in.nextLine());
        Map<String, Map<String, Gpu>> clusters = new TreeMap<>();
        for (int i = 0; i < n; i++) {
            String line = in.nextLine();
            String[] parts = line.trim().split("\\s+");
            String cluster = parts[0];
            String gpu = parts[1];
            int occupiedVram = Integer.parseInt(parts[2]);
            Gpu gpuObject = clusters.computeIfAbsent(cluster, k -> new TreeMap<>())
                    .computeIfAbsent(gpu, k -> new Gpu());
            gpuObject.occupied = occupiedVram;
        }
        int k = Integer.parseInt(in.nextLine());
        for (int i = 0; i < k; i++) {
            String line = in.nextLine();
            String[] parts = line.trim().split("\\s+");
            String cluster = parts[0];
            String gpu = parts[1];
            int capacity = Integer.parseInt(parts[2]);
            Gpu gpuObject = clusters.computeIfAbsent(cluster, key -> new TreeMap<>())
                    .computeIfAbsent(gpu, key -> new Gpu());
            gpuObject.capacity = capacity;
            gpuObject.free = gpuObject.capacity - gpuObject.occupied;
        }
        int m = Integer.parseInt(in.nextLine());
        for (int i = 0; i < m; i++) {
            String line = in.nextLine();
            String[] parts = line.trim().split("\\s+");
            String cluster = parts[0];
            if (parts.length == 2) {
                String gpu = parts[1];
                Gpu gpuObject = clusters.get(cluster).get(gpu);
                System.out.printf("%s %s %s%n", cluster, gpu, gpuObject.free);
            } else {
                int totalFree = 0;
                for (Gpu gpuObject: clusters.get(cluster).values()) {
                    totalFree+=gpuObject.free;
                }
                System.out.printf("%s %s%n", cluster, totalFree);
            }
        }
    }
}
