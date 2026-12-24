import java.util.*;

public class Main {
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        Map<Character, Set<Character>> graph = new HashMap<>();
        int n = Integer.parseInt(in.nextLine());
        for (int i = 0; i < n; i++) {
            String line = in.nextLine();
            String[] parts = line.trim().split("\\s+");
            Character first = parts[0].charAt(0);
            Character second = parts[1].charAt(0);
            graph.computeIfAbsent(first, k -> new HashSet<>()).add(second);
            graph.computeIfAbsent(second, k -> new HashSet<>()).add(first);
        }
        String word = in.nextLine();
        boolean flag = true;
        for (int i = 0; i < word.length() - 1; i++) {
            char current = word.charAt(i);
            char next = word.charAt(i + 1);
            if (graph.get(current) == null) {
                flag = false;
                break;
            }
            if (!graph.get(current).contains(next)) {
                flag = false;
                break;
            }
        }
        System.out.println(flag);
    }
}
