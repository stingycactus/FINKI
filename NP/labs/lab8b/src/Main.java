import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.concurrent.locks.*;
import java.util.stream.Collectors;

public class Main {
    public static void main(String[] args) throws Exception {
        Tests.runAll();
        // Like on the real lab, with the input from the keyboard:
        // new TicketSale().run(new Scanner(System.in));
    }
}

// GIVEN (Part A)
class Ticket {
    final int id, category;
    boolean sold = false;

    Ticket(int id, int category) {
        this.id = id;
        this.category = category;
    }
}

// GIVEN (Part A)
class Customer {
    final int id, category;

    Customer(int id, int category) {
        this.id = id;
        this.category = category;
    }
}

// ==================== STEP 1. CashRegister ====================

// GIVEN, but not thread-safe yet. Remembers how much money every category earned.
class CashRegister {
    private final Map<Integer, Integer> money = new TreeMap<>();   // category -> denars
    // TODO STEP 1: add a ReentrantReadWriteLock field
    ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    public void add(int category, int amount) {
        // TODO STEP 1: run the line below while holding the WRITE lock. unlock() goes in finally.
        lock.writeLock().lock();
        try {
            money.merge(category, amount, Integer::sum);
        } finally {
            lock.writeLock().unlock();
        }
    }

    public int get(int category) {
        // TODO STEP 1: return the money of this category, or 0 if it has none. Under the READ lock.
        lock.readLock().lock();
        try {
            return money.getOrDefault(category, 0);
        } finally {
            lock.readLock().unlock();
        }
    }

    public int total() {
        // TODO STEP 1: return the sum of the money of all categories. Under the READ lock.
        lock.readLock().lock();
        try {
            return money.values().stream().mapToInt(Integer::intValue).sum();
        } finally {
            lock.readLock().unlock();
        }
    }
}

// ==================== STEPS 2 to 7 ====================

// This is your Part A code cut into methods, with the shared variables as fields.
class TicketSale {
    // Part A
    private final List<Ticket> allTickets = new ArrayList<>();
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();   // for allTickets
    private final BlockingQueue<Customer> customersQueue = new LinkedBlockingQueue<>();
    private final ReentrantLock salesLock = new ReentrantLock();
    private final AtomicInteger handled = new AtomicInteger();
    private final AtomicInteger sold = new AtomicInteger();
    private final AtomicInteger timeouts = new AtomicInteger();

    // New in Part B
    private int K;                         // number of categories
    private int[] prices;                  // prices[2] is the price of category 2 (prices[0] is not used)
    private final CashRegister register = new CashRegister();
    private boolean stopped = false;       // did all cashiers stop?
    // category -> the customers who wait for a ticket. Use it only while holding salesLock.
    private final Map<Integer, Queue<Customer>> waiting = new HashMap<>();
    private final AtomicInteger returned = new AtomicInteger();
    private final AtomicInteger resold = new AtomicInteger();
    private final AtomicInteger invalid = new AtomicInteger();

    // GIVEN: the whole program. It only calls the steps in order.
    public void run(Scanner sc) throws Exception {
        // GIVEN: reads the input
        K = sc.nextInt();
        int T = sc.nextInt();
        int C = sc.nextInt();
        int R = sc.nextInt();
        prices = new int[K + 1];
        for (int c = 1; c <= K; c++) {
            prices[c] = sc.nextInt();
        }
        List<Ticket> tickets = new ArrayList<>();
        for (int i = 0; i < T; i++) {
            tickets.add(new Ticket(sc.nextInt(), sc.nextInt()));
        }
        List<Customer> customers = new ArrayList<>();
        for (int i = 0; i < C; i++) {
            customers.add(new Customer(sc.nextInt(), sc.nextInt()));
        }
        List<Integer> returns = new ArrayList<>();
        for (int i = 0; i < R; i++) {
            returns.add(sc.nextInt());
        }

        // GIVEN (Part A): 2 threads fill allTickets, join
        addTickets(tickets);

        // STEP 4: the sale
        openOffice(customers);

        // STEP 6: the returned tickets
        returnTickets(returns);

        // GIVEN: prints the result
        printResult();
        int rank = 1;
        for (CategoryResult result : ranking()) {      // STEP 7
            System.out.printf("%d. %s%n", rank, result);
            rank++;
        }
    }

    // ==================== STEP 2. One customer ====================

