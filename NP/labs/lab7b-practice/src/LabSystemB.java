import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.concurrent.locks.*;
import java.util.function.*;
import java.util.stream.*;

public class LabSystemB {
    public static void main(String[] args) throws Exception {
        LabSystem system = new LabSystem();
        system.addSubmission("LAB117", new Submission("221001", "T1", 80));
        system.addSubmission("LAB117", new Submission("221001", "T1", 95));
        system.addSubmission("LAB117", new Submission("221002", "T1", 40));
        system.addSubmission("LAB117", new Submission("221002", "T2", 70));
        system.addSubmission("LAB138", new Submission("221003", "T1", 95));
        system.addSubmission("LAB138", new Submission("221003", "T2", 50));
        system.addSubmission("LAB138", new Submission("221001", "T2", 60));
        system.addSubmission("LAB200", new Submission("221004", "T1", 30));

        System.out.printf("== Part A ==%n");
        System.out.printf("%s%n", system.passedSubmissions("T1"));
        System.out.printf("%s%n", system.totalPointsByStudent());
        System.out.printf("%d%n", system.countPassedConcurrently());
        System.out.printf("%s%n", system.bestPointsConcurrently("T1"));
        System.out.printf("%s%n", system.countSubmissionsByTask(3));
        system.averagePointsByRoom().forEach((room, avg) -> System.out.printf("%s: %.2f%n", room, avg));
        System.out.printf("%d%n", system.countPassedWithSharedCounter());

        System.out.printf("== B1 ==%n");
        LabSystem big = new LabSystem();
        List<Thread> adders = new ArrayList<>();
        for (int t = 0; t < 4; t++) {
            String room = "R" + (t % 2);
            Thread adder = new Thread(() -> {
                for (int i = 0; i < 1000; i++) {
                    big.addSubmission(room, new Submission("S" + i, "T1", i % 100));
                }
            });
            adders.add(adder);
            adder.start();
        }
        for (Thread adder : adders) {
            adder.join();
        }
        System.out.printf("total=%d rooms=%d%n", big.totalSubmissions(), big.roomCount());
        System.out.printf("total=%d rooms=%d%n", system.totalSubmissions(), system.roomCount());

        System.out.printf("== B2 ==%n");
        System.out.printf("%d%n", system.countPassedAtomic());
        System.out.printf("%d%n", big.countPassedAtomic());

        System.out.printf("== B3 ==%n");
        List<Integer> numbers = List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
        System.out.printf("%d%n", ParallelUtils.countIf(numbers, x -> x % 2 == 0, 3));
        System.out.printf("%d%n", ParallelUtils.countIf(numbers, x -> x > 7, 20));
        List<String> words = List.of("apple", "avocado", "banana", "blueberry", "cherry", "apricot");
        System.out.printf("%s%n", ParallelUtils.countBy(words, w -> w.charAt(0), 4));
        System.out.printf("%s%n", ParallelUtils.countBy(words, String::length, 2));
        System.out.printf("%s%n", system.passedByStudent());
        try {
            ParallelUtils.countIf(numbers, null, 2);
        } catch (IllegalArgumentException e) {
            System.out.printf("IAE: %s%n", e.getMessage());
        }
        try {
            ParallelUtils.countIf(numbers, x -> true, 0);
        } catch (IllegalArgumentException e) {
            System.out.printf("IAE: %s%n", e.getMessage());
        }

        System.out.printf("== B4 ==%n");
        System.out.printf("%s%n", system.topPerTask());

        System.out.printf("== B5 ==%n");
        System.out.printf("%s%n", system.gradeWithQueue(3));
        System.out.printf("%s%n", system.gradeWithQueue(1));

        System.out.printf("== B6 ==%n");
        system.averagePointsInvokeAll().forEach((room, avg) -> System.out.printf("%s: %.2f%n", room, avg));

        System.out.printf("== B7 ==%n");
        system.topStudents(3).forEach(line -> System.out.printf("%s%n", line));
        System.out.printf("%s%n", system.partitionByPassed());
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
    // TODO B1: add a ReadWriteLock field here
    private final ReadWriteLock lock = new ReentrantReadWriteLock();

    public void addSubmission(String room, Submission s) {
        // TODO B1: do this only while holding the WRITE lock (lock / try / finally unlock)
        lock.writeLock().lock();
        try {
            rooms.computeIfAbsent(room, r -> new ArrayList<>()).add(s);
        } finally {
            lock.writeLock().unlock();
        }
    }

    // TODO B1: number of submissions in all labs, under the READ lock
    public int totalSubmissions() {
        lock.readLock().lock();
        try {
            int submissionCount = 0;
            for (List<Submission> submissions : rooms.values()) {
                submissionCount += submissions.size();
            }
            return submissionCount;
        } finally {
            lock.readLock().unlock();
        }
    }

    // TODO B1: number of labs, under the READ lock
    public int roomCount() {
        lock.readLock().lock();
        try {
            return rooms.size();
        } finally {
            lock.readLock().unlock();
        }
    }

    private Stream<Submission> all() {
        return rooms.values().stream().flatMap(List::stream);
    }

    // 1
    public List<Submission> passedSubmissions(String task) {
        return rooms.values().stream().flatMap(list -> list.stream())
                .filter(s -> s.getTask().equals(task) && s.getPoints() >= 50)
                .sorted(Comparator.comparing(Submission::getPoints, Comparator.reverseOrder())
                        .thenComparing(Submission::getStudentId))
                .collect(Collectors.toList());
    }

    // 2
    public Map<String, Integer> totalPointsByStudent() {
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
        Map<String, Integer> bestPointsConcurrent = new ConcurrentHashMap<>();
        List<Thread> threads = new ArrayList<>();

        for (List<Submission> roomList : rooms.values()) {
            Thread t = new Thread(() -> {
                for (Submission submission : roomList) {
                    if (submission.getTask().equals(task))
                        bestPointsConcurrent.merge(submission.getStudentId(), submission.getPoints(), Math::max);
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
    // ===================== PART B =====================

    // TODO B2: one lambda thread per lab, all incrementAndGet() on ONE shared AtomicInteger
    public int countPassedAtomic() throws InterruptedException {
        AtomicInteger counter = new AtomicInteger();
        List<Thread> threads = new ArrayList<>();

        for (List<Submission> roomList : rooms.values()) {
            Thread t = new Thread(() -> {
                for (Submission submission : roomList) {
                    if (submission.getPoints() >= 50) counter.getAndIncrement();
                }
            });
            t.start();
            threads.add(t);
        }

        for (Thread thread : threads) {
            thread.join();
        }
        return counter.get();
    }

    // TODO B3: filter passed submissions with a stream, then ParallelUtils.countBy(..., Submission::getStudentId, 2)
    public Map<String, Integer> passedByStudent() throws InterruptedException {
        List<Submission> passedSubmissions = rooms
                .values()
                .stream().flatMap(list -> list.stream())
                .filter(s -> s.getPoints() >= 50)
                .collect(Collectors.toList());
        return ParallelUtils.countBy(passedSubmissions, Submission::getStudentId, 2);
    }

    // TODO B4: per task the submission with the highest points (tie -> smaller index);
    //          one thread per lab, all calling compute(...) on ONE ConcurrentHashMap; return a TreeMap copy
    public Map<String, Submission> topPerTask() throws InterruptedException {
        Map<String, Submission> taskPointsMap = new ConcurrentHashMap<>();
        List<Thread> threads = new ArrayList<>();
        for (List<Submission> roomList : rooms.values()) {
            Thread t = new Thread(() -> {
                for (Submission submission : roomList) {
                    taskPointsMap.compute(submission.getTask(), (k, old) -> {
                        if (old == null) return submission;
                        if (submission.getPoints() > old.getPoints()) return submission;
                        if (submission.getPoints() == old.getPoints()
                                && submission.getStudentId().compareTo(old.getStudentId()) < 0) return submission;
                        return old;
                    });
                }
            });
            t.start();
            threads.add(t);
        }
        for (Thread thread : threads) {
            thread.join();
        }
        return new TreeMap<>(taskPointsMap);
    }

    // TODO B5: 1 producer thread puts all submissions into a LinkedBlockingQueue;
    //          `graders` threads poll(200, MILLISECONDS) until null, and merge +1 per passed submission per student
    public Map<String, Integer> gradeWithQueue(int graders) throws InterruptedException {
        LinkedBlockingQueue<Submission> queue = new LinkedBlockingQueue<>();
        Thread producer = new Thread(() -> {
            for (List<Submission> roomList : rooms.values()) {
                for (Submission submission : roomList) {
                    queue.add(submission);
                }
            }
        });
        producer.start();

        Map<String, Integer> passedCount = new ConcurrentHashMap<>();
        List<Thread> graderThreads = new ArrayList<>();
        for (int i = 0; i < graders; i++) {
            Thread grader = new Thread(() -> {
                try {
                    while (true) {
                        Submission s = queue.poll(200, TimeUnit.MILLISECONDS);
                        if (s == null) break;
                        if (s.getPoints() >= PASS) {
                            passedCount.merge(s.getStudentId(), 1, Integer::sum);
                        }
                    }
                } catch (InterruptedException ignored) {
                }
            });
            grader.start();
            graderThreads.add(grader);
        }
        producer.join();
        for (Thread grader : graderThreads) {
            grader.join();
        }
        return new TreeMap<>(passedCount);
    }

    // TODO B6: same as method 6, but a List<Callable<Double>> + executor.invokeAll(list)
    public Map<String, Double> averagePointsInvokeAll() throws InterruptedException, ExecutionException {
        List<String> names = new ArrayList<>();
        List<Callable<Double>> tasks = new ArrayList<>();
        for (Map.Entry<String, List<Submission>> entry : rooms.entrySet()) {
            names.add(entry.getKey());
            tasks.add(() ->
                    entry.getValue().stream().mapToInt(Submission::getPoints).average().orElse(0)
            );
        }
        ExecutorService executor = Executors.newFixedThreadPool(2);
        List<Future<Double>> futures = executor.invokeAll(tasks);
        Map<String, Double> averageMap = new TreeMap<>();
        for (int i = 0; i < names.size(); i++) {
            averageMap.put(names.get(i), futures.get(i).get());
        }
        executor.shutdown();
        return averageMap;
    }

    // TODO B7: top n by totalPointsByStudent(): points desc, index asc; format "<rank>. <index> <points>"
    public List<String> topStudents(int n) {
        List<Map.Entry<String, Integer>> top = totalPointsByStudent().entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(n)
                .collect(Collectors.toList());

        List<String> result = new ArrayList<>();
        for (int i = 0; i < top.size(); i++) {
            Map.Entry<String, Integer> e = top.get(i);
            result.add(String.format("%d. %s %d", i + 1, e.getKey(), e.getValue()));
        }
        return result;
    }

    // TODO B7: partitioningBy(passed, counting())
    public Map<Boolean, Long> partitionByPassed() {
        return rooms.values().stream()
                .flatMap(list -> list.stream())
                .collect(Collectors.partitioningBy(s -> s.getPoints() >= PASS, Collectors.counting()));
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

// TODO B3: generic utility class. Split the list the aud way (chunk = n / numThreads, last thread takes the rest),
//          one Thread per part. null list/function or numThreads < 1 -> IllegalArgumentException("bad arguments")
class ParallelUtils {

    // TODO B3: count elements that satisfy condition, using a shared AtomicInteger
    public static <T> int countIf(List<T> list, Predicate<? super T> condition, int numThreads)
            throws InterruptedException {
        if (list == null || condition == null || numThreads < 1) {
            throw new IllegalArgumentException("bad arguments");
        }
        int length = list.size();
        int chunk = length / numThreads;

        AtomicInteger total = new AtomicInteger();
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < numThreads; i++) {
            int start = i * chunk;
            int end = (i == numThreads - 1) ? length : start + chunk;
            List<T> part = list.subList(start, end);
            Thread t = new Thread(() -> {
                for (T element : part) {
                    if (condition.test(element)) total.getAndIncrement();
                }
            });
            t.start();
            threads.add(t);
        }
        for (Thread thread : threads) {
            thread.join();
        }
        return total.get();
    }

    // TODO B3: key -> how many elements produce it, shared ConcurrentHashMap + merge, return a TreeMap
    public static <T, K extends Comparable<? super K>> Map<K, Integer> countBy(
            List<T> list, Function<? super T, ? extends K> key, int numThreads) throws InterruptedException {
        if (list == null || key == null || numThreads < 1) {
            throw new IllegalArgumentException("bad arguments");
        }
        Map<K, Integer> counts = new ConcurrentHashMap<>();
        int length = list.size();
        int chunk = length / numThreads;
        List<Thread> threads = new ArrayList<>();

        for (int i = 0; i < numThreads; i++) {
            int start = i * chunk;
            int end = (i == numThreads - 1) ? length : start + chunk;
            List<T> part = list.subList(start, end);

            Thread t = new Thread(() -> {
                for (T element : part) {
                    counts.merge(key.apply(element), 1, Integer::sum);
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
}
