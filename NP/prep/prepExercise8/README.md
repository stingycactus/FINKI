# Lab 8 (mock): AutoGrader, explained

*A practice guess at Lab 8, not the real text.*

Students in three lab rooms send solutions at the same time, and you build the server that grades them. You write it all in `src/AutoGraderTest.java`. `main` and the tests are already there.

**How to use this file.** Each part has: the idea, an example you can copy the shape from, what you have to write, and the expected output. The examples use different stories (a shop, a bakery, a parking lot), so you still have to adapt them.

**Working rhythm:** write one method, delete its placeholder `return`, run, compare. To run one part only, comment out the other `LabTest.run(...)` lines in `main`.

**Given to you**
- `Submission`: one sent solution. `getStudentId()`, `getTask()`, `getPoints()`, `isPassed()` (50 or more), `getKey()` (same only for the same solution sent again).
- `TestRunner`: a slow test server. `run(s)` sleeps, then returns `s.getPoints()`.
- `rooms`: a `Map<String, List<Submission>>` with `LAB117` (4 submissions), `LAB138` (3) and `LAB200` (1).

---

## The one question before any part: who shares what?

Threads are only a problem when **several of them touch the same data and at least one changes it**.

| Data | Safe without a lock? |
|---|---|
| a local variable inside a method or lambda | yes, every thread has its own |
| a list nobody changes while threads run | yes |
| `ArrayList`, `HashMap`, `TreeMap`, `int` that threads change | **no**, lock it |
| `ConcurrentHashMap`, `AtomicInteger`, `BlockingQueue` | yes, they protect themselves |

And two ways to run things:

```java
// Thread: no result. start() all of them first, then join() all of them.
Thread t = new Thread(() -> System.out.printf("working%n"));
t.start();
t.join();

// ExecutorService: a pool of threads. A lambda that returns something is a Callable.
ExecutorService pool = Executors.newFixedThreadPool(2);
Future<Integer> f = pool.submit(() -> 6 * 7);
System.out.printf("%d%n", f.get());   // 42, waits until it is ready
pool.shutdown();                      // forget this and the program never ends
```

---

# Part A

## 1. Reports (finished)

You wrote both: chunks with threads in `passedByStudent`, one task per room in `studentsWithPassByRoom`.

```
{221001=3, 221002=1, 221003=2}
{221001=3, 221002=1, 221003=2}
{LAB117=2, LAB138=2, LAB200=0}
```

## 2. GradeBook (finished)

**Idea.** A `ReadWriteLock` lets many threads read together, but a writer is alone. The map in a map is `student -> (task -> best points)`.

```java
Map<String, Map<String, Integer>> shop = new TreeMap<>();   // customer -> (product -> biggest order)
ReadWriteLock lock = new ReentrantReadWriteLock();

lock.writeLock().lock();            // changing
try {
    Map<String, Integer> products = shop.computeIfAbsent("ana", k -> new TreeMap<>());  // returns the inner map
    products.merge("milk", 2, Math::max);
    products.merge("milk", 1, Math::max);    // stays 2
    products.merge("bread", 3, Math::max);
} finally {
    lock.writeLock().unlock();
}

lock.readLock().lock();             // only reading
try {
    System.out.printf("%s%n", shop);        // {ana={bread=3, milk=2}}
} finally {
    lock.readLock().unlock();
}
```

```
{221001=155, 221002=110, 221003=145, 221004=30}
students=4000
```

## 3. GradingStats

**Idea.** Live counters that many graders update. No locks here: atomic classes for numbers, `ConcurrentHashMap` for the map.

`count++` is really three steps (read, add, write), so two threads can lose an update. `incrementAndGet()` does it in one step.

```java
AtomicInteger sold = new AtomicInteger();
AtomicLong money = new AtomicLong();
sold.incrementAndGet();             // +1
money.addAndGet(250);               // +250
System.out.printf("%d %d%n", sold.get(), money.get());   // 1 250
```

`compute` changes one key in one step. The lambda gets the key and the **old** value (`null` if there is none), and what you return is saved.

```java
ConcurrentHashMap<String, Integer> cheapest = new ConcurrentHashMap<>();   // product -> lowest price
for (int price : new int[]{80, 60, 90}) {
    cheapest.compute("milk", (product, old) -> {
        if (old == null) return price;      // first offer
        if (price < old) return price;      // better offer
        return old;                         // keep what we had
    });
}
System.out.printf("%s%n", new TreeMap<>(cheapest));   // {milk=60}
```

