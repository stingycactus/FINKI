import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.concurrent.locks.*;
import java.util.function.*;
import java.util.stream.*;

// GIVEN. The tests for the whole lab. You don't need to change anything here.
public class AutoGraderTest {
    public static void main(String[] args) throws Exception {
        Map<String, List<Submission>> rooms = new TreeMap<>();
        rooms.put("LAB117", List.of(
                new Submission("221001", "T1", 80),
                new Submission("221001", "T1", 95),
                new Submission("221002", "T1", 40),
                new Submission("221002", "T2", 70)));
        rooms.put("LAB138", List.of(
                new Submission("221003", "T1", 95),
                new Submission("221003", "T2", 50),
                new Submission("221001", "T2", 60)));
        rooms.put("LAB200", List.of(
                new Submission("221004", "T1", 30)));

        List<Submission> all = new ArrayList<>();
        rooms.values().forEach(all::addAll);

        // Comment out the lines you don't want to run.
        System.out.printf("===== PART A =====%n");
        LabTest.run("1. Reports", () -> testReports(rooms, all));
        LabTest.run("2. GradeBook", () -> testGradeBook(rooms));
        LabTest.run("3. GradingStats", () -> testGradingStats(all));
        LabTest.run("4. LimitedRunner", () -> testLimitedRunner(all));
        LabTest.run("5. Judge", () -> testJudge(all));

        System.out.printf("===== PART B =====%n");
        LabTest.run("6. ResultCache", () -> testResultCache());
        LabTest.run("7. GradingServer", () -> testGradingServer(rooms));
        LabTest.run("8. Dispatcher", () -> testDispatcher());
    }

    static void testReports(Map<String, List<Submission>> rooms, List<Submission> all) throws Exception {
        System.out.printf("%s%n", Reports.passedByStudent(all, 3));
        System.out.printf("%s%n", Reports.passedByStudent(all, 20));
        System.out.printf("%s%n", Reports.studentsWithPassByRoom(rooms));
    }

    static void testGradeBook(Map<String, List<Submission>> rooms) throws Exception {
        GradeBook book = new GradeBook();
        book.recordConcurrently(rooms);
        System.out.printf("%s%n", book.totalByStudent());

        GradeBook big = new GradeBook();
        List<Thread> threads = new ArrayList<>();
        for (int t = 0; t < 4; t++) {
            int thread = t;
            Thread writer = new Thread(() -> {
                for (int i = 0; i < 1000; i++) {
                    big.record(new Submission("S" + thread + "-" + i, "T1", 60));
                }
            });
            threads.add(writer);
            writer.start();
        }
        for (Thread writer : threads) {
            writer.join();
        }
        System.out.printf("students=%d%n", big.studentCount());
    }

    static void testGradingStats(List<Submission> all) throws Exception {
        GradingStats stats = new GradingStats();
        List<Thread> threads = new ArrayList<>();
        for (int t = 0; t < 4; t++) {
            Thread worker = new Thread(() -> {
                for (int i = 0; i < 1000; i++) {
                    all.forEach(stats::record);
                }
            });
            threads.add(worker);
            worker.start();
        }
        for (Thread worker : threads) {
            worker.join();
        }
        System.out.printf("graded=%d passed=%d points=%d%n",
                stats.getGraded(), stats.getPassed(), stats.getPoints());
        System.out.printf("%s%n", stats.topPerTask());
    }

    static void testJudge(List<Submission> all) throws Exception {
        Judge judge = new Judge(new TestRunner("main", 200));
        long start = System.currentTimeMillis();
        System.out.printf("gradeAll: %s%n", judge.gradeAll(all, 4));
        System.out.printf("gradeAll took %d ms%n", System.currentTimeMillis() - start);
        System.out.printf("timeout 1000 ms: %d%n", judge.gradeWithTimeout(all.get(1), 1000));
        System.out.printf("timeout 20 ms: %d%n", judge.gradeWithTimeout(all.get(1), 20));
        List<TestRunner> servers = List.of(
                new TestRunner("skopje", 600),
                new TestRunner("bitola", 100),
                new TestRunner("ohrid", 400));
        System.out.printf("fastest: %s%n", Judge.gradeFastest(servers, all.get(1)));
    }

