import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

// README 1.6 - Thread-safe TTL cache  (aud 8 task 4)

class MapsApi {
    final AtomicInteger calls = new AtomicInteger();

    public List<String> route(String from, String to) {
        calls.incrementAndGet();
        try {
            Thread.sleep(400);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return List.of(from, "Boulevard Partizanski", to);
    }
}

class CachedRoute {
    private List<String> steps;
    private long expiresAt;
    private final ReadWriteLock lock = new ReentrantReadWriteLock();

    CachedRoute(List<String> steps, long ttlMs) {
        this.steps = steps;
        this.expiresAt = System.currentTimeMillis() + ttlMs;
    }

    public boolean isExpired() {
        lock.readLock().lock();
        try {
            return System.currentTimeMillis() > expiresAt;
        } finally {
            lock.readLock().unlock();
        }
    }

    public List<String> getSteps() {
        lock.readLock().lock();
        try {
            return List.copyOf(steps);
        } finally {
            lock.readLock().unlock();
        }
    }

    void update(List<String> steps, long ttlMs) {
        lock.writeLock().lock();
        try {
            this.steps = steps;
            this.expiresAt = System.currentTimeMillis() + ttlMs;
        } finally {
            lock.writeLock().unlock();
        }
    }
}

public class RouteCache {
    private final ConcurrentHashMap<String, CachedRoute> cache = new ConcurrentHashMap<>();
    private final MapsApi api;      // which API to call on a miss
    private final long ttlMs;       // how long each entry lives
    private final ScheduledExecutorService cleaner = Executors.newScheduledThreadPool(1);

    public RouteCache(MapsApi api, long ttlMs) {
        this.api = api;
        this.ttlMs = ttlMs;
    }

    public List<String> getRoute(String from, String to) {
        String key = from + "->" + to;
        CachedRoute e = cache.get(key);
        if (e != null && !e.isExpired()) return e.getSteps();      // fast path: a hit needs no locking

        return cache.compute(key, (k, old) -> {                     // one thread per key in here
            if (old != null && !old.isExpired()) return old;        // someone refreshed it while we waited
            List<String> fresh = api.route(from, to);
            if (old == null) return new CachedRoute(fresh, ttlMs);  // first time: new entry
            old.update(fresh, ttlMs);                               // expired: refresh it
            return old;
        }).getSteps();
    }

    public int size() {
        return cache.size();
    }

    public void startCleaner(long periodMs) {
        cleaner.scheduleAtFixedRate(() -> cache.entrySet().removeIf(en -> {
            boolean expired = en.getValue().isExpired();
            if (expired) {
                System.out.printf("[Cleanup] removing %s%n", en.getKey());
            }
            return expired;
        }), periodMs, periodMs, TimeUnit.MILLISECONDS);
    }

    public void stopCleaner() {
        cleaner.shutdown();     // or the cleaner thread keeps the program running forever
    }