**You write:**
- `record(s)`: graded +1; passed +1 only if it passed; add the points of **every** submission; then `compute` on the task. More points wins, equal points: smaller student index.
- `getGraded()`, `getPassed()`, `getPoints()`: return the counters.
- `topPerTask()`: a sorted copy, `new TreeMap<>(top)`.

4 threads record the 8 submissions 1000 times each:
```
graded=32000 passed=24000 points=2080000
{T1=221001:95, T2=221002:70}
```

## 4. LimitedRunner

**Idea.** The test server can handle only `maxParallel` tests at once. A `Semaphore` is a box of permits: `acquire()` takes one (waits if the box is empty), `release()` puts it back.

A parking lot with 2 spaces and 4 cars:

```java
Semaphore spaces = new Semaphore(2);
AtomicInteger parked = new AtomicInteger();
AtomicInteger mostParked = new AtomicInteger();
ExecutorService pool = Executors.newFixedThreadPool(4);
for (int car = 1; car <= 4; car++) {
    pool.submit(() -> {
        try {
            spaces.acquire();                                  // wait for a space
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;                                            // no space taken, so no release
        }
        try {
            int now = parked.incrementAndGet();
            mostParked.accumulateAndGet(now, Math::max);       // remember the biggest
            try { Thread.sleep(100); } catch (InterruptedException e) { }
        } finally {
            parked.decrementAndGet();
            spaces.release();                                  // always give it back
        }
    });
}
pool.shutdown();
pool.awaitTermination(5, TimeUnit.SECONDS);
System.out.printf("most at once: %d%n", mostParked.get());     // 2
```

Not wanting to wait forever:

```java
Semaphore spaces = new Semaphore(0);                           // full
boolean got = spaces.tryAcquire(50, TimeUnit.MILLISECONDS);    // waits at most 50 ms
System.out.printf("%b%n", got);                                // false, and then don't release
```

**You write** (`LimitedRunner extends TestRunner`):
- constructor: create the semaphore.
- `runWithPermit(s)`: you already hold a permit. Count `inside` up, update `maxInside`, `return super.run(s)`, and in `finally` count down and release. `super.run(s)` means "the normal test from `TestRunner`".
- `run(s)`: acquire, then `return runWithPermit(s)`. It overrides `TestRunner.run`, so it can't say `throws`. That's why you catch `InterruptedException` here and return `-1`.
- `tryRun(s, waitMs)`: `tryAcquire`; no permit, return `-1`.
- `getMaxInside()`.

6 tests of 200 ms, 2 at a time, take 3 rounds:
```
max inside=2
6 runs took ~600 ms
tryRun while busy: -1
tryRun when free: 95
```

## 5. Judge

**Idea.** Three ways to get results from a pool.

`invokeAll`: hand over a whole list of jobs, wait for all, results in the same order.

```java
ExecutorService pool = Executors.newFixedThreadPool(2);
List<Callable<Integer>> jobs = new ArrayList<>();
for (int n : new int[]{3, 4, 5}) {
    jobs.add(() -> n * n);                      // nothing runs yet
}
List<Integer> squares = new ArrayList<>();
for (Future<Integer> f : pool.invokeAll(jobs)) {
    squares.add(f.get());
}
pool.shutdown();
System.out.printf("%s%n", squares);             // [9, 16, 25]
```

`get` with a timeout: don't wait for something that is too slow.

```java
ExecutorService pool = Executors.newFixedThreadPool(1);
Future<String> slow = pool.submit(() -> {
    Thread.sleep(2000);
    return "done";
});
try {
    System.out.printf("%s%n", slow.get(100, TimeUnit.MILLISECONDS));
} catch (TimeoutException e) {
    slow.cancel(true);                          // interrupts the job
    System.out.printf("too slow%n");            // this one prints
} finally {
    pool.shutdownNow();
}
```

`invokeAny`: only the first answer counts. It returns the value itself, not a `Future`.