    static void testLimitedRunner(List<Submission> all) throws Exception {
        LimitedRunner limited = new LimitedRunner("main", 200, 2);
        ExecutorService pool = Executors.newFixedThreadPool(6);
        long start = System.currentTimeMillis();
        List<Future<Integer>> futures = new ArrayList<>();
        for (Submission s : all.subList(0, 6)) {
            futures.add(pool.submit(() -> limited.run(s)));
        }
        pool.shutdown();
        for (Future<Integer> f : futures) {
            f.get();
        }
        System.out.printf("max inside=%d%n", limited.getMaxInside());
        System.out.printf("6 runs took %d ms%n", System.currentTimeMillis() - start);

        LimitedRunner single = new LimitedRunner("main", 300, 1);
        Thread holder = new Thread(() -> single.run(all.get(0)));
        holder.start();
        Thread.sleep(100);
        System.out.printf("tryRun while busy: %d%n", single.tryRun(all.get(1), 50));
        holder.join();
        System.out.printf("tryRun when free: %d%n", single.tryRun(all.get(1), 50));
    }

    static void testResultCache() throws Exception {
        Submission first = new Submission("221001", "T1", 95);
        Submission second = new Submission("221002", "T2", 70);

        // 4 threads ask for the same result at once, then for another one
        ResultCache cache = new ResultCache(new TestRunner("main", 200), 600);
        ExecutorService pool = Executors.newFixedThreadPool(4);
        List<Future<Integer>> futures = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            futures.add(pool.submit(() -> cache.get(first)));
        }
        pool.shutdown();
        for (Future<Integer> f : futures) {
            f.get();
        }
        System.out.printf("same key 4 times: runs=%d%n", cache.getRuns());
        int points = cache.get(second);
        System.out.printf("second key: points=%d runs=%d size=%d%n", points, cache.getRuns(), cache.size());

        // no cleaner yet, so the expired entry is still in the map, but must not be used
        Thread.sleep(800);
        System.out.printf("expired, no cleaner: size=%d%n", cache.size());
        points = cache.get(first);
        System.out.printf("asked again: points=%d runs=%d%n", points, cache.getRuns());

        // the cleaner removes expired entries by itself
        cache.startCleaner(100);
        Thread.sleep(1000);
        System.out.printf("with cleaner: size=%d%n", cache.size());
        cache.stopCleaner();
    }

    static void testGradingServer(Map<String, List<Submission>> rooms) throws Exception {
        // Same submissions as before, but 221004 sends the same solution two more times
        Map<String, List<Submission>> exam = new TreeMap<>(rooms);
        Submission repeated = rooms.get("LAB200").get(0);
        exam.put("LAB200", List.of(repeated, repeated, repeated));

        LimitedRunner runner = new LimitedRunner("main", 100, 2);
        ResultCache cache = new ResultCache(runner, 60_000);
        GradeBook book = new GradeBook();
        GradingStats stats = new GradingStats();
        GradingServer server = new GradingServer(cache, book, stats);

        int processed = server.process(exam, 3);
        System.out.printf("processed=%d stopped=%b%n", processed, server.isStopped());
        System.out.printf("tests really run=%d max at once=%d%n", cache.getRuns(), runner.getMaxInside());
        System.out.printf("%s%n", book.totalByStudent());
        System.out.printf("graded=%d passed=%d points=%d%n",
                stats.getGraded(), stats.getPassed(), stats.getPoints());
        System.out.printf("%s%n", stats.topPerTask());
    }

    static void testDispatcher() throws Exception {
        // 5 requests, 3 computers, 1 dispatcher: the last 2 find nothing free
        Dispatcher one = new Dispatcher(20, 1000);
        one.addComputer(new Computer("PC1", 1));
        one.addComputer(new Computer("PC5", 5));
        one.addComputer(new Computer("PC9", 9));
        int[] seats = {4, 6, 2, 8, 5};
        for (int i = 0; i < seats.length; i++) {
            one.addRequest(new Request("22100" + (i + 1), seats[i]));
        }
        one.start(1);
        boolean stopped = one.finish();
        System.out.printf("matched=%d rejected=%d average=%.2f stopped=%b%n",
                one.getMatched(), one.getRejected(), one.getAverageDistance(), stopped);

        // enough computers, but one search holds the lock for 400 ms and the others wait only 100 ms
        Dispatcher busy = new Dispatcher(400, 100);
        for (int i = 1; i <= 5; i++) {
            busy.addComputer(new Computer("PC" + i, i));
        }
        for (int i = 1; i <= 3; i++) {
            busy.addRequest(new Request("22200" + i, i));
        }
        busy.start(3);
        stopped = busy.finish();
        System.out.printf("matched=%d rejected=%d stopped=%b%n",
                busy.getMatched(), busy.getRejected(), stopped);
    }
}

