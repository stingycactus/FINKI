# Lab 8 B (mock): Concert ticket sale, part B

> This is a **guess** at the real part B, not the real text. [How I guessed it](#how-i-guessed-this) is at the bottom.

The text below is written like the real lab. If a sentence makes no sense, each part is explained in plain words with an example under [Explained](#explained).

---

## The task

In this part you will extend the ticket sale from Part A. The ticket office now works live: the cashiers are open while the customers are still coming, every category has a price, and sold tickets can be returned.

**Important:** Continue working on your Part A solution.

1. **The register.** Every category has a price. The given class `CashRegister` stores how much money each category earned, but it is not thread-safe. Protect it with a `ReentrantReadWriteLock` and implement `get` and `total`.
2. **One customer.** The sale works as in Part A, with two additions. A customer who finds no free ticket is not rejected right away, but is put on the waiting list of the category. When a customer gets a ticket, the price of the category is added to the register.
3. **One cashier.** A cashier takes customers from the queue with `take()`, serves them one by one and counts them, until it is interrupted.
4. **The sale.** Submit 3 cashiers **before** any customer is in the queue, then put the customers in it. When all customers are handled, stop the cashiers with `shutdownNow()` and check with `awaitTermination` that they stopped within 1 second.
5. **One returned ticket.** While holding `salesLock`: if the ticket does not exist or is not sold, the return is invalid. Otherwise the first customer on the waiting list of its category gets the ticket. If nobody is waiting, the ticket is free again and its price is taken out of the register.
6. **All returned tickets.** After the sale, 2 threads process the returned tickets (thread k handles positions k, k+2, k+4, …).
7. **Ranking.** For each category, one `Callable` on an `ExecutorService` counts the sold tickets and reads the money. The categories are printed by money, highest first. With the same money, the smaller category is first.

### Input

```
K T C R
K prices                      (of category 1, 2, …, K)
T lines:  ticketId category
C lines:  customerId category
R lines:  ticketId            (a returned ticket, every id at most once)
```

### Output

```
CATEGORY c SOLD s REJECTED r FREE f        (one line for each category 1..K)
HANDLED h
SOLD s
REJECTED r
TIMEOUTS t
DOUBLE_SOLD d
STOPPED true
RETURNED x RESOLD y INVALID z
REVENUE m
1. CATEGORY c REVENUE m SOLD s             (the ranking, one line for each category)
```

`REJECTED` are the customers who are still on a waiting list at the end. In the total, the timeouts are added too. `RETURNED` are the valid returns, and `RESOLD` are those that went to a waiting customer.

### Example

This is the Part A example with prices 500 and 300, and 3 returned tickets: 1, 3 and 9.

```
2 3 4 3
500 300
1 1
2 1
3 2
10 1
11 1
12 1
13 2
1
3
9
```

```
CATEGORY 1 SOLD 2 REJECTED 0 FREE 0
CATEGORY 2 SOLD 0 REJECTED 0 FREE 1
HANDLED 4
SOLD 2
REJECTED 0
TIMEOUTS 0
DOUBLE_SOLD 0
STOPPED true
RETURNED 2 RESOLD 1 INVALID 1
REVENUE 1000
1. CATEGORY 1 REVENUE 1000 SOLD 2
2. CATEGORY 2 REVENUE 0 SOLD 0
```

What happened:

| Moment | Category 1 (500) | Category 2 (300) | Money |
|---|---|---|---|
| after the sale | tickets 1 and 2 sold, 1 customer waits | ticket 3 sold | 1300 |
| ticket 1 comes back | the waiting customer gets it | | 1300 |
| ticket 3 comes back | | nobody waits, so it's free again | 1000 |
| ticket 9 comes back | doesn't exist, invalid | | 1000 |

---

## How to work

`src/Main.java` has the steps **in the same order as above**, each in one place, marked `STEP 1` to `STEP 7`. Do them from top to bottom. The method `run` is given: it reads the input and calls the steps in order, so read it first to see how they connect. Everything under "GIVEN HELPERS" is finished.

Run `main`. It compares your output with the expected one and shows only the wrong lines. The first test is completely right only when all steps are done (`CashRegister` has its own check).

---

## Explained

### Step 1. The register

**In plain words:** several cashiers can add money at the same moment. A `TreeMap` breaks when that happens, so every method that touches the map needs the lock. `add` changes the map: **write** lock. `get` and `total` only look: **read** lock. It's the same as your `GradeBook`.

Example, a scoreboard that many threads use:

```java
class ScoreBoard {
    private final Map<String, Integer> points = new TreeMap<>();
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    public void add(String team, int amount) {
        lock.writeLock().lock();                       // changes the map
        try {
            points.merge(team, amount, Integer::sum);
        } finally {
            lock.writeLock().unlock();
        }
    }

    public int get(String team) {
        lock.readLock().lock();                        // only reads
        try {
            return points.getOrDefault(team, 0);
        } finally {
            lock.readLock().unlock();
        }
    }
}
```

### Step 2. One customer

`serve` is your Part A code. Only two things are missing:

- **no free ticket:** the customer joins the line of the category. `waiting` is a map: category → queue of customers.
- **got a ticket:** add `prices[c.category]` to the register.

Example, people who wait for a book:

```java
Map<String, Queue<String>> waiting = new HashMap<>();

// join the line (the first one creates it)
waiting.computeIfAbsent("Dune", k -> new LinkedList<>()).add("Ana");
waiting.computeIfAbsent("Dune", k -> new LinkedList<>()).add("Marko");

// who is next?
Queue<String> line = waiting.get("Dune");     // null if nobody ever waited for this book
if (line != null && !line.isEmpty()) {
    String next = line.poll();                // Ana, and she leaves the line
}
```

A normal `HashMap` is enough, because you only touch it while holding `salesLock`.

### Step 3. One cashier

**In plain words:** in Part A the queue was full before the cashiers started, so an empty queue meant "done" and `poll()` was right. Now the cashiers start first, so an empty queue only means "nobody is here **yet**". `take()` waits for the next customer. The cashier never finishes by itself: it is stopped from outside, in step 4.

Example, 2 bakers who bake orders:

```java
BlockingQueue<String> orders = new LinkedBlockingQueue<>();
AtomicInteger baked = new AtomicInteger();

ExecutorService bakers = Executors.newFixedThreadPool(2);
for (int i = 0; i < 2; i++) {
    bakers.submit(() -> {
        try {                                  // try AROUND the while
            while (true) {
                String order = orders.take();  // waits if there are no orders
                System.out.printf("baking %s%n", order);
                baked.incrementAndGet();       // last: now it's completely done
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    });
}
```

### Step 4. The sale

1. start the cashiers
2. let the customers come (`putCustomers`)
3. wait until everybody is handled
4. `shutdownNow()`, which interrupts `take()` and ends the loop

The bakery again:

```java
orders.put("bread");
orders.put("pizza");
orders.put("cake");

while (baked.get() < 3) {
    Thread.sleep(10);
}
bakers.shutdownNow();
boolean stopped = bakers.awaitTermination(1, TimeUnit.SECONDS);   // true
```

### Step 5. One returned ticket

`processReturn` gets one ticket id. There are 3 cases:

| Case | What changes |
|---|---|
| no such ticket, or it isn't sold | `invalid` +1, stop here |
| somebody waits for this category | `returned` +1, `resold` +1, that customer leaves the line. The ticket **stays sold** and the money stays the same. |
| nobody waits | `returned` +1, `ticket.sold = false`, `sold` -1, `register.add(category, -price)` |

To take the next person from a line, see the book example in step 2.

### Step 6. All returned tickets

The same "k, k+2, k+4" loop as in Part A (look at `addTickets`), only with `processReturn(returns.get(i))` inside. Start both threads, then join both.

### Step 7. Ranking

**In plain words:** one small job per category. Each job returns a `CategoryResult`. Collect them, sort them, return the list. It's the same as "one `Callable` per laboratory" from Lab 7, with a sort at the end.

Example, the warmest cities first (`CityTemp` has a city and a temperature):

```java
ExecutorService pool = Executors.newFixedThreadPool(3);
List<Future<CityTemp>> futures = new ArrayList<>();
for (String city : cities) {
    futures.add(pool.submit(() -> new CityTemp(city, measure(city))));
}

List<CityTemp> results = new ArrayList<>();
for (Future<CityTemp> future : futures) {
    results.add(future.get());
}
pool.shutdown();       // these jobs end by themselves, so shutdown is enough

results.sort(Comparator.comparing(CityTemp::getTemp, Comparator.reverseOrder())
        .thenComparing(CityTemp::getCity));
```

If you loop with `for (int c = 1; c <= K; c++)`, the lambda can't use `c` because it changes. Copy it first: `int category = c;`.

---

## If something goes wrong

| You see | Usually means |
|---|---|
| `STUCK` with `main program` at your `while (handled…)` line | a cashier died or stopped early. `submit` hides exceptions, so change it to `execute` for one run and the error appears. |
| `STUCK` at a `lock()` line | some path doesn't unlock. Check that `unlock()` is in `finally`. |
| `STOPPED false` | `shutdown()` instead of `shutdownNow()`, or the `try` is inside the `while` |
| `REVENUE` is wrong but `SOLD` is right | the price isn't added in step 2, or isn't taken back in step 5 |

---

## How I guessed this

What part B did with part A so far (I don't have the real text of 1 B, and 5 B and 7 B are from your memory):

| Lab | Part B |
|---|---|
| 2 | same interface, new methods: `and` stops at the first error, `allOf` collects all |
| 3 | new data on a product (ratings, a longer input line), top n, report per category, filter |
| 4 | free slots, first fit, report per room, filter |
| 5 | remove or move a product and keep everything consistent, followers, top n hashtags |
| 6 | revenue per restaurant and category, best order per restaurant, a generic top n |
| 7 | a given class to make thread-safe with a lock, one `Callable` per laboratory, best student per task |

Lab 8 A is a smaller version of the last task of aud 8 (the taxi company). It left out some things: dispatchers that work while riders keep coming, a total that is added up (the average distance), stopping everything at the end, and a monitor.

| In this mock | Why | How likely |
|---|---|---|
| Report or ranking per category | labs 3, 4, 6 and 7 had a result per group, labs 3, 5 and 6 a top n | very likely |
| Prices and revenue | new data like in lab 3, a total like in aud 8 | likely |
| Thread-safe class | lab 7 B | likely |
| Live cashiers with `take()` | aud 8, left out of 8 A | likely |
| Returned tickets | undo and move like in lab 5 B | maybe |

Other things it could ask, which you already did in `prepExercise8`:

| Possible twist | Where you did it |
|---|---|
| a monitor that prints every 100 ms | `GradingServer.process`, step 2 (the monitor) |
| reservations that expire if they aren't paid | `ResultCache` (expiry and cleaner) |
| at most N customers inside at once | `LimitedRunner` (`Semaphore`) |
| one lock per category instead of one `salesLock` | new: `Map<Integer, ReentrantLock>`, then `locks.get(c.category).tryLock(…)` |
