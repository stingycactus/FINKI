import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.concurrent.locks.*;

public class Main {
    static class Ticket {
        final int id, category;
        boolean sold = false;

        Ticket(int id, int category) {
            this.id = id;
            this.category = category;
        }
    }

    static class Customer {
        final int id, category;

        Customer(int id, int category) {
            this.id = id;
            this.category = category;
        }
    }

    public static void main(String[] args) throws Exception {
        // TODO 1: 20 tickets for each category, ids from one counter
        List<Ticket> allTickets = new ArrayList<>();
        int ticketId = 0;
        for (int category = 1; category <= 3; category++) {
            for (int i = 0; i < 20; i++) {
                allTickets.add(new Ticket(ticketId, category));
                ticketId++;
            }
        }

        // TODO 2: 2 threads that create customers for 15 seconds
        BlockingQueue<Customer> customersQueue = new LinkedBlockingQueue<>();
        AtomicInteger customerId = new AtomicInteger(); // both threads use it, so not a normal int
        Random random = new Random();
        List<Thread> threads = new ArrayList<>();
        for (int k = 0; k < 2; k++) {
            threads.add(new Thread(() -> {
                long start = System.currentTimeMillis();
                try {
                    while (System.currentTimeMillis() < start + 15000) {
                        int category = random.nextInt(3) + 1; // 1, 2 or 3
                        customersQueue.offer(new Customer(customerId.getAndIncrement(), category));
                        Thread.sleep(150 + random.nextInt(151)); // 150 to 300 ms
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }));
        }
        for (Thread thread : threads) {
            thread.start();
        }
        // no join() here: main would wait 15 seconds before it starts the cashiers

        // TODO 3: ExecutorService with 3 cashiers
        ExecutorService executor = Executors.newFixedThreadPool(3);
        ReentrantLock salesLock = new ReentrantLock();
        AtomicInteger handled = new AtomicInteger();
        AtomicInteger sold = new AtomicInteger();
        AtomicInteger rejected = new AtomicInteger();
        AtomicInteger timeouts = new AtomicInteger();

        for (int i = 0; i < 3; i++) {
            executor.submit(() -> {
                try {
                    while (true) {
                        Customer c = customersQueue.poll(500, TimeUnit.MILLISECONDS);
                        if (c == null) continue; // nobody came in 500 ms, try again

                        if (!salesLock.tryLock(2, TimeUnit.SECONDS)) {
                            timeouts.incrementAndGet();
                            rejected.incrementAndGet();
                        } else {
                            try {
                                Thread.sleep(50 + random.nextInt(101)); // 50 to 150 ms
                                Ticket best = null;
                                for (Ticket ticket : allTickets) {
                                    if (!ticket.sold && ticket.category == c.category
                                            && (best == null || ticket.id < best.id)) {
                                        best = ticket;
                                    }
                                }
                                if (best == null) {
                                    rejected.incrementAndGet();
                                } else {
                                    best.sold = true;
                                    sold.incrementAndGet();
                                }
                            } finally {
                                salesLock.unlock();
                            }
                        }
                        handled.incrementAndGet();
                    }
                } catch (InterruptedException e) {
                    // shutdownNow() from step 5 ends the while (true) here
                    Thread.currentThread().interrupt();
                }
            });
        }

        // TODO 4: print the statistics every 2 seconds
        ScheduledExecutorService printer = Executors.newScheduledThreadPool(1);
        printer.scheduleWithFixedDelay(() -> {
            System.out.printf("HANDLED %d SOLD %d REJECTED %d TIMEOUTS %d WAITING %d%n",
                    handled.get(), sold.get(), rejected.get(), timeouts.get(), customersQueue.size());
            salesLock.lock(); // the cashiers change ticket.sold, so nobody sells while we count
            try {
                for (int category = 1; category <= 3; category++) {
                    int free = 0;
                    for (Ticket ticket : allTickets) {
                        if (ticket.category == category && !ticket.sold) free++;
                    }
                    System.out.printf("CATEGORY %d SOLD %d FREE %d%n", category, 20 - free, free);
                }
            } finally {
                salesLock.unlock();
            }
        }, 2, 2, TimeUnit.SECONDS);

        // TODO 5: stop everything after 15 seconds
        for (Thread thread : threads) {
            thread.join(); // the 2 threads end by themselves after 15 seconds
        }
        executor.shutdownNow(); // not shutdown(), the cashiers are in a while (true)
        printer.shutdownNow();
        executor.awaitTermination(5, TimeUnit.SECONDS);
        printer.awaitTermination(5, TimeUnit.SECONDS);
    }
}