// ==================== GIVEN CLASSES ====================

// GIVEN. One solution that a student sent for grading.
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

    // Two submissions with the same key are the same solution, sent again.
    public String getKey() {
        return studentId + "/" + task + "/" + points;
    }

    public boolean isPassed() {
        return points >= 50;
    }

    @Override
    public String toString() {
        return studentId + ":" + points;
    }
}

// GIVEN. A slow test server. It "runs the tests" (sleeps) and returns the points of the submission.
class TestRunner {
    private final String name;
    private final long delayMs;

    public TestRunner(String name, long delayMs) {
        this.name = name;
        this.delayMs = delayMs;
    }

    public String getName() {
        return name;
    }

    // Returns -1 if the thread was interrupted while waiting.
    public int run(Submission s) {
        try {
            Thread.sleep(delayMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return -1;
        }
        return s.getPoints();
    }
}

// #################### PART A ####################

// ==================== 1. Reports ====================

class Reports {

    public static Map<String, Integer> passedByStudent(List<Submission> all, int numThreads)
            throws InterruptedException {
        // TODO: split `all` into numThreads chunks (last one takes the rest), one Thread per chunk.
        // Every thread does merge(studentId, 1, Integer::sum) on ONE ConcurrentHashMap for passed submissions.
        // Join all, return the result sorted by student (TreeMap).
        Map<String, Integer> passedMap = new ConcurrentHashMap<>();
        List<Thread> threads = new ArrayList<>();
        int chunk = all.size() / numThreads;
        for (int i = 0; i < numThreads; i++) {
            int start = i * chunk;
            int end = (i == numThreads - 1) ? all.size() : start + chunk;
            List<Submission> part = all.subList(start, end);
            Thread t = new Thread(() -> {
                for (Submission submission : part) {
                    if (submission.isPassed()) {
                        passedMap.merge(submission.getStudentId(), 1, Integer::sum);
                    }
                }
            });
            t.start();
            threads.add(t);
        }
        for (Thread thread : threads) {
            thread.join();
        }
        return new TreeMap<>(passedMap);
    }

    public static Map<String, Integer> studentsWithPassByRoom(Map<String, List<Submission>> rooms)
            throws InterruptedException, ExecutionException {
        // TODO: one Callable<Integer> per room, started with submit: the number of DIFFERENT students
        // with at least one passed submission. Keep the Futures in a map, then get() them.
        // Shut the pool down. Sorted by room.
        ExecutorService executor = Executors.newFixedThreadPool(2);
        Map<String, Future<Integer>> futures = new TreeMap<>();
        for (Map.Entry<String, List<Submission>> entry : rooms.entrySet()) {
            futures.put(entry.getKey(), executor.submit(() -> {
                Set<String> students = new HashSet<>();
                for (Submission s : entry.getValue()) {
                    if (s.isPassed()) students.add(s.getStudentId());
                }
                return students.size();
            }));
        }
        Map<String, Integer> passedMap = new TreeMap<>();
        for (Map.Entry<String, Future<Integer>> entry : futures.entrySet()) {
            passedMap.put(entry.getKey(), entry.getValue().get());
        }

        executor.shutdown();
        return passedMap;
    }
}

// ==================== 2. GradeBook ====================

class GradeBook {
    // student -> (task -> best points)
    private final Map<String, Map<String, Integer>> best = new TreeMap<>();
    // TODO: add a ReadWriteLock field
    ReadWriteLock lock = new ReentrantReadWriteLock();

