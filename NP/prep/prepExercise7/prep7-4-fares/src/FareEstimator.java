import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

// README 1.4 - ExecutorService, Callable, Future  (aud 8 task 3)
// README 1.5 - invokeAll, Semaphore
// Build main up step by step (README 1.4 steps 1-5, then 1.5 steps 6-8).
// Keep each finished step in main (or comment it out) and add the next one below it.

class FareApi {
    private final Semaphore permits;            // the field

    public FareApi(int maxConcurrent) {
        permits = new Semaphore(maxConcurrent); // created with N permits
    }

    public double estimate(double km) throws InterruptedException {
        permits.acquire();                      // take a permit (wait if none free)
        try {
            Thread.sleep(500);
            return 80 + 45 * km;
        } finally {
            permits.release();                  // ALWAYS give it back
        }
    }

    public double estimateOrFail(double km) throws InterruptedException {
        if (!permits.tryAcquire(300, TimeUnit.MILLISECONDS)) {
            throw new IllegalStateException("API busy");
        }
        try {
            Thread.sleep(500);
            return 80 + 45 * km;
        } finally {
            permits.release();
        }
    }
}

public class FareEstimator {

    public static void main(String[] args) throws Exception {
        // Step 1: one executor, one Runnable
//        ExecutorService executor = Executors.newSingleThreadExecutor();
//        executor.submit(() -> System.out.printf("Hello from %s%n", Thread.currentThread().getName()));
//        System.out.printf("Main continues on %s %n", Thread.currentThread().getName());
//        executor.shutdown();

        // Step 2: one Callable, one Future

//        ExecutorService executor = Executors.newSingleThreadExecutor();
//        long start = System.currentTimeMillis();
//
//        Future<Double> future = executor.submit(() -> api.estimate(3.5));
//        System.out.printf("submitted after %s ms, done? %s%n", System.currentTimeMillis() - start, future.isDone());
//
//        double fare = future.get();
//        System.out.printf("got %.2f after %s ms, done? %s%n", fare, System.currentTimeMillis() - start, future.isDone());
//        executor.shutdown();

        // Step 3: two tasks, pool of 1 vs pool of 2
//        for (int i = 1; i <= 2 ; i++) {
//            ExecutorService executor = Executors.newFixedThreadPool(i);
//            long start = System.currentTimeMillis();
//            Future<Double> f1 = executor.submit(() -> api.estimate(3.5));
//            Future<Double> f2 = executor.submit(() -> api.estimate(10));
//            double total = f1.get() + f2.get();
//            System.out.printf("pool %d: %.2f in %s ms%n", i, total, System.currentTimeMillis() - start);
//            executor.shutdown();
//        }

        // Step 4: get() with a timeout
//        ExecutorService executor = Executors.newSingleThreadExecutor();
//        Future<Double> slow = executor.submit(() -> api.estimate(1));
//        try {
//            slow.get(200, TimeUnit.MILLISECONDS);
//        } catch (TimeoutException e) {
//            System.out.printf("Timeout: %s%n", e);
//        }
//        executor.shutdown();

        // Step 5: all rides, sequential vs pool 5 vs pool 2
        FareApi api = new FareApi(100);   // 100 permits = practically no limit (matters from step 7)
        List<String> ids = List.of("R1", "R2", "R3", "R4", "R5");
        List<Double> kms = List.of(3.5, 10.0, 1.2, 7.8, 0.5);

        long start = System.currentTimeMillis();
        double total = totalSequential(api, ids, kms);
        System.out.printf("Sequential: total %.2f in %d ms%n", total, System.currentTimeMillis() - start);

        int[] poolSizes = {5, 2};
        for (int pool : poolSizes) {
            start = System.currentTimeMillis();
            total = totalWithPool(api, kms, pool);
            System.out.printf("Pool %d: total %.2f in %d ms%n", pool, total, System.currentTimeMillis() - start);
        }

        // Step 6: invokeAll
        start = System.currentTimeMillis();
        total = totalWithInvokeAll(api, kms, 5);
        System.out.printf("invokeAll: total %.2f in %d ms%n", total, System.currentTimeMillis() - start);

        // Step 7: limit the API with a Semaphore (FareApi)
        FareApi limited = new FareApi(2);   // the API allows only 2 calls at once

        start = System.currentTimeMillis();
        total = totalWithInvokeAll(limited, kms, 5);
        System.out.printf("Pool 5 + semaphore 2: total %.2f in %d ms%n", total, System.currentTimeMillis() - start);

        // Step 8: tryAcquire -> estimateOrFail
        countSuccessful(limited, kms, 5);
    }
    public static double totalSequential(FareApi api, List<String> ids, List<Double> kms) throws InterruptedException {
        double total = 0;
        for (int i = 0; i < kms.size(); i++) {
            double fare = api.estimate(kms.get(i));
            total+=fare;
            System.out.printf("%s: %s%n", ids.get(i), fare);
        }
        return total;
    }
    public static double totalWithPool(FareApi api, List<Double> kms, int poolSize) throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(poolSize);
        List<Future<Double>> futures = new ArrayList<>();
        for (int i = 0; i < kms.size(); i++) {
            int index = i;
            futures.add(executor.submit(() -> api.estimate(kms.get(index))));
        }
        double total = 0;
        for (Future<Double> future : futures) {
            total+=future.get();
        }
        executor.shutdown();
        return total;
    }
    public static double totalWithInvokeAll(FareApi api, List<Double> kms, int poolSize) throws Exception {
        List<Callable<Double>> tasks = new ArrayList<>();
        for (Double km : kms) {
            tasks.add(() -> api.estimate(km));
        }

        ExecutorService executor = Executors.newFixedThreadPool(poolSize);
        List<Future<Double>> futures = executor.invokeAll(tasks);

        double total = 0;
        for (Future<Double> future : futures) {
            total+=future.get();
        }
        executor.shutdown();
        return total;
    }

    public static int countSuccessful(FareApi api, List<Double> kms, int poolSize) throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(poolSize);
        List<Future<Double>> futures = new ArrayList<>();
        for (Double km : kms) {
            futures.add(executor.submit(() -> api.estimateOrFail(km)));
        }
        int ok = 0;
        int busy = 0;
        for (Future<Double> future : futures) {
            try {
                future.get();                 // if this line doesn't throw, the ride succeeded
                ok++;
            } catch (ExecutionException e) {
                busy++;
                System.out.printf("failed: %s%n", e.getCause().getMessage());
            }
        }
        executor.shutdown();
        System.out.printf("ok %d busy %d%n", ok, busy);
        return ok;
    }
}
