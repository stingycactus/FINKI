import java.util.*;

public class LoginAttempts {

    // each test: { input, expected output }
    static final String[][] TESTS = {
        {"6\nana FAIL\nbob OK\nana FAIL\nana OK\nana FAIL\nbob FAIL\n3\nana\nbob\nceca\n", "ana 3 LOCKED\nbob 1\nceca 0"},
        {"4\nmia FAIL\nmia FAIL\nmia OK\nmia OK\n2\nmia\nmia\n", "mia 2\nmia 2"},
        {"5\nleo FAIL\nleo FAIL\nleo FAIL\nleo FAIL\nzoe OK\n2\nzoe\nleo\n", "zoe 0\nleo 4 LOCKED"},
    };

    // Reading is done; fill in the TODOs. "in" works like System.in in the lab.
    static String solve(String input) {
        Scanner in = new Scanner(input);
        StringBuilder out = new StringBuilder();

        // TODO: declare your map here
        Map<String, Integer> failedCounts = new HashMap<>();

        int logCount = Integer.parseInt(in.nextLine().trim());
        for (int logIndex = 0; logIndex < logCount; logIndex++) {
            String[] parts = in.nextLine().trim().split("\\s+");
            String username = parts[0];
            String result = parts[1];          // "OK" or "FAIL"
            // TODO: store
            if (result.equals("FAIL")) {
                failedCounts.merge(username, 1, Integer::sum);
            }
        }

        int queryCount = Integer.parseInt(in.nextLine().trim());
        for (int queryIndex = 0; queryIndex < queryCount; queryIndex++) {
            String username = in.nextLine().trim();
            // TODO: out.append(...).append("\n");
            int failedCount = failedCounts.getOrDefault(username, 0);
            out.append(username).append(" ").append(failedCount);
            if (failedCount >= 3) {
                out.append(" LOCKED");
            }
            out.append("\n");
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