```java
ExecutorService pool = Executors.newFixedThreadPool(2);
List<Callable<String>> couriers = new ArrayList<>();
couriers.add(() -> { Thread.sleep(300); return "slow courier"; });
couriers.add(() -> { Thread.sleep(50); return "fast courier"; });
String first = pool.invokeAny(couriers);
pool.shutdownNow();
System.out.printf("%s%n", first);               // fast courier
```

**You write:** `gradeAll` (`invokeAll`, each job is `runner.run(s)`), `gradeWithTimeout` (`-1` if too slow), `gradeFastest` (each job returns `server.getName() + ":" + server.run(s)`).

```
gradeAll: [80, 95, 40, 70, 95, 50, 60, 30]
gradeAll took ~400 ms
timeout 1000 ms: 95
timeout 20 ms: -1
fastest: bitola:95
```

---

# Part B

## 6. ResultCache and CachedResult

**Idea.** Don't test the same solution twice. Keep the result in a map, but only for a limited time (**TTL**). After that it is *expired*.

Expiry is just a moment in time that you compare with now:

```java
long expiresAt = System.currentTimeMillis() + 100;                 // valid for 100 ms
System.out.printf("%b%n", System.currentTimeMillis() > expiresAt); // false
Thread.sleep(150);
System.out.printf("%b%n", System.currentTimeMillis() > expiresAt); // true
```

"Return the saved value, or fetch it" is one `compute`. While one thread is inside it for a key, others asking for that key wait, so the slow work runs once:

```java
ConcurrentHashMap<String, Integer> temperatures = new ConcurrentHashMap<>();
AtomicInteger calls = new AtomicInteger();
ExecutorService pool = Executors.newFixedThreadPool(4);
for (int i = 0; i < 4; i++) {
    pool.submit(() -> temperatures.compute("Skopje", (city, old) -> {
        if (old != null) return old;        // in your cache: also check it is not expired
        calls.incrementAndGet();
        return 21;                          // the slow call would be here
    }).intValue());
}
pool.shutdown();
pool.awaitTermination(5, TimeUnit.SECONDS);
System.out.printf("calls=%d%n", calls.get());   // calls=1
```

A cleaner that runs again and again:

```java
ConcurrentHashMap<String, Long> expiry = new ConcurrentHashMap<>();
expiry.put("old", System.currentTimeMillis() - 1);
expiry.put("fresh", System.currentTimeMillis() + 60_000);

ScheduledExecutorService timer = Executors.newScheduledThreadPool(1);
timer.scheduleAtFixedRate(
        () -> expiry.values().removeIf(time -> System.currentTimeMillis() > time),
        50, 50, TimeUnit.MILLISECONDS);      // first run after 50 ms, then every 50 ms
Thread.sleep(200);
System.out.printf("%s%n", expiry.keySet());  // [fresh]
timer.shutdown();
```

**You write:**
- `CachedResult`: fields `points` and `expiresAt`, the constructor, `getPoints()`, `isExpired()`.
- `get(s)`: `compute` on `s.getKey()`. Saved and fresh: keep it. Otherwise count it in `runs`, call `runner.run(s)`, make a new `CachedResult`. Then return its points.
- `startCleaner`, `stopCleaner`, `getRuns`, `size`.

```
same key 4 times: runs=1
second key: points=70 runs=2 size=2
expired, no cleaner: size=2
asked again: points=95 runs=3
with cleaner: size=0
```

## 7. GradingServer

**Idea.** Producer/consumer. Rooms put submissions in a queue, graders take them out. `take()` waits while the queue is empty, so a grader never ends by itself: you stop it with `shutdownNow()`, which makes `take()` throw `InterruptedException`.

```
rooms (producers)  -->  BlockingQueue  -->  graders (consumers)
```

A bakery: one producer of orders, two bakers.