    public void record(Submission s) {
        // TODO: under the WRITE lock, keep only the best points per student per task
        lock.writeLock().lock();
        try {
            // (computeIfAbsent + merge with Math::max). unlock() goes in finally.
            best.computeIfAbsent(s.getStudentId(), k -> new TreeMap<>()).merge(s.getTask(), s.getPoints(), Math::max);
        } finally {
            lock.writeLock().unlock();
        }
    }

    public void recordConcurrently(Map<String, List<Submission>> rooms) throws InterruptedException {
        // TODO: one Thread per room, each calls record for all its submissions. Join them all.
        List<Thread> threads = new ArrayList<>();
        for (List<Submission> list : rooms.values()) {   // one room
            Thread t = new Thread(() -> {
                for (Submission s : list) {
                    record(s);
                }
            });
            t.start();
            threads.add(t);
        }
        for (Thread t : threads) {
            t.join();
        }
    }

    public int studentCount() {
        // TODO: number of students, under the READ lock
        lock.readLock().lock();
        try {
            return best.size();
        } finally {
            lock.readLock().unlock();
        }
    }

    public Map<String, Integer> totalByStudent() {
        // TODO: student -> sum of best points over all tasks, sorted by student, under the READ lock
        lock.readLock().lock();
        try {
            Map<String, Integer> sumOfBestPoints = best.entrySet()
                    .stream()
                    .collect(Collectors.toMap(
                            Map.Entry::getKey,
                            e -> e.getValue().values().stream().mapToInt(Integer::intValue).sum(),
                            (a, b) -> a,      // needed to reach the 4th argument; student keys never repeat
                            TreeMap::new
                    ));
            return sumOfBestPoints;
        } finally {
            lock.readLock().unlock();
        }
    }
}

// ==================== 3. GradingStats ====================

class GradingStats {
    // TODO: fields: AtomicInteger graded, AtomicInteger passed, AtomicLong points,
    AtomicInteger graded = new AtomicInteger();
    AtomicInteger passed = new AtomicInteger();
    AtomicInteger points = new AtomicInteger();
    // ConcurrentHashMap<String, Submission> top (task -> the best submission so far)
    Map<String, Submission> top = new ConcurrentHashMap<>();

    public void record(Submission s) {
        // TODO: count one new graded submission.
        // 1. graded +1, passed +1 if it passed, add its points to points.
        graded.getAndIncrement();
        if (s.isPassed()) passed.getAndIncrement();
        points.addAndGet(s.getPoints());
        // 2. top.compute(task, ...): keep the old submission or replace it with s, whichever has
        //    more points. Same points -> the smaller student index wins.
        top.compute(s.getTask(), (task, old) -> {
            if (old == null) return s;
            if (s.getPoints() > old.getPoints()) return s;
            if (s.getPoints() == old.getPoints() && s.getStudentId().compareTo(old.getStudentId()) < 0) return s;
            return old;
        });
        // No locks and no synchronized in this class.
    }

    public int getGraded() {
        // TODO: return the number of graded submissions
        return graded.get();
    }

    public int getPassed() {
        // TODO: return the number of passed submissions
        return passed.get();
    }

    public long getPoints() {
        // TODO: return the sum of all points
        return points.get();
    }

    public Map<String, Submission> topPerTask() {
        // TODO: return a copy of top, sorted by task
        return new TreeMap<>(top);
    }
}

// ==================== 4. LimitedRunner ====================

class LimitedRunner extends TestRunner {
    // TODO: fields: Semaphore permits, AtomicInteger inside (tests running right now),
    final Semaphore permits;
    AtomicInteger inside = new AtomicInteger();
    // AtomicInteger maxInside (the biggest value inside ever had)
    AtomicInteger maxInside = new AtomicInteger();

    public LimitedRunner(String name, long delayMs, int maxParallel) {
        super(name, delayMs);
        // TODO: create the semaphore with maxParallel permits
        permits = new Semaphore(maxParallel);
    }

