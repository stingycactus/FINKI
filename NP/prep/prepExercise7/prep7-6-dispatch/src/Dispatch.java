import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReentrantLock;

// README 1.7 - Producer/consumer: taxi dispatch  (aud 8 task 5)
// Build it up step by step (README 1.7 steps 1-6). Keep finished steps in main (or comment them out).

class Rider {
    private final String id;
    private final double x;
    private final double y;

    public Rider(String id, double x, double y) {
        this.id = id;
        this.x = x;
        this.y = y;
    }

    public String getId() {
        return id;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }
}

class Driver {
    private final String id;
    private final double x;
    private final double y;

    public Driver(String id, double x, double y) {
        this.id = id;
        this.x = x;
        this.y = y;
    }

    public String getId() {
        return id;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }
}

class DispatchService {
    final BlockingQueue<Rider> riders = new LinkedBlockingQueue<>();
    final List<Driver> drivers = new ArrayList<>();
    final ReentrantLock driverLock = new ReentrantLock();
    final AtomicInteger matches = new AtomicInteger();
    final AtomicInteger rejectedTimeout = new AtomicInteger();
    final AtomicInteger rejectedEmpty = new AtomicInteger();
    final AtomicInteger taken = new AtomicInteger();
    final AtomicLong totalDistance = new AtomicLong();

    public void addRider(Rider r) throws InterruptedException {
        riders.put(r);
    }

    public void addDriver(Driver d) {
        driverLock.lock();
        try {
            drivers.add(d);
        } finally {
            driverLock.unlock();
        }
    }

    public int driverCount() {
        driverLock.lock();
        try {
            return drivers.size();
        } finally {
            driverLock.unlock();
        }
    }

    public double averageDistance() {
        long distance = totalDistance.get();
        int matchesInt = matches.get();
        return matchesInt > 0 ? distance / 1000.0 / matchesInt : 0;
    }

    public static double distance(Rider r, Driver d) {
        double dx = r.getX() - d.getX();
        double dy = r.getY() - d.getY();
        return Math.hypot(dx, dy);      // sqrt(dx*dx + dy*dy)
    }

    public void dispatchLoop() {
        try {
            while (true) {
                Rider r = riders.take();                              // step 1: wait for a rider
                taken.incrementAndGet();
                if (!driverLock.tryLock(2, TimeUnit.SECONDS)) {       // step 4: wait max 2 s
                    rejectedTimeout.incrementAndGet();
                    System.out.printf("[REJECT] %s: waited too long%n", r.getId());
                    continue;                                         // didn't get the lock, so DON'T unlock
                }
                Driver best = null;
                double bestDist = Double.MAX_VALUE;
                try {
                    if (drivers.isEmpty()) {
                        rejectedEmpty.incrementAndGet();
                        System.out.printf("[REJECT] %s: no drivers%n", r.getId());
                        continue;                                     // finally still unlocks
                    }
                    // TODO: sleep 200-500 ms, then for each driver: sleep 20 ms,
                    //       compute distance(r, d), keep the closest in best / bestDist
                    Thread.sleep(200 + ThreadLocalRandom.current().nextInt(301));   // 200..500 ms ("thinking")

                    for (Driver d : drivers) {
                        Thread.sleep(20);                                            // checking each driver takes time
                        double dist = distance(r, d);
                        if (dist < bestDist) {                                       // closer than the best so far
                            bestDist = dist;
                            best = d;
                        }
                    }
                    drivers.remove(best);                                            // that driver is now busy
                } finally {
                    driverLock.unlock();
                }
                matches.incrementAndGet();                            // atomics: no lock needed
                totalDistance.addAndGet(Math.round(bestDist * 1000));
                System.out.printf("[MATCH] %s -> %s (dist=%.2f)%n", r.getId(), best.getId(), bestDist);
            }
        } catch (InterruptedException e) {                            // step 2: interrupt = stop
            System.out.printf("%s stopped%n", Thread.currentThread().getName());
        }
    }
}

public class Dispatch {

    public static Runnable riderProducer(DispatchService service, AtomicInteger ids) {
        return () -> {
            try {
                while (true) {
                    String id = "R" + ids.incrementAndGet();                 // next unique number
                    double x = ThreadLocalRandom.current().nextDouble(10);  // 0 <= x < 10
                    double y = ThreadLocalRandom.current().nextDouble(10);
                    service.addRider(new Rider(id, x, y));                   // put into the queue
                    Thread.sleep(ThreadLocalRandom.current().nextInt(300));  // 0..299 ms
                }
            } catch (InterruptedException e) {
                // interrupted = stop quietly (try is OUTSIDE the loop, like step 2)
            }
        };
    }