    public static void main(String[] args) throws Exception {
        // 12 route lookups: queries.get(i)[0] = from, [1] = to
        List<String[]> queries = List.of(
                new String[]{"Center", "Airport"},
                new String[]{"Center", "Airport"},
                new String[]{"Karpos", "Center"},
                new String[]{"Center", "Airport"},
                new String[]{"Aerodrom", "Karpos"},
                new String[]{"Karpos", "Center"},
                new String[]{"Center", "Airport"},
                new String[]{"Aerodrom", "Karpos"},
                new String[]{"Karpos", "Center"},
                new String[]{"Center", "Airport"},
                new String[]{"Center", "Airport"},
                new String[]{"Karpos", "Center"});

        // Step 1: the slow API, no cache
        MapsApi api = new MapsApi();
        long start = System.currentTimeMillis();
        api.route("Center", "Airport");
        api.route("Center", "Airport");
        api.route("Center", "Airport");
        System.out.printf("no cache: API calls %d, %d ms%n", api.calls.get(), System.currentTimeMillis() - start);

        // Step 2: a simple HashMap cache, one thread
        api.calls.set(0);
        start = System.currentTimeMillis();
        Map<String, List<String>> cache = new HashMap<>();
        String key = "Center->Airport";

        for (int i = 0; i < 3; i++) {
            List<String> route = cache.get(key);
            if (route == null) {                              // miss: call the API and store the result
                route = api.route("Center", "Airport");
                cache.put(key, route);
            }
        }
        System.out.printf("HashMap cache: API calls %d, %d ms%n", api.calls.get(), System.currentTimeMillis() - start);

        // Step 3: same lookup from 4 threads -> check-then-act race
        api.calls.set(0);
        start = System.currentTimeMillis();
        Map<String, List<String>> concurrentCache = new ConcurrentHashMap<>();

        Runnable lookup = () -> {
            List<String> route = concurrentCache.get(key);
            if (route == null) {                              // all 4 threads can see null at the same moment
                route = api.route("Center", "Airport");
                concurrentCache.put(key, route);
            }
        };

        ExecutorService executor = Executors.newFixedThreadPool(4);
        for (int i = 0; i < 4; i++) {
            executor.submit(lookup);
        }
        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.SECONDS);
        System.out.printf("check-then-act, 4 threads: API calls %d, %d ms%n", api.calls.get(), System.currentTimeMillis() - start);

        // Step 4: computeIfAbsent -> 1 API call
        api.calls.set(0);
        start = System.currentTimeMillis();
        Map<String, List<String>> atomicCache = new ConcurrentHashMap<>();

        Runnable atomicLookup = () -> atomicCache.computeIfAbsent(key, k -> api.route("Center", "Airport"));

        executor = Executors.newFixedThreadPool(4);
        for (int i = 0; i < 4; i++) {
            executor.submit(atomicLookup);
        }
        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.SECONDS);
        System.out.printf("computeIfAbsent, 4 threads: API calls %d, %d ms%n", api.calls.get(), System.currentTimeMillis() - start);

        // Step 5: TTL with CachedRoute + compute (getRoute in RouteCache)
        api.calls.set(0);
        start = System.currentTimeMillis();
        RouteCache routeCache = new RouteCache(api, 1000);    // entries live 1 s

        executor = Executors.newFixedThreadPool(4);
        for (String[] q : queries) {
            executor.submit(() -> routeCache.getRoute(q[0], q[1]));
        }
        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.SECONDS);
        System.out.printf("%d requests, API calls: %d, cached routes: %d, %d ms%n",
                queries.size(), api.calls.get(), routeCache.size(), System.currentTimeMillis() - start);

        Thread.sleep(1600);                                   // longer than the TTL -> everything expired
        routeCache.getRoute("Center", "Airport");
        System.out.printf("after TTL: API calls %d%n", api.calls.get());

        // Step 6: ReadWriteLock inside CachedRoute (no change in output)

        // Step 7a: ScheduledExecutorService on its own
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
        long t0 = System.currentTimeMillis();
        scheduler.scheduleAtFixedRate(() ->
                System.out.printf("tick at %d ms%n", (System.currentTimeMillis() - t0) / 100 * 100), 500, 500, TimeUnit.MILLISECONDS);
        Thread.sleep(2200);
        scheduler.shutdown();

        // Step 7b: the final run = the whole aud task
        api.calls.set(0);
        start = System.currentTimeMillis();
        RouteCache finalCache = new RouteCache(api, 1000);
        finalCache.startCleaner(500);                          // removes expired entries every 500 ms

        executor = Executors.newFixedThreadPool(4);
        for (String[] q : queries) {
            executor.submit(() -> finalCache.getRoute(q[0], q[1]));
        }
        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.SECONDS);
        System.out.printf("Requests: %d, API calls: %d, cache size: %d, time %d%n",
                queries.size(), api.calls.get(), finalCache.size(), System.currentTimeMillis() - start);

        Thread.sleep(1600);                                    // TTL passes, the cleaner runs
        System.out.printf("After TTL, cache size: %d%n", finalCache.size());

        finalCache.getRoute("Center", "Airport");
        System.out.printf("API calls: %d%n", api.calls.get());
        finalCache.stopCleaner();
    }
}