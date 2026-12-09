import java.util.ArrayList;
import java.util.List;

// README 1.1 - Threads, start(), join()  (aud 8 task 1)
// Implement everything from Exercise 1.1. main is given and won't compile until you do.

class LogFile {
    private String name;
    private List<String> lines;

    public LogFile(String name, List<String> lines) {
        this.name = name;
        this.lines = lines;
    }

    public List<String> getLines() {
        try {
            Thread.sleep(300);   // pretend reading this file from disk is slow
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return lines;
    }
}

class ErrorCounterTask extends Thread {
    private LogFile file;
    private long errorCount;

    public ErrorCounterTask(LogFile file) {
        this.file = file;
    }

    @Override
    public void run() {
        errorCount = file.getLines().stream().filter(l -> l.contains("ERROR")).count();
    }

    public long getErrorCount() {
        return errorCount;
    }
}

class ErrorCounterJob implements Runnable {
    private LogFile file;
    private long errorCount;

    public ErrorCounterJob(LogFile file) {
        this.file = file;
    }

    @Override
    public void run() {
        errorCount = file.getLines().stream().filter(l -> l.contains("ERROR")).count();
    }

    public long getErrorCount() {
        return errorCount;
    }
}

public class LogErrorCounter {

    public static void main(String[] args) throws InterruptedException {
        List<LogFile> files = List.of(
                new LogFile("auth", List.of(
                        "INFO user 17 logged in",
                        "ERROR token expired",
                        "INFO ride requested",
                        "ERROR payment declined",
                        "WARN slow response")),
                new LogFile("dispatch", List.of(
                        "ERROR no drivers near rider R4",
                        "INFO matched R1 with D4",
                        "ERROR GPS timeout")),
                new LogFile("payments", List.of(
                        "INFO charge ok",
                        "INFO refund ok")));
        System.out.printf("Found %d log files.%n", files.size());

        long start = System.currentTimeMillis();
        long seq = countErrorsSequential(files);
        System.out.printf("Sequential: %d errors in %d ms%n", seq, System.currentTimeMillis() - start);

        start = System.currentTimeMillis();
        long conc = countErrorsConcurrent(files);
        System.out.printf("Concurrent: %d errors in %d ms%n", conc, System.currentTimeMillis() - start);

        start = System.currentTimeMillis();
        long run = countErrorsWithRunnable(files);
        System.out.printf("Runnable:   %d errors in %d ms%n", run, System.currentTimeMillis() - start);
    }

    public static long countErrorsSequential(List<LogFile> files) {
        return files
                .stream()
                .flatMap(f -> f.getLines()
                .stream()).filter(l -> l.contains("ERROR"))
                .count();
    }

    public static long countErrorsConcurrent(List<LogFile> files) throws InterruptedException {
        List<ErrorCounterTask> tasks = new ArrayList<>();
        for (LogFile file : files) {
            ErrorCounterTask task = new ErrorCounterTask(file);
            tasks.add(task);
            task.start();
        }
        long total = 0;
        for (ErrorCounterTask task : tasks) {
            task.join();
            total+=task.getErrorCount();
        }
        return total;
    }

    public static long countErrorsWithRunnable(List<LogFile> files) throws InterruptedException {
        List<ErrorCounterJob> jobs = new ArrayList<>();    // to read the results later
        List<Thread> threads = new ArrayList<>();          // to join() later

        // 1. start everything
        for (LogFile file : files) {
            ErrorCounterJob job = new ErrorCounterJob(file);
            Thread t = new Thread(job);
            jobs.add(job);
            threads.add(t);
            t.start();
        }

        // 2. wait for every thread to finish
        for (Thread t : threads) {
            t.join();
        }

        // 3. now every job has its count, so add them up
        long total = 0;
        for (ErrorCounterJob job : jobs) {
            total += job.getErrorCount();
        }
        return total;
    }
}