    // Helper for run and tryRun. The thread that calls it already has a permit.
    private int runWithPermit(Submission s) {
        // TODO:
        // 1. inside +1, and remember the new value: int now = inside.incrementAndGet();
        int now = inside.incrementAndGet();
        // 2. if now is a new maximum, save it: maxInside.accumulateAndGet(now, Math::max);
        maxInside.accumulateAndGet(now, Math::max);
        // 3. return super.run(s) (the real test). In finally: inside -1, then give the permit back.
        try {
            return super.run(s);
        } finally {
            inside.decrementAndGet();
            permits.release();
        }
    }

    @Override
    public int run(Submission s) {
        // TODO: acquire a permit, waiting as long as needed, then return runWithPermit(s).
        try {
            permits.acquire();
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
            return -1;
        }
        return runWithPermit(s);
        // If acquire throws InterruptedException: Thread.currentThread().interrupt(); and return -1.
    }

    public int tryRun(Submission s, long waitMs) throws InterruptedException {
        // TODO: wait at most waitMs for a permit. Got one: return runWithPermit(s). Otherwise return -1.
        if (!permits.tryAcquire(waitMs, TimeUnit.MILLISECONDS)) return -1;
        return runWithPermit(s);
    }

    public int getMaxInside() {
        // TODO: return the biggest number of tests that ever ran at the same time
        return maxInside.get();
    }
}

// ==================== 5. Judge ====================

class Judge {
    private final TestRunner runner;

    public Judge(TestRunner runner) {
        this.runner = runner;
    }

    public List<Integer> gradeAll(List<Submission> list, int threads)
            throws InterruptedException, ExecutionException {
        // TODO:
        // 1. Make a List<Callable<Integer>> with one job per submission: () -> runner.run(s)
        List<Callable<Integer>> jobs = new ArrayList<>();
        for (Submission submission : list) {
            jobs.add(() -> runner.run(submission));
        }
        // 2. Run all jobs with invokeAll on a fixed pool with `threads` threads, and put the
        //    points from the futures it returns in a list (same order as the submissions).
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        List<Future<Integer>> futures = executor.invokeAll(jobs);
        List<Integer> points = new ArrayList<>();
        for (Future<Integer> future : futures) {
            points.add(future.get());
        }
        // 3. Shut the pool down and return the list.
        executor.shutdown();
        return points;
    }

    public int gradeWithTimeout(Submission s, long timeoutMs)
            throws InterruptedException, ExecutionException {
        // TODO: submit runner.run(s) to a pool with 1 thread and wait for the points at most timeoutMs.
        ExecutorService executor = Executors.newFixedThreadPool(1);
        Future<Integer> future = executor.submit(() -> runner.run(s));
        // In time: return the points. TimeoutException: cancel the future and return -1.
        try {
            return future.get(timeoutMs, TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            future.cancel(true);
            return -1;
        } finally {
            // In finally: shutdownNow(), so a test that is still running gets interrupted.
            executor.shutdownNow();
        }
    }

    public static String gradeFastest(List<TestRunner> servers, Submission s)
            throws InterruptedException, ExecutionException {
        // TODO: send s to ALL the servers at once and use only the first answer.
        // 1. One Callable<String> per server. It runs s there and returns "<server name>:<points>".
        ExecutorService pool = Executors.newFixedThreadPool(servers.size());
        List<Callable<String>> answers = new ArrayList<>();
        for (TestRunner server : servers) {
            answers.add(() -> server.getName() + ":" + server.run(s));
        }
        // 2. invokeAny gives you the result of the first job that finishes.
        String first = pool.invokeAny(answers);
        // 3. shutdownNow() the pool, the slower servers are not needed any more.
        pool.shutdownNow();
        return first;
    }
}

// #################### PART B ####################

// ==================== 6. ResultCache ====================

class ResultCache {
    private final TestRunner runner;
    private final long ttlMs;
    // TODO: fields: ConcurrentHashMap<String, CachedResult> cache (submission key -> saved result),
    Map<String, CachedResult> cache = new ConcurrentHashMap<>();
    // AtomicInteger runs (how many times the runner was really called),
    AtomicInteger runs = new AtomicInteger();
    // ScheduledExecutorService cleaner
    ScheduledExecutorService cleaner;