    // Serves ONE customer. This is your Part A code.
    // TODO STEP 2: finish it, 2 things are missing:
    //   a) no free ticket: add c at the end of the waiting list of its category
    //   b) the customer got a ticket: add the price of the category to the register.
    //      Do it after salesLock is unlocked, so the next cashier doesn't wait for the payment.
    private void serve(Customer c) throws InterruptedException {
        if (!salesLock.tryLock(2, TimeUnit.SECONDS)) {
            timeouts.incrementAndGet();
            return;
        }
        Ticket best;
        try {
            best = findFree(c.category);
            if (best == null) {
                // STEP 2 a)
                waiting.computeIfAbsent(c.category, k -> new LinkedList<>()).add(c);
            } else {
                best.sold = true;
                sold.incrementAndGet();
            }
        } finally {
            salesLock.unlock();
        }
        // STEP 2 b)
        if (best != null) {
            register.add(c.category, prices[c.category]);
        }
    }

    // ==================== STEP 3. One cashier ====================

    // The work of ONE cashier.
    private void cashier() {
        // TODO STEP 3: repeat forever:
        // InterruptedException means "stop": put the try AROUND the while.
        try {
            while (true) {
                // 1. take() the next customer from customersQueue (waits if the queue is empty)
                Customer c = customersQueue.take();
                // 2. serve(c)
                serve(c);
                // 3. handled +1 (last, so that "handled" means completely done)
                handled.incrementAndGet();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // ==================== STEP 4. Open the office ====================

    private void openOffice(List<Customer> customers) throws InterruptedException {
        // TODO STEP 4:
        // 1. Create a pool with 3 threads and submit 3 cashiers. The queue is still empty here!
        ExecutorService pool = Executors.newFixedThreadPool(3);
        for (int i = 0; i < 3; i++) {
            pool.submit(this::cashier);
        }
        // 2. Call putCustomers(customers) (given below).
        putCustomers(customers);
        // 3. Wait until handled is equal to the number of customers: while (...) Thread.sleep(10);
        while (handled.get() != customers.size()) Thread.sleep(10);
        // 4. shutdownNow() the pool, and set stopped to what awaitTermination(1, TimeUnit.SECONDS) returns.
        pool.shutdownNow();
        stopped = pool.awaitTermination(1, TimeUnit.SECONDS);
    }

    // ==================== STEP 5. One returned ticket ====================

    // Processes ONE returned ticket.
// Processes ONE returned ticket.
    private void processReturn(int ticketId) {
        // TODO STEP 5: do all of this while holding salesLock (plain lock(), unlock in finally):
        salesLock.lock();
        try {
            // 1. Find the ticket with this id in allTickets.
            Ticket ticket = allTickets.stream().filter(t -> t.id == ticketId).findFirst().orElse(null);
            //    There is no such ticket, or it isn't sold: invalid +1, and nothing else happens.
            if (ticket == null || !ticket.sold) {
                invalid.incrementAndGet();
                return;
            }
            // 2. returned +1.
            returned.incrementAndGet();
            // 3. Somebody waits for its category: poll() the first customer from the waiting list.
            //    The ticket stays sold, because that customer has it now. resold +1.
            Queue<Customer> line = waiting.get(ticket.category);
            if (line != null && !line.isEmpty()) {
                line.poll();
                resold.incrementAndGet();
            } else {
                // 4. Nobody waits: the ticket is free again (sold = false), the counter sold -1,
                //    and the money goes back: register.add(category, -price).
                ticket.sold = false;
                sold.decrementAndGet();
                register.add(ticket.category, -prices[ticket.category]);
            }
        } finally {
            salesLock.unlock();
        }
    }
    // ==================== STEP 6. All returned tickets ====================

    private void returnTickets(List<Integer> returns) throws InterruptedException {
        // TODO STEP 6: start 2 threads. Thread k (k = 0 or 1) calls processReturn for the ticket ids at
        // positions k, k+2, k+4, ... of the list returns. Join them.
        List<Thread> threads = new ArrayList<>();
        for (int k = 0; k < 2; k++) {
            int first = k;                       // 0 or 1; the lambda needs a variable that doesn't change
            Thread t = new Thread(() -> {
                for (int j = first; j < returns.size(); j += 2) {
                    processReturn(returns.get(j));
                }
            });
            t.start();
            threads.add(t);
        }
        for (Thread thread : threads) {
            thread.join();
        }
    }

    // ==================== STEP 7. The ranking ====================

    // One result per category, the category with the most money first.
    private List<CategoryResult> ranking() throws InterruptedException, ExecutionException {
        // TODO STEP 7:
        ExecutorService pool = Executors.newFixedThreadPool(3);
        List<Future<CategoryResult>> futures = new ArrayList<>();
        // 1. One Callable<CategoryResult> per category (1..K), started with submit on a pool with 3 threads.
        //    It counts the sold tickets of its category and returns
        //    new CategoryResult(category, count, register.get(category)).
        for (int i = 1; i <= K; i++) {
            int category = i;
            futures.add(pool.submit(() -> {
                int count = 0;
                for (Ticket ticket : allTickets) {
                    if (ticket.category == category && ticket.sold) {
                        count++;
                    }
                }
                return new CategoryResult(category, count, register.get(category));
            }));

        }
        // 2. Keep the Futures in a list, then get() them all. Shut the pool down.
        List<CategoryResult> result = new ArrayList<>();
        for (Future<CategoryResult> future : futures) {
            result.add(future.get());
        }
        pool.shutdown();
        // 3. Sort the results: most money first, same money -> smaller category first. Return them.
        return result
                .stream()
                .sorted(Comparator.comparing(CategoryResult::getMoney, Comparator.reverseOrder())
                        .thenComparing(CategoryResult::getCategory))
                .collect(Collectors.toList());
    }

    // #################### GIVEN HELPERS (nothing to do below) ####################

    // GIVEN (Part A)
    private void addTickets(List<Ticket> tickets) throws InterruptedException {
        List<Thread> threads = new ArrayList<>();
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
        }
        for (Thread thread : threads) {
            thread.start();
        }
        for (Thread thread : threads) {
            thread.join();
        }
    }

    // GIVEN (Part A): 2 threads put the customers into the queue, join
    private void putCustomers(List<Customer> customers) throws InterruptedException {
        List<Thread> threads = new ArrayList<>();
        for (int k = 0; k < 2; k++) {
            int first = k;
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
    }

    // GIVEN (Part A): the free ticket with the smallest id in the category, or null.
    private Ticket findFree(int category) {
        lock.readLock().lock();
        try {
            Ticket best = null;
            for (Ticket ticket : allTickets) {
                if (!ticket.sold && ticket.category == category
                        && (best == null || ticket.id < best.id)) {
                    best = ticket;
                }
            }
            return best;
        } finally {
            lock.readLock().unlock();
        }
    }

    // GIVEN: prints everything except the ranking
    private void printResult() {
        int markedAsSold = 0;
        int stillWaiting = 0;
        for (int c = 1; c <= K; c++) {
            int soldHere = 0;
            int freeHere = 0;
            for (Ticket ticket : allTickets) {
                if (ticket.category == c) {
                    if (ticket.sold) soldHere++;
                    else freeHere++;
                }
            }
            int waitingHere = waiting.containsKey(c) ? waiting.get(c).size() : 0;
            markedAsSold += soldHere;
            stillWaiting += waitingHere;
            System.out.printf("CATEGORY %d SOLD %d REJECTED %d FREE %d%n", c, soldHere, waitingHere, freeHere);
        }
        System.out.printf("HANDLED %d%n", handled.get());
        System.out.printf("SOLD %d%n", sold.get());
        System.out.printf("REJECTED %d%n", stillWaiting + timeouts.get());
        System.out.printf("TIMEOUTS %d%n", timeouts.get());
        System.out.printf("DOUBLE_SOLD %d%n", sold.get() - markedAsSold);
        System.out.printf("STOPPED %b%n", stopped);
        System.out.printf("RETURNED %d RESOLD %d INVALID %d%n", returned.get(), resold.get(), invalid.get());
        System.out.printf("REVENUE %d%n", register.total());
    }
}

// GIVEN. One line of the ranking.
class CategoryResult {
    private final int category;
    private final int sold;
    private final int money;

    CategoryResult(int category, int sold, int money) {
        this.category = category;
        this.sold = sold;
        this.money = money;
    }

    int getCategory() {
        return category;
    }

    int getSold() {
        return sold;
    }

    int getMoney() {
        return money;
    }

    @Override
    public String toString() {
        return String.format("CATEGORY %d REVENUE %d SOLD %d", category, money, sold);
    }
}

// #################### TESTS (GIVEN, you don't need to read this) ####################

class Tests {
    private static final long LIMIT_MS = 10_000;
    private static final PrintStream SCREEN = System.out;
    private static boolean leftovers = false;
    private static boolean allRight = true;

    static void runAll() throws Exception {
        testRegister();

        test("Test 1 (the example)",
                lines("2 3 4 3", "500 300", "1 1", "2 1", "3 2", "10 1", "11 1", "12 1", "13 2", "1", "3", "9"),
                lines("CATEGORY 1 SOLD 2 REJECTED 0 FREE 0", "CATEGORY 2 SOLD 0 REJECTED 0 FREE 1",
                        "HANDLED 4", "SOLD 2",
                        "REJECTED 0", "TIMEOUTS 0",
                        "DOUBLE_SOLD 0", "STOPPED true",
                        "RETURNED 2 RESOLD 1 INVALID 1", "REVENUE 1000",
                        "1. CATEGORY 1 REVENUE 1000 SOLD 2", "2. CATEGORY 2 REVENUE 0 SOLD 0"));

        test("Test 2 (nobody returns a ticket)",
                lines("4 6 7 0", "200 600 400 100", "5 1", "1 1", "3 1", "2 2", "8 3", "4 3",
                        "20 1", "21 1", "22 1", "23 2", "24 2", "25 2", "26 4"),
                lines("CATEGORY 1 SOLD 3 REJECTED 0 FREE 0", "CATEGORY 2 SOLD 1 REJECTED 2 FREE 0",
                        "CATEGORY 3 SOLD 0 REJECTED 0 FREE 2", "CATEGORY 4 SOLD 0 REJECTED 1 FREE 0",
                        "HANDLED 7", "SOLD 4",
                        "REJECTED 3", "TIMEOUTS 0",
                        "DOUBLE_SOLD 0", "STOPPED true",
                        "RETURNED 0 RESOLD 0 INVALID 0", "REVENUE 1200",
                        "1. CATEGORY 1 REVENUE 600 SOLD 3", "2. CATEGORY 2 REVENUE 600 SOLD 1",
                        "3. CATEGORY 3 REVENUE 0 SOLD 0", "4. CATEGORY 4 REVENUE 0 SOLD 0"));

        test("Test 3 (many returned tickets)",
                lines("3 8 9 7", "100 250 1000", "1 1", "2 1", "3 1", "4 1", "5 2", "6 2", "7 3", "8 3",
                        "30 1", "31 1", "32 1", "33 1", "34 1", "35 1", "36 2", "37 3", "38 3",
                        "1", "2", "3", "5", "6", "7", "77"),
                lines("CATEGORY 1 SOLD 3 REJECTED 0 FREE 1", "CATEGORY 2 SOLD 0 REJECTED 0 FREE 2",
                        "CATEGORY 3 SOLD 1 REJECTED 0 FREE 1", "HANDLED 9",
                        "SOLD 4", "REJECTED 0",
                        "TIMEOUTS 0", "DOUBLE_SOLD 0",
                        "STOPPED true", "RETURNED 5 RESOLD 2 INVALID 2",
                        "REVENUE 1300", "1. CATEGORY 3 REVENUE 1000 SOLD 1",
                        "2. CATEGORY 1 REVENUE 300 SOLD 3", "3. CATEGORY 2 REVENUE 0 SOLD 0"));

        for (int i = 1; i <= 5; i++) {
            test("Test 4 (3000 customers), run " + i, bigInput(),
                    lines("CATEGORY 1 SOLD 400 REJECTED 280 FREE 0", "CATEGORY 2 SOLD 400 REJECTED 276 FREE 0",
                            "CATEGORY 3 SOLD 400 REJECTED 276 FREE 0", "CATEGORY 4 SOLD 248 REJECTED 0 FREE 152",
                            "CATEGORY 5 SOLD 0 REJECTED 0 FREE 400", "HANDLED 3000",
                            "SOLD 1448", "REJECTED 832",
                            "TIMEOUTS 0", "DOUBLE_SOLD 0",
                            "STOPPED true", "RETURNED 720 RESOLD 568 INVALID 180",
                            "REVENUE 429600", "1. CATEGORY 4 REVENUE 173600 SOLD 248",
                            "2. CATEGORY 2 REVENUE 160000 SOLD 400", "3. CATEGORY 1 REVENUE 60000 SOLD 400",
                            "4. CATEGORY 3 REVENUE 36000 SOLD 400", "5. CATEGORY 5 REVENUE 0 SOLD 0"));
        }
        if (!allRight) SCREEN.printf("The next tests run when this one is OK.%n");
        if (leftovers) System.exit(1);     // otherwise the program would never end
    }

    private static void testRegister() throws Exception {
        CashRegister register = new CashRegister();
        List<Thread> threads = new ArrayList<>();
        AtomicInteger errors = new AtomicInteger();
        for (int t = 0; t < 4; t++) {
            Thread thread = new Thread(() -> {
                for (int i = 0; i < 30_000; i++) {
                    try {
                        register.add(1 + i % 3, 1);
                    } catch (RuntimeException e) {
                        errors.incrementAndGet();
                    }
                }
            });
            thread.setDaemon(true);
            threads.add(thread);
        }
        for (Thread thread : threads) thread.start();
        for (Thread thread : threads) thread.join(LIMIT_MS);
        String expected = "total=120000 category 1=40000 category 9=0";
        String yours = String.format("total=%d category 1=%d category 9=%d",
                register.total(), register.get(1), register.get(9));
        if (yours.equals(expected) && errors.get() == 0) {
            SCREEN.printf("OK     CashRegister%n");
        } else {
            SCREEN.printf("WRONG  CashRegister (4 threads add at the same time)%n");
            SCREEN.printf("         expected: %s%n         yours:    %s%n", expected, yours);
        }
    }

    private static String bigInput() {
        StringBuilder sb = new StringBuilder("5 2000 3000 900\n150 400 90 700 300\n");
        for (int i = 0; i < 2000; i++) {
            sb.append(i * 7 % 2000 + 1).append(' ').append(i % 5 + 1).append('\n');
        }
        for (int i = 0; i < 3000; i++) {
            sb.append(5000 + i).append(' ').append(i % 14 / 4 + 1).append('\n');
        }
        for (int i = 0; i < 900; i++) {
            sb.append(i * 2 + 1).append('\n');
        }
        return sb.toString();
    }

    private static String lines(String... lines) {
        return String.join("\n", lines);
    }

    private static void test(String title, String input, String expected) throws Exception {
        if (!allRight) return;     // one wrong test at a time
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        Set<Thread> before = Thread.getAllStackTraces().keySet();
        Throwable[] error = new Throwable[1];
        Thread runner = new Thread(() -> {
            try {
                new TicketSale().run(new Scanner(input));
            } catch (Throwable e) {
                error[0] = e;
            }
        }, "main program");
        System.setOut(new PrintStream(buffer, true));
        runner.start();
        runner.join(LIMIT_MS);
        System.setOut(SCREEN);

        if (runner.isAlive()) {
            SCREEN.printf("STUCK  %s: not finished after %d s. Threads that are still waiting:%n", title, LIMIT_MS / 1000);
            for (Thread t : newThreads(before)) {
                SCREEN.printf("         %s at %s%n", t.getName(), whereInYourCode(t));
            }
            SCREEN.printf("       Can't see why? submit() hides exceptions. Use execute() instead and run again.%n");
            System.exit(1);
        }

        List<String> yours = new ArrayList<>();
        for (String line : buffer.toString().split("\\R")) {
            if (line.matches("(\\d+\\. )?(CATEGORY|HANDLED|SOLD|REJECTED|TIMEOUTS|DOUBLE_SOLD|STOPPED|RETURNED|REVENUE) .*")) {
                yours.add(line);
            } else if (!line.isEmpty()) {
                SCREEN.printf("       %s%n", line);     // your own prints
            }
        }
        compare(title, Arrays.asList(expected.split("\n")), yours);
        if (error[0] != null) {
            SCREEN.printf("         stopped by an exception:%n");
            error[0].printStackTrace(SCREEN);
        }
        long deadline = System.currentTimeMillis() + 500;
        while (!newThreads(before).isEmpty() && System.currentTimeMillis() < deadline) {
            Thread.sleep(10);
        }
        for (Thread t : newThreads(before)) {
            SCREEN.printf("         %s is still running. Did you shut its pool down?%n", t.getName());
            leftovers = true;
        }
    }

    private static void compare(String title, List<String> expected, List<String> yours) {
        if (yours.equals(expected)) {
            SCREEN.printf("OK     %s%n", title);
            return;
        }
        int size = Math.max(expected.size(), yours.size());
        List<String> wrong = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            String e = i < expected.size() ? expected.get(i) : "(nothing)";
            String y = i < yours.size() ? yours.get(i) : "(nothing)";
            if (!e.equals(y)) {
                wrong.add(String.format("         expected: %s%n         yours:    %s%n", e, y));
            }
        }
        SCREEN.printf("WRONG  %s: %d of %d lines are right. The others:%n", title, size - wrong.size(), size);
        wrong.forEach(SCREEN::print);
        allRight = false;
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
