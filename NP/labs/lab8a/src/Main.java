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

    // TODO: shared state (allTickets + ReentrantReadWriteLock, BlockingQueue, salesLock, sold tickets, counters)

    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        int K = sc.nextInt(), T = sc.nextInt(), C = sc.nextInt();
        // TODO: read tickets and customers
        List<Ticket> tickets = new ArrayList<>();
        for (int i = 0; i < T; i++) {
            tickets.add(new Ticket(sc.nextInt(), sc.nextInt()));
        }

        List<Customer> customers = new ArrayList<>();
        for (int i = 0; i < C; i++) {
            customers.add(new Customer(sc.nextInt(), sc.nextInt()));
        }
        // TODO: 4 generator threads, join()
        List<Thread> threads = new ArrayList<>();
        List<Ticket> allTickets = new ArrayList<>();
        BlockingQueue<Customer> customersQueue = new LinkedBlockingQueue<>();
        ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
        for (int k = 0; k < 2; k++) {
            int first = k;
            threads.add(new Thread(() -> {
                for (int i = first; i < tickets.size(); i += 2) {
                    lock.writeLock().lock();
                    try {
                        allTickets.add(tickets.get(i));
                    } finally {
                        lock.writeLock().unlock();
                    }
                }
            }));
            threads.add(new Thread(() -> {
                for (int i = first; i < customers.size(); i += 2) {
                    customersQueue.offer(customers.get(i));
                }
            }));
        }
        for (Thread thread : threads) {
            thread.start();
        }
        for (Thread thread : threads) {
            thread.join();
        }
        // TODO: ExecutorService with 3 cashiers
        ExecutorService executor = Executors.newFixedThreadPool(3);
        ReentrantLock salesLock = new ReentrantLock();
        AtomicInteger handled = new AtomicInteger();
        AtomicInteger rejected = new AtomicInteger();
        AtomicInteger timeouts = new AtomicInteger();

        for (int i = 0; i < 3; i++) {
            executor.submit(() -> {
                Customer c = customersQueue.poll();
                while (c != null) {
                    try {
                        if (!salesLock.tryLock(2, TimeUnit.SECONDS)) {
                            timeouts.incrementAndGet();
                            rejected.incrementAndGet();
                        } else {
                            lock.readLock().lock();
                            try {
                                Ticket best = null;
                                for (Ticket ticket : allTickets) {
                                    if (!ticket.sold && ticket.category == c.category
                                            && (best == null || ticket.id < best.id)) {
                                        best = ticket;
                                    }
                                }
                                if (best == null) rejected.incrementAndGet();
                                else best.sold = true;
                            } finally {
                                lock.readLock().unlock();
                                salesLock.unlock();
                            }
                        }
                        handled.incrementAndGet();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                    c = customersQueue.poll();
                }
            });
        }
        executor.shutdown();
        executor.awaitTermination(1, TimeUnit.MINUTES);
        // TODO: print the result
        int differentSold = 0;
        for (int i = 1; i <= K; i++) {
            int sold = 0;
            int free = 0;
            for (Ticket ticket : allTickets) {
                if (ticket.category == i) {
                    if (ticket.sold) sold++;
                    else free++;
                }
            }
            int wanted = 0;
            for (Customer customer : customers) {
                if (customer.category == i) wanted++;
            }
            differentSold += sold;
            System.out.printf("CATEGORY %d SOLD %d REJECTED %d FREE %d%n", i, sold, wanted - sold, free);
        }
        int sales = handled.get() - rejected.get();
        System.out.printf("HANDLED %d%n", handled.get());
        System.out.printf("SOLD %d%n", sales);
        System.out.printf("REJECTED %d%n", rejected.get());
        System.out.printf("TIMEOUTS %d%n", timeouts.get());
        System.out.printf("DOUBLE_SOLD %d%n", sales - differentSold);
    }
}