    public ResultCache(TestRunner runner, long ttlMs) {
        this.runner = runner;
        this.ttlMs = ttlMs;
    }

    public int get(Submission s) {
        // TODO: return the points of s, and run the tests only if needed.
        // Use cache.compute(s.getKey(), ...):
        CachedResult result = cache.compute(s.getKey(), (key, old) -> {
            if (old != null && !old.isExpired()) {
                // - there is a saved result and it is not expired: keep it
                return old;
            }
            // - otherwise: runs +1, call runner.run(s) and save a new CachedResult(points, ttlMs)
            runs.incrementAndGet();
            return new CachedResult(runner.run(s), ttlMs);
        });
        return result.getPoints();
    }

    public void startCleaner(long periodMs) {
        // TODO: create the scheduler. Every periodMs it removes all expired results from the cache.
        cleaner = Executors.newScheduledThreadPool(1);
        cleaner.scheduleAtFixedRate(
                () -> cache.values().removeIf(CachedResult::isExpired),
                periodMs,
                periodMs,
                TimeUnit.MILLISECONDS
        );
    }

    public void stopCleaner() {
        // TODO: shut the scheduler down
        cleaner.shutdown();
    }

    public int getRuns() {
        // TODO: return how many times the runner was really called
        return runs.get();
    }

    public int size() {
        // TODO: return how many results are saved right now
        return cache.size();
    }
}

class CachedResult {
    // TODO: fields: int points, long expiresAt (the moment when this result stops being valid)
    int points;
    long expiresAt;

    CachedResult(int points, long ttlMs) {
        // TODO: save the points. expiresAt = now (System.currentTimeMillis()) + ttlMs
        this.points = points;
        this.expiresAt = System.currentTimeMillis() + ttlMs;
    }

    int getPoints() {
        // TODO: return the points
        return points;
    }

    boolean isExpired() {
        // TODO: return true if the current time is after expiresAt
        return System.currentTimeMillis() > expiresAt;
    }
}

// ==================== 7. GradingServer ====================

class GradingServer {
    private final ResultCache cache;
    private final GradeBook book;
    private final GradingStats stats;
    // TODO: fields: BlockingQueue<Submission> queue, AtomicInteger processed, boolean stopped
    BlockingQueue<Submission> queue = new LinkedBlockingQueue<>();
    AtomicInteger processed = new AtomicInteger();
    boolean stopped = false;

    public GradingServer(ResultCache cache, GradeBook book, GradingStats stats) {
        this.cache = cache;
        this.book = book;
        this.stats = stats;
    }

    // The work of ONE grader.
    private void gradeUntilInterrupted() {
        // TODO: repeat forever:
        // 1. take() the next submission from the queue (waits if the queue is empty)
        try {
            while (true) {
                Submission s = queue.take();
                // 2. cache.get(s) to test it
                cache.get(s);
                // 3. record it in book and in stats
                book.record(s);
                stats.record(s);
                // 4. processed +1 (last, so that "processed" means completely done)
                processed.incrementAndGet();
            }
        } catch (InterruptedException e) {
            // InterruptedException means "stop": put the try AROUND the while, and the loop ends by itself.
            Thread.currentThread().interrupt();
        }
    }