    public static Runnable driverProducer(DispatchService service, AtomicInteger ids) {
        return () -> {
            try {
                while (true) {
                    String driver = "D" + ids.incrementAndGet();
                    double x = ThreadLocalRandom.current().nextDouble(10);
                    double y = ThreadLocalRandom.current().nextDouble(10);
                    service.addDriver(new Driver(driver, x, y));
                    Thread.sleep(250 + ThreadLocalRandom.current().nextInt(351));
                }
            } catch (InterruptedException e) {

            }
        };
    }

    public static void main(String[] args) throws Exception {
        // Step 1: BlockingQueue - a producer thread puts, main takes
        BlockingQueue<String> queue = new LinkedBlockingQueue<>();
        Thread producer = new Thread(() -> {
            try {
                for (int i = 0; i < 5; i++) {
                    Thread.sleep(200);
                    queue.put(String.format("R%d", i));
                    System.out.printf("put R%d%n", i);
                }
            } catch (InterruptedException e) {
                System.out.println("Thread interrupted");
            }
        });
        producer.start();
        long start = System.currentTimeMillis();
        for (int i = 0; i < 5; i++) {
            String r = queue.take();
            System.out.printf("main took %s at %d ms%n", r, (System.currentTimeMillis() - start) / 100 * 100);
        }
        producer.join();

        // Step 2: a consumer that loops forever, stopped with interrupt()
        Thread consumer = new Thread(() -> {
            try {
                while (true) {
                    System.out.printf("consumer took %s%n", queue.take());
                }
            } catch (InterruptedException e) {        // the exception jumps OUT of the loop
                System.out.printf("consumer stopped%n");
            }                                          // thread ends here
        });
        consumer.start();
        queue.put("R6");
        queue.put("R7");
        Thread.sleep(300);
        consumer.interrupt();
        consumer.join();
        System.out.printf("main done%n");
        // Step 3: Rider, Driver, DispatchService (fields, addRider, addDriver, driverCount, averageDistance)

        // Step 4: tryLock(2, SECONDS) experiment
        ReentrantLock lock = new ReentrantLock();
        Thread holder = new Thread(() -> {
            lock.lock();
            try {
                System.out.printf("holder: got the lock, keeping it 3 s%n");
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                System.out.println("Thread interrupted");
            } finally {
                lock.unlock();
                System.out.printf("holder: released%n");
            }
        });
        holder.start();
        Thread.sleep(100);

        start = System.currentTimeMillis();
        boolean got = lock.tryLock(2, TimeUnit.SECONDS);
        System.out.printf("tryLock(2 s): %b after %d ms%n", got, (System.currentTimeMillis() - start) / 100 * 100);
        if (got) lock.unlock();

        start = System.currentTimeMillis();
        got = lock.tryLock(2, TimeUnit.SECONDS);
        System.out.printf("tryLock(2 s) again: %b after %d ms%n", got, (System.currentTimeMillis() - start) / 100 * 100);
        if (got) lock.unlock();
        holder.join();
        // Step 5: dispatchLoop with 1 dispatcher and fixed drivers/riders

        // Step 6: the full simulation (pool of 7, producers, monitor, shutdownNow)
        int seconds = 10;
        DispatchService service = new DispatchService();
        AtomicInteger ids = new AtomicInteger();
        ExecutorService pool = Executors.newFixedThreadPool(7);
        pool.submit(service::dispatchLoop);
        pool.submit(service::dispatchLoop);
        pool.submit(service::dispatchLoop);
        pool.submit(riderProducer(service, ids));    // worker 4: makes riders
        pool.submit(riderProducer(service, ids));    // worker 5: makes riders

        pool.submit(driverProducer(service, ids));   // worker 6: makes drivers
        pool.submit(driverProducer(service, ids));   // worker 7: makes drivers

        ScheduledExecutorService monitor = Executors.newSingleThreadScheduledExecutor();
        monitor.scheduleAtFixedRate(() -> {
            System.out.printf("matches=%d rejTimeout=%d rejEmpty=%d waiting=%d drivers=%d avg=%.2f%n",
                    service.matches.get(),
                    service.rejectedTimeout.get(),
                    service.rejectedEmpty.get(),
                    service.riders.size(),          // riders still waiting in the queue
                    service.driverCount(),          // uses the lock, so it's safe
                    service.averageDistance());
        }, 2, 3, TimeUnit.SECONDS);                 // first after 2 s, then every 3 s
        Thread.sleep(seconds * 1000L);

        monitor.shutdownNow();
        pool.shutdownNow();

        boolean finished = pool.awaitTermination(5, TimeUnit.SECONDS);
        if (finished) {
            System.out.printf("all stopped%n");
        } else {
            System.out.printf("still running%n");
        }

        System.out.printf("taken=%d sum=%d%n",
                service.taken.get(),   service.matches.get() + service.rejectedTimeout.get() + service.rejectedEmpty.get());
    }
}