```java
class Bakery {
    private final BlockingQueue<String> orders = new LinkedBlockingQueue<>();
    private final AtomicInteger baked = new AtomicInteger();

    private void bakeUntilInterrupted() {           // the work of ONE baker
        try {
            while (true) {
                String order = orders.take();       // waits for work
                Thread.sleep(50);                   // baking
                baked.incrementAndGet();            // last: now it is really done
            }
        } catch (InterruptedException e) {
            // try is AROUND the while, so we are out of the loop
        }
    }

    void open() throws InterruptedException {
        ExecutorService bakers = Executors.newFixedThreadPool(2);
        for (int i = 0; i < 2; i++) {
            bakers.submit(this::bakeUntilInterrupted);   // run my own method on the pool
        }
        ScheduledExecutorService monitor = Executors.newScheduledThreadPool(1);
        monitor.scheduleAtFixedRate(
                () -> System.out.printf("[monitor] waiting=%d baked=%d%n", orders.size(), baked.get()),
                100, 100, TimeUnit.MILLISECONDS);

        List<String> list = List.of("bread", "burek", "roll", "pie", "cake", "bun");
        Thread customer = new Thread(() -> {
            for (String order : list) {
                try { orders.put(order); } catch (InterruptedException e) { return; }
            }
        });
        customer.start();
        customer.join();                            // everything is in the queue
        while (baked.get() < list.size()) {
            Thread.sleep(10);                       // but wait until it is all done
        }

        monitor.shutdownNow();
        bakers.shutdownNow();                       // wakes the bakers out of take()
        boolean stopped = bakers.awaitTermination(1, TimeUnit.SECONDS);
        System.out.printf("baked=%d stopped=%b%n", baked.get(), stopped);   // baked=6 stopped=true
    }
}
new Bakery().open();
```

**You write:** `gradeUntilInterrupted` (take, `cache.get(s)`, `book.record(s)`, `stats.record(s)`, processed +1), `putAll`, `process` (the same order as `open()` above, with one producer thread **per room**), `isStopped`.

221004 sends the same solution 3 times, so 10 are graded but only 8 are really tested:
```
[monitor] waiting=7 graded=0       <- these lines can differ
...
processed=10 stopped=true
tests really run=8 max at once=2
{221001=155, 221002=110, 221003=145, 221004=30}
graded=10 passed=6 points=580
{T1=221001:95, T2=221002:70}
```

## 8. Dispatcher

**Idea.** Waiting students get the closest free computer. It is part 7 again (queue and endless workers), plus a lock that a dispatcher **gives up on** if it waits too long.

`tryLock` returns `false` instead of waiting forever. Unlock only if you got it:

```java
ReentrantLock lock = new ReentrantLock();
if (lock.tryLock(100, TimeUnit.MILLISECONDS)) {
    try {
        System.out.printf("got it%n");
    } finally {
        lock.unlock();
    }
} else {
    System.out.printf("gave up%n");
}
```

Taking the closest item out of a list:

```java
List<Integer> floors = new ArrayList<>(List.of(1, 8, 4));
int me = 5;
Integer closest = Collections.min(floors,
        Comparator.comparingInt((Integer floor) -> Math.abs(floor - me))
                .thenComparing(floor -> floor));     // tie: the smaller one
floors.remove(closest);
System.out.printf("%d %s%n", closest, floors);       // 4 [1, 8]
```

For your computers the key is `r.distanceTo(c)`, and the tie is `Computer::getName`.

An average of two atomics. Cast, or the division drops the decimals:

```java
AtomicLong total = new AtomicLong(5);
AtomicInteger count = new AtomicInteger(3);
double average = count.get() == 0 ? 0 : (double) total.get() / count.get();
System.out.printf("%.2f%n", average);                // 1.67
```

**You write:**
- `addComputer` (lock around `free.add`), `addRequest` (`added` +1, `requests.offer(r)`).
- `takeClosest`: `tryLock(waitMs)` or `null`; no free computer: `null`; sleep `searchMs`; take the closest one out.
- `dispatchUntilInterrupted`: take a request, call `takeClosest`, count it as rejected (`null`) or add the distance and count it as matched.
- `start`, `finish` (wait until matched + rejected == added, then stop), the three getters.

```
matched=3 rejected=2 average=1.67 stopped=true
matched=1 rejected=2 stopped=true
```
In the second test the first dispatcher holds the lock for 400 ms and the others wait only 100 ms.

---

# When something goes wrong

| You see | It usually means |
|---|---|
| `STUCK` with a file and line | a missing `unlock()` / `release()`, a `join` while holding a lock, or a counter that never grows |
| `STUCK`, threads are "an idle pool" | your task threw, and `submit` hides it. Add `catch (Exception e)` in the task and print it |
| `WARNING: pool-... is still running` | a missing `shutdown()` |
| numbers a bit too small, different every run | shared data without protection |
| `incompatible types` on `toMap` | check the order: key, value, merge, `TreeMap::new` |