    // The work of ONE room.
    private void putAll(List<Submission> submissions) {
        // TODO: put() every submission of the room into the queue
        try {
            for (Submission submission : submissions) {
                queue.put(submission);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public int process(Map<String, List<Submission>> rooms, int graders) throws InterruptedException {
        // TODO:
        // 1. Graders: a fixed pool with `graders` threads, each running gradeUntilInterrupted.
        ExecutorService pool = Executors.newFixedThreadPool(graders);
        for (int i = 0; i < graders; i++) {
            pool.submit(this::gradeUntilInterrupted);
        }
        // 2. Monitor: a scheduled executor that prints this line every 100 ms:
        //    "[monitor] waiting=<queue size> graded=<processed>"
        ScheduledExecutorService monitor = Executors.newSingleThreadScheduledExecutor();
        monitor.scheduleAtFixedRate(() -> System.out.printf("[monitor] waiting=%d graded=%d\n", queue.size(), processed.get()),
                0,
                100,
                TimeUnit.MILLISECONDS);
        // 3. Rooms: one Thread per room that calls putAll with the list of its room. Join them.
        List<Thread> threads = new ArrayList<>();
        for (List<Submission> list : rooms.values()) {
            Thread t = new Thread(() -> putAll(list));
            t.start();
            threads.add(t);
        }
        for (Thread t : threads) {
            t.join();
        }
        // 4. Everything is in the queue now, but maybe not graded yet. Wait until processed is equal
        //    to the number of all submissions: while (...) Thread.sleep(10);
        int total = 0;
        for (List<Submission> list : rooms.values()) {
            total += list.size();
        }
        while (processed.get() < total) {
            Thread.sleep(10);
        }
        // 5. shutdownNow() the monitor and the graders. Graders waiting in take() get interrupted.
        //    stopped = what graders.awaitTermination(1, TimeUnit.SECONDS) returns.
        pool.shutdownNow();
        monitor.shutdownNow();
        stopped = pool.awaitTermination(1, TimeUnit.SECONDS);
        // 6. Return processed.
        return processed.get();
    }

    public boolean isStopped() {
        // TODO: return whether all graders stopped
        return stopped;
    }
}

// ==================== 8. Dispatcher ====================

class Dispatcher {
    private final long searchMs;   // how long one search for a computer takes
    private final long waitMs;     // how long a dispatcher waits for the lock
    private final List<Computer> free = new ArrayList<>();
    // TODO: fields: ReentrantLock lock (protects the list free), BlockingQueue<Request> requests,
    ReentrantLock lock = new ReentrantLock();
    BlockingQueue<Request> requests = new LinkedBlockingQueue<>();
    // AtomicInteger added, matched and rejected, AtomicLong totalDistance,
    AtomicInteger added = new AtomicInteger();
    AtomicInteger matched = new AtomicInteger();
    AtomicInteger rejected = new AtomicInteger();
    AtomicLong totalDistance = new AtomicLong();
    // ExecutorService pool (you create it in start)
    ExecutorService pool;

    public Dispatcher(long searchMs, long waitMs) {
        this.searchMs = searchMs;
        this.waitMs = waitMs;
    }

    public void addComputer(Computer c) {
        // TODO: add c to the list free, while holding the lock
        lock.lock();
        try {
            free.add(c);
        } finally {
            lock.unlock();
        }
    }

    public void addRequest(Request r) {
        // TODO: added +1, then put r in the queue with requests.offer(r)
        added.incrementAndGet();
        requests.offer(r);
        // (offer is like put, but it never waits, so there is no InterruptedException)
    }

    // Returns null if the request must be rejected.
    private Computer takeClosest(Request r) throws InterruptedException {
        // TODO:
        // 1. Wait at most waitMs for the lock. Didn't get it: return null.
        if (!lock.tryLock(waitMs, TimeUnit.MILLISECONDS)) return null;
        // Unlock in finally, but only if you got the lock in step 1.
        try {
            // 2. No free computers: return null.
            if (free.isEmpty()) return null;
            // 3. Thread.sleep(searchMs) (the search is slow, and the lock stays taken the whole time).
            Thread.sleep(searchMs);
            // 4. Find the computer with the smallest r.distanceTo(c). Same distance -> smaller name.
            Computer best = free.get(0);
            for (Computer c : free) {
                int d = r.distanceTo(c);
                int bestD = r.distanceTo(best);
                if (d < bestD || (d == bestD && c.getName().compareTo(best.getName()) < 0)) {
                    best = c;
                }
            }
            // 5. Remove it from free and return it.
            free.remove(best);
            return best;
        } finally {
            lock.unlock();
        }
    }

    // The work of ONE dispatcher.
    private void dispatchUntilInterrupted() {
        // TODO: repeat forever (try around the while, like in GradingServer):
        try {
            while (true) {
                // 1. take() the next request and call takeClosest for it
                Request r = requests.take();
                Computer closest = takeClosest(r);
                // 2. null: rejected +1. Otherwise: add the distance to totalDistance, then matched +1.
                if (closest == null) {
                    rejected.incrementAndGet();
                } else {
                    totalDistance.addAndGet(r.distanceTo(closest));
                    matched.incrementAndGet();
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public void start(int dispatchers) {
        // TODO: create a fixed pool with `dispatchers` threads, each running dispatchUntilInterrupted
        pool = Executors.newFixedThreadPool(dispatchers);
        for (int i = 0; i < dispatchers; i++) {
            pool.execute(this::dispatchUntilInterrupted);
        }
    }

    public boolean finish() throws InterruptedException {
        // TODO: wait until every request is matched or rejected (matched + rejected equals added),
        // then stop the dispatchers. Return true if they all stopped within 1 second.
        while (matched.get() + rejected.get() != added.get()) {
            Thread.sleep(100);
        }
        pool.shutdownNow();                                   // interrupts take()
        return pool.awaitTermination(1, TimeUnit.SECONDS);    // true if all stopped
    }

    public int getMatched() {
        // TODO: return the number of matched requests
        return matched.get();
    }

    public int getRejected() {
        // TODO: return the number of rejected requests
        return rejected.get();
    }

    public double getAverageDistance() {
        // TODO: return the average distance of the matched requests, or 0 if there are none
        return (matched.get() != 0) ? (double) totalDistance.get() / matched.get() : 0;
    }
}

// GIVEN. A free computer in the lab.
class Computer {
    private final String name;
    private final int seat;

    Computer(String name, int seat) {
        this.name = name;
        this.seat = seat;
    }

    String getName() {
        return name;
    }

    int getSeat() {
        return seat;
    }
}

// GIVEN. A student who waits for a computer near their seat.
class Request {
    private final String studentId;
    private final int seat;

    Request(String studentId, int seat) {
        this.studentId = studentId;
        this.seat = seat;
    }

    String getStudentId() {
        return studentId;
    }

    int distanceTo(Computer c) {
        return Math.abs(seat - c.getSeat());
    }
}

// GIVEN. Runs one test and tells you if your code is stuck or left threads running.
class LabTest {
    private static final long LIMIT_MS = 10_000;

    public interface Part {
        void run() throws Exception;
    }

    public static void run(String title, Part part) throws InterruptedException {
        System.out.printf("== %s ==%n", title);
        Set<Thread> before = Thread.getAllStackTraces().keySet();
        Thread runner = new Thread(() -> {
            try {
                part.run();
            } catch (Throwable e) {
                System.out.printf("FAILED: %s%n", e);
                e.printStackTrace(System.out);
            }
        }, "test");
        runner.start();
        runner.join(LIMIT_MS);

        if (runner.isAlive()) {
            System.out.printf("STUCK: this part didn't finish in %d s. Threads that are still waiting:%n", LIMIT_MS / 1000);
            for (Thread t : newThreads(before)) {
                System.out.printf("  %s at %s%n", t.getName(), whereInYourCode(t));
            }
            System.exit(1);
        }

        long deadline = System.currentTimeMillis() + 500;
        while (!newThreads(before).isEmpty() && System.currentTimeMillis() < deadline) {
            Thread.sleep(10);
        }
        for (Thread t : newThreads(before)) {
            System.out.printf("WARNING: %s is still running. Did you shut its pool down?%n", t.getName());
        }
    }

    private static List<Thread> newThreads(Set<Thread> before) {
        List<Thread> result = new ArrayList<>();
        for (Thread t : Thread.getAllStackTraces().keySet()) {
            if (!before.contains(t) && t.isAlive() && !t.isDaemon()) {
                result.add(t);
            }
        }
        result.sort(Comparator.comparing(Thread::getName));
        return result;
    }

    private static String whereInYourCode(Thread t) {
        for (StackTraceElement frame : t.getStackTrace()) {
            boolean noPackage = !frame.getClassName().contains(".");
            if (noPackage && frame.getFileName() != null) {
                return frame.getFileName() + ":" + frame.getLineNumber();
            }
        }
        return "an idle pool (waiting for tasks)";
    }
}
