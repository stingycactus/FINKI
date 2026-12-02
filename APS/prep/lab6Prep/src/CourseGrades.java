import java.util.*;

public class CourseGrades {

    // each test: { input, expected output }
    static final String[][] TESTS = {
            {"5\naps ana 7\naps bob 9\naps ana 9\nnp ana 6\nnp ana 10\n3\naps\naps ana\nnp ana\n", "aps 2 9.00\naps ana 9\nnp ana 10"},
            {"4\nsp marko 10\nsp marko 6\nsp jana 7\nsp ivan 6\n2\nsp\nsp marko\n", "sp 3 7.67\nsp marko 10"},
            {"2\noop a 7\noop b 8\n1\noop\n", "oop 2 7.50"},
    };

    static String solve(String input) {
        Scanner in = new Scanner(input);
        StringBuilder out = new StringBuilder();

        Map<String, Map<String, Integer>> courseStudents = new HashMap<>();

        int resultCount = Integer.parseInt(in.nextLine().trim());
        for (int resultIndex = 0; resultIndex < resultCount; resultIndex++) {
            String[] parts = in.nextLine().trim().split("\\s+");
            String course = parts[0];
            String student = parts[1];
            int grade = Integer.parseInt(parts[2]);
            courseStudents.computeIfAbsent(course, k -> new HashMap<>())
                    .merge(student, grade, Integer::max);       // keep the best grade
        }

        int queryCount = Integer.parseInt(in.nextLine().trim());
        for (int queryIndex = 0; queryIndex < queryCount; queryIndex++) {
            String[] parts = in.nextLine().trim().split("\\s+");
            String course = parts[0];
            Map<String, Integer> students = courseStudents.get(course);
            if (parts.length == 1) {
                int studentCount = students.size();             // different students, not log lines
                double average = students.values().stream()
                        .mapToInt(Integer::intValue)
                        .average()
                        .orElse(0);
                out.append(String.format("%s %d %.2f\n", course, studentCount, average));
            } else {
                String student = parts[1];
                int bestGrade = students.get(student);
                out.append(String.format("%s %s %d\n", course, student, bestGrade));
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