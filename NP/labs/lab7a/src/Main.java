import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.*;
import java.util.function.*;
import java.util.stream.*;

class Main {
    public static void main(String[] args) throws Exception {
        // пример податоци, менувајте ги за тестирање / sample data, change it while testing
        LabSystem system = new LabSystem();
        system.addSubmission("LAB117", new Submission("221001", "T1", 80));
        system.addSubmission("LAB117", new Submission("221001", "T1", 95));
        system.addSubmission("LAB117", new Submission("221002", "T1", 40));
        system.addSubmission("LAB117", new Submission("221002", "T2", 70));
        system.addSubmission("LAB138", new Submission("221003", "T1", 95));
        system.addSubmission("LAB138", new Submission("221003", "T2", 50));
        system.addSubmission("LAB138", new Submission("221001", "T2", 60));
        system.addSubmission("LAB200", new Submission("221004", "T1", 30));

        System.out.println(system.passedSubmissions("T1"));
        System.out.println(system.totalPointsByStudent());
        System.out.println(system.countPassedConcurrently());
        System.out.println(system.bestPointsConcurrently("T1"));
        System.out.println(system.countSubmissionsByTask(3));
        system.averagePointsByRoom().forEach(
                (room, avg) -> System.out.printf(Locale.US, "%s: %.2f%n", room, avg));
        System.out.println(system.countPassedWithSharedCounter());
    }
}

class Submission {
    private final String studentId;
    private final String task;
    private final int points;

    public Submission(String studentId, String task, int points) {
        this.studentId = studentId;
        this.task = task;
        this.points = points;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getTask() {
        return task;
    }

    public int getPoints() {
        return points;
    }

    @Override
    public String toString() {
        return "(" + studentId + ", " + points + ")";
    }
}

class LabSystem {
    private static final int PASS = 50;
    private final Map<String, List<Submission>> rooms = new TreeMap<>();

    public void addSubmission(String room, Submission s) {
        rooms.computeIfAbsent(room, r -> new ArrayList<>()).add(s);
    }

    private Stream<Submission> all() {
        return rooms.values().stream().flatMap(List::stream);
    }

    // 1
    public List<Submission> passedSubmissions(String task) {
        // вашиот код тука / your code here
        return rooms.values().stream().flatMap(list -> list.stream())
                .filter(s -> s.getTask().equals(task) && s.getPoints() >= 50)
                .sorted(Comparator.comparing(Submission::getPoints, Comparator.reverseOrder())
                        .thenComparing(Submission::getStudentId))
                .collect(Collectors.toList());
    }

    // 2
    public Map<String, Integer> totalPointsByStudent() {
        // вашиот код тука / your code here
        Map<String, Map<String, Integer>> bestPerTask = rooms.values().stream()
                .flatMap(list -> list.stream())
                .collect(Collectors.groupingBy(
                        Submission::getStudentId,
                        TreeMap::new,
                        Collectors.toMap(
                                Submission::getTask,
                                Submission::getPoints,
                                Math::max)
                ));

        return bestPerTask.entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getKey,
                e -> e.getValue().values().stream().mapToInt(Integer::intValue).sum(),
                (a, b) -> a,
                TreeMap::new));
    }

    // 3
    public int countPassedConcurrently() throws InterruptedException {
        // вашиот код тука / your code here
        List<RoomCounter> threads = new ArrayList<>();

        for (List<Submission> roomList : rooms.values()) {
            RoomCounter t = new RoomCounter(roomList);
            threads.add(t);
            t.start();
        }

        int total = 0;
        for (RoomCounter thread : threads) {
            thread.join();
            total += thread.getPassed();
        }
        return total;
    }

    // 4
    public Map<String, Integer> bestPointsConcurrently(String task) throws InterruptedException {
        // вашиот код тука / your code here
        Map<String, Integer> bestPointsConcurrent = new ConcurrentHashMap<>();
        List<Thread> threads = new ArrayList<>();

        for (List<Submission> roomList : rooms.values()) {
            Thread t = new Thread(() -> {
                for (Submission submission : roomList) {
                    if (submission.getTask().equals(task)) bestPointsConcurrent.merge(submission.getStudentId(), submission.getPoints(), Math::max);
                }
            });
            threads.add(t);
            t.start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        return new TreeMap<>(bestPointsConcurrent);
    }

    // 5
    public Map<String, Integer> countSubmissionsByTask(int numThreads) throws InterruptedException {
        // вашиот код тука / your code here
        List<Submission> allSubmissions = rooms.values().stream().flatMap(list -> list.stream()).collect(Collectors.toList());

        int n = allSubmissions.size();
        int chunk = n / numThreads;

        Map<String, Integer> counts = new ConcurrentHashMap<>();
        List<Thread> threads = new ArrayList<>();

        for (int i = 0; i < numThreads; i++) {
            int start = i * chunk;
            int end = (i == numThreads - 1) ? n : start + chunk;
            List<Submission> part = allSubmissions.subList(start, end);

            Thread t = new Thread(() -> {
                for (Submission submission : part) {
                    counts.merge(submission.getTask(), 1, Integer::sum);
                }
            });
            threads.add(t);
            t.start();
        }

        for (Thread thread : threads) {
            thread.join();
        }
        return new TreeMap<>(counts);
    }

    // 6
    public Map<String, Double> averagePointsByRoom() throws InterruptedException, ExecutionException {
        // вашиот код тука / your code here
        int n = rooms.size();
        ExecutorService executor = Executors.newFixedThreadPool(n);
        Map<String, Future<Double>> futures = new HashMap<>();
        for (Map.Entry<String, List<Submission>> entry : rooms.entrySet()) {
            List<Submission> submissions = entry.getValue();
            Future<Double> f = executor.submit(() ->
                    submissions.stream().mapToInt(Submission::getPoints).average().orElse(0)
            );
            futures.put(entry.getKey(), f);
        }
        Map<String, Double> averages = new TreeMap<>();
        for (Map.Entry<String, Future<Double>> entry : futures.entrySet()) {
            averages.put(entry.getKey(), entry.getValue().get());
        }
        executor.shutdown();
        return averages;
    }

    // 7
    public int countPassedWithSharedCounter() throws InterruptedException {
        // вашиот код тука / your code here
        SharedCounter counter = new SharedCounter();
        List<Thread> threads = new ArrayList<>();

        for (Map.Entry<String, List<Submission>> entry : rooms.entrySet()) {
            List<Submission> submissions = entry.getValue();
            Thread t = new Thread(() -> {
                for (Submission submission : submissions) {
                    if (submission.getPoints() >= 50) counter.increment();
                }
            });
            threads.add(t);
            t.start();
        }
        for (Thread t : threads) {
            t.join();
        }
        return counter.get();
    }
}

class RoomCounter extends Thread {
    private final List<Submission> submissions;
    private int passed = 0;

    public RoomCounter(List<Submission> submissions) {
        this.submissions = submissions;
    }

    @Override
    public void run() {
        // вашиот код тука / your code here
        for (Submission submission : submissions) {
            if (submission.getPoints() >= 50) passed++;
        }
    }

    public int getPassed() {
        return passed;
    }
}

class SharedCounter {
    private int count = 0;

    public synchronized void increment() {
        count++;
    }

    public synchronized int get() {
        return count;
    }
}
