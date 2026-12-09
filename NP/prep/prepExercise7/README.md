# NP prep: Lab 6 (Concurrent programming)

**The lab:** I haven't seen the Lab 6 text yet. This README prepares you for everything aud 8 and the concurrency lecture cover, so when the lab arrives it should be assembly, not new learning. Paste the lab text and I'll add a Part 2 that maps it to the sections below.

**Based on:** Aud 8 "Concurrent Programming" (EN and MK have identical code; only the prose is translated) and lecture NP26-10 "Concurrent programming" (cited as *L* + slide number). Anything the lecture covers is in Part 1, even if the aud doesn't use it (Runnable, `synchronized`, Semaphore, `invokeAll`). Things only the aud uses are marked **aud only, not in lecture**. Things in neither are in Part 3.

**The practice project:** one package `prep6`, the backend of a small ride-sharing company. Each section rebuilds one aud task in this setting, step by step, with the *why* next to each snippet. Section 1.7 is aud task 5 (taxi dispatch), which uses everything before it.

| Section | Aud 8 task | Main idea |
|---|---|---|
| 1.1 | 1. Parallel log processing | `Thread`, `start`, `join` |
| 1.2 | (lecture + task 5's counters) | race conditions, `synchronized`, `AtomicInteger` |
| 1.3 | 2. Single large file | splitting one job into chunks |
| 1.4 | 3. API calls | `ExecutorService`, `Callable`, `Future` |
| 1.5 | (lecture) | `invokeAll`, `Semaphore` |
| 1.6 | 4. Search cache | `ConcurrentHashMap`, `ReadWriteLock`, scheduled tasks |
| 1.7 | 5. Taxi company | `BlockingQueue`, `ReentrantLock.tryLock`, graceful stop |

**Starter code:** one IntelliJ module per section, so an unfinished exercise never blocks the others: `prep6-1-logs` (`LogErrorCounter`), `prep6-2-stats` (`Stats`), `prep6-3-letters` (`LetterFrequencyCounter`), `prep6-4-fares` (`FareEstimator`), `prep6-5-cache` (`RouteCache`), `prep6-6-dispatch` (`Dispatch`). Each file has only a **complete `main`** plus **empty shells** of the classes the section uses. You write everything the exercise asks for (fields, constructors, methods), and the given `main` then runs it. It won't compile until you've added what `main` calls, so the compiler errors double as your to-do list. Wherever an exercise says "in `main`, ...", that part is already written, except in 1.4–1.7, where you build `main` yourself step by step. Each section's input is in a comment at the bottom of its file.

**Workflow:** IntelliJ, one class with `main` per section. Paste the given input into the Run console (or use Run configuration > *Redirect input from*). **Run each program 3 or 4 times.** Thread output order changes between runs, and seeing that is part of the lesson. Times in ms depend on your machine. The *ratios* are what to check. All output uses `System.out.printf` (`souf` in IntelliJ). All code is Java 11 compatible. The aud uses text blocks, `.formatted()` and `nextInt(a, b)`, which need Java 15 or 17.

---

# 0. The mental model (L 6–16)

- **Concurrency** means several tasks are *in progress* at once (they may take turns on one core). **Parallelism** means they *actually run at the same moment* on different cores (L 6–7).
- A **process** is a running program with its own memory. A **thread** is a path of execution *inside* a process. Your program starts with one thread, `main`, which can create more (L 9–10).
- **Each thread has its own stack**, so its local variables are private. **All threads share the heap**, which holds objects and static fields (L 13–14). Two threads holding a reference to the same object both see and change the same object.
- **Race condition:** two threads read and write the same shared data, and the result depends on who runs first. L 16 example: balance 500, thread A adds 200 and thread B subtracts 50 at the same time. Both read 500, A writes 700, B writes 450, and the +200 is lost.
- Two kinds of work. It decides how much threads help:
  - **I/O-bound** work mostly *waits* (on disk, network, an API). Threads give a big speedup, even more threads than cores.
  - **CPU-bound** work mostly *computes*. Speedup is capped by the number of cores.

Every section below does one of three things: **create** threads, **share** data safely, or **coordinate** them, meaning wait for each other (L 15).

---

# 1. Concepts

## 1.1 Threads, `start()`, `join()` (aud task 1, L 17–33)

**The task:** count `ERROR` lines across several log files, sequentially and with one thread per file, and compare the times.

- The aud way (and L 17, L 28): **subclass `Thread`** and put the work in `run()`. Then **`start()`** the thread: `start()` creates the new thread, and that new thread calls `run()`.
- **Trap 1:** calling `t.run()` yourself is just a normal method call in the *current* thread. Nothing runs in parallel (L 17).
- **Trap 2:** `start()` returns immediately. The main thread must call **`t.join()`**, which blocks main until `t`'s `run()` has finished, before reading `t`'s result (L 23–24). This start-all-then-join-all pattern is called **fork/join**.
- Start **all** threads first, then join them all. Doing `start(); join();` inside the same loop runs them one after another again.
- `Thread.sleep(ms)` pauses the current thread (L 29). It throws the checked `InterruptedException` (more on that in 1.7).

Real files would need input files, so we simulate them. A `LogFile` keeps its lines in memory, and `getLines()` sleeps 300 ms to act like a slow disk. That makes it I/O-bound work, which threads speed up a lot.

```java
class LogFile {
    private final String name;
    private final List<String> lines;
    // constructor, getName()

    public List<String> getLines() {
        try { Thread.sleep(300); }                       // simulate a slow disk read
        catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        return lines;
    }
}
```

The worker thread. It is the same shape as the aud's `ErrorCounterTask`:

```java
class ErrorCounterTask extends Thread {
    private final LogFile file;
    private long errorCount = 0;      // result: written by this thread, read by main after join()

    public ErrorCounterTask(LogFile file) { this.file = file; }

    @Override
    public void run() {               // what the new thread executes
        errorCount = file.getLines().stream().filter(l -> l.contains("ERROR")).count();
    }

    public long getErrorCount() { return errorCount; }
}
```

*Why no lock here?* Each thread writes only **its own** `errorCount`, and main reads it only **after** `join()`. Nothing is shared while threads run. `join()` also guarantees main sees the value the thread wrote.

The concurrent method is the core pattern of the whole lab:

```java
List<ErrorCounterTask> tasks = new ArrayList<>();
for (LogFile f : files) {
    ErrorCounterTask t = new ErrorCounterTask(f);
    tasks.add(t);
    t.start();                        // 1. fork: all threads run now
}
long total = 0;
for (ErrorCounterTask t : tasks) {
    t.join();                         // 2. wait for each one
    total += t.getErrorCount();       // 3. combine results in main
}
```

**The other way: `Runnable` (L 26–27, L 30–32).** A `Runnable` is a functional interface with `void run()`, so it can be a class *or* a lambda. You hand it to `new Thread(...)`. This is better design: your class can still extend something else, and the same `Runnable` can later go to an executor (1.4).

```java
Runnable task = () -> System.out.printf("Hello %s%n", Thread.currentThread().getName());
task.run();                  // prints "Hello main": a normal call
new Thread(task).start();    // prints "Hello Thread-0": a real new thread
```

**Exercise 1.1:** create class `LogErrorCounter`.

1. Implement `public static List<LogFile> readFiles(Scanner sc)`. It reads the number of files `n`, then for each file a header line `name k` followed by `k` log lines. It returns the list of `LogFile`s.
2. Implement `public static long countErrorsSequential(List<LogFile> files)`. It goes through the files one by one and returns the total number of lines that contain `"ERROR"`.
3. Implement class `ErrorCounterTask extends Thread` as above, and `public static long countErrorsConcurrent(List<LogFile> files) throws InterruptedException`. It starts one `ErrorCounterTask` per file, joins them all and returns the summed count.
4. In `main`, time both with `System.currentTimeMillis()` and print as below.

Input:
```
3
auth 5
INFO user 17 logged in
ERROR token expired
INFO ride requested
ERROR payment declined
WARN slow response
dispatch 3
ERROR no drivers near rider R4
INFO matched R1 with D4
ERROR GPS timeout
payments 2
INFO charge ok
INFO refund ok
```
Expected (times around these):
```
Found 3 log files.
Sequential: 4 errors in 906 ms
Concurrent: 4 errors in 304 ms
```
5. **Break it on purpose:**
   - Remove the `join()` call. You get `0 errors in 1 ms`, because main read the counts before any thread finished.
   - Put the join back and replace `t.start()` with `t.run()`. The count is correct again but the time is back to about 900 ms: nothing ran in parallel.
6. Implement `class ErrorCounterJob implements Runnable` (same work as `ErrorCounterTask`) and `public static long countErrorsWithRunnable(List<LogFile> files) throws InterruptedException`, which runs each job with `new Thread(job).start()`. It should print `Runnable:   4 errors in ~300 ms`. Since a `Runnable` is not a `Thread`, keep **two** lists, the jobs (for the results) and the threads (for `join()`).

---

## 1.2 Race conditions: `synchronized` and atomics (L 16, L 53–55; atomics are **aud only, not in lecture**)

In 1.1 every thread had its own result. Now we want **one shared counter**, which is what you'll need for "total matches" in 1.7.

- `count++` looks like one step but is **three**: read `count`, add 1, write it back. Two threads can both read 41 and both write 42, so one increment is lost. The L 53 example prints 9984 instead of 10000.
- **`synchronized` method:** only one thread at a time can be inside *any* synchronized method of the same object. The object itself is the lock (its "monitor", L 56).
- **`synchronized (lock) { ... }` block:** locks only the critical lines, so the slow work outside the block still runs in parallel (L 55). Use a `private final Object lock = new Object();` as the lock.
- A `static synchronized` method locks the *class*, so it's one lock for all instances (L 55).
- **`AtomicInteger` / `AtomicLong`** (aud task 5): `incrementAndGet()` and `addAndGet(x)` are done as one indivisible step, with no lock needed. This is the best tool for a simple shared counter.

```java
public synchronized void incrementSynchronized() { syncCount++; }

public void incrementBlock() {
    synchronized (lock) { blockCount++; }        // only this line is protected
}

private final AtomicInteger atomicCount = new AtomicInteger();
public void incrementAtomic() { atomicCount.incrementAndGet(); }
```

To hammer one method from many threads, pass the method as a `Runnable`. A method reference works because `void m()` fits `void run()`:

```java
public static void hammer(Runnable action, int threads, int perThread) throws InterruptedException
// usage: hammer(stats::incrementUnsafe, 4, 100000);
```

**Exercise 1.2:** fill in the existing class `Stats` (everything goes inside it, above `main`).

1. Fields: `int unsafeCount`, `int syncCount`, `int blockCount`, `Object lock`, `AtomicInteger atomicCount`.
2. Implement `public void incrementUnsafe()` (plain `++`), `public synchronized void incrementSynchronized()`, `public void incrementBlock()` (synchronized block on `lock`) and `public void incrementAtomic()`.
3. Implement `public static void hammer(Runnable action, int threads, int perThread) throws InterruptedException`. It starts `threads` threads, each calling `action.run()` `perThread` times, and joins them all.
4. In `main`, read `threads perThread`, hammer each of the 4 methods and print the counts.

Input: `4 100000`. Expected (the Unsafe value is different every run):
```
Expected:     400000
Unsafe:       228232
Synchronized: 400000
Block:        400000
Atomic:       400000
```
5. Run it with `1 400000`. Unsafe is now correct, because a race needs at least two threads.

---

## 1.3 Splitting one big job (aud task 2, L 18–25)

**The task:** count the frequency of each letter a–z in one huge text, split into N parts with one thread per part.

- This is the lecture's "sum an array with 4 threads" idea (L 18): each thread gets the range `[start, end)`, computes a **local** result, and main **combines** the results after `join()`.
- *Why local arrays?* If all threads did `globalCounts[i]++` on one shared array, that's the race from 1.2. Writing to a private array and merging afterwards needs **no locks at all**, and it's faster too.
- The text itself is shared, but it is only **read**. Reading shared data that nobody writes is always safe.
- **Remainder trap:** `chunk = length / n` drops the leftover characters. The last thread must go to `length`, not to `start + chunk`.
- This is CPU-bound work, so the speedup is at most your core count, and starting threads has a cost. On small inputs the parallel version can be *slower*.

```java
int chunk = text.length() / numThreads;
for (int i = 0; i < numThreads; i++) {
    int start = i * chunk;
    int end = (i == numThreads - 1) ? text.length() : start + chunk;   // last one takes the rest
    // new LetterCounterWorker(text, start, end), add to list, start()
}
// then: join each worker and add its localCounts[0..25] into globalCounts
```

```java
int threads = Runtime.getRuntime().availableProcessors();   // number of cores
String text = line.repeat(times);                            // build a big text from stdin (Java 11+)
```

**Exercise 1.3:** create class `LetterFrequencyCounter`. Imagine the text is all the "notes to driver" riders wrote this year.

1. Implement `public static int[] countSequential(String text)`. It returns an `int[26]` where index 0 is `a`. Lowercase each char and count only `a`–`z`.
2. Implement `class LetterCounterWorker extends Thread` with constructor `LetterCounterWorker(String text, int start, int end)`, a private `int[] localCounts = new int[26]`, a `run()` that counts only `[start, end)`, and `int[] getLocalCounts()`.
3. Implement `public static int[] countParallel(String text, int numThreads) throws InterruptedException` with the chunking above.
4. In `main`, read a line and a repeat count, build the text, time both methods with `numThreads = availableProcessors()`, and compare the results with `Arrays.equals`.

Input (note the space after the dot):
```
The quick brown fox jumps over the lazy dog. 
2000000
```
Expected:
```
Text length: 90000000
Sequential: 160 ms
Parallel (4 threads): 92 ms
MATCH
e: 6000000, o: 8000000, z: 2000000
```
5. **Break it:** change `end` to always be `start + chunk` and call `countParallel(text, 7)`. You get `o: 7999999`, because 90,000,000 isn't divisible by 7 and the last 6 characters (` dog. `) are never counted.


---

## 1.4 `ExecutorService`, `Callable`, `Future` (aud task 3, L 34–47)

**The task:** the aud sends several prompts to the OpenAI API in parallel. We do the same with a slow **fare estimate API**: `FareApi.estimate(km)` sleeps 500 ms (pretend that's the network) and returns `80 + 45 * km`. No API key needed.

**The big idea.** Until now you created a `new Thread` for every piece of work and threw it away afterwards. An **`ExecutorService`** is a **pool of worker threads that stay alive**. You hand it tasks (`submit`) and it runs them on its threads. If all threads are busy, the task waits in a queue until one is free (L 35).

We build it up in 5 small steps, all inside `FareEstimator.main`. Keep each finished step (or comment it out) and add the next one below it.

### Step 1: one executor, one task (L 36–38)

```java
ExecutorService executor = Executors.newSingleThreadExecutor();   // a pool with 1 thread
executor.submit(() -> System.out.printf("Hello from %s%n", Thread.currentThread().getName()));
System.out.printf("main continues on %s%n", Thread.currentThread().getName());
executor.shutdown();
```
Expected (the two lines can come in either order):
```
Hello from pool-1-thread-1
main continues on main
```
- `submit(...)` takes a `Runnable` (here a lambda) and returns **immediately**. main does not wait.
- The task ran on `pool-1-thread-1`, a thread the executor created for you. No `new Thread`, no `start()`.
- **Break it:** delete `executor.shutdown()`. The output is the same, but the program **never ends** (the red Stop button stays on). The pool's thread keeps waiting for more tasks. **Always shut an executor down** (L 37).

### Step 2: a task that returns a value: `Callable` + `Future` (L 40–45)

A `Runnable` returns nothing. A **`Callable<T>`** returns a `T`. When you submit a Callable, you get back a **`Future<T>`**: a receipt for a result that isn't ready yet.

```java
ExecutorService executor = Executors.newSingleThreadExecutor();
long start = System.currentTimeMillis();

Future<Double> future = executor.submit(() -> api.estimate(3.5));   // a Callable: it returns a double
System.out.printf("submitted after %d ms, done? %b%n", System.currentTimeMillis() - start, future.isDone());

double fare = future.get();                                           // WAITS here until the result exists
System.out.printf("got %.2f after %d ms, done? %b%n", fare, System.currentTimeMillis() - start, future.isDone());
executor.shutdown();
```
Expected:
```
submitted after 2 ms, done? false
got 237.50 after 505 ms, done? true
```
- `submit` returned after 2 ms. The 500 ms of work is happening on the pool thread **in the background**.
- `future.get()` is where main **blocks** until the task is finished, then hands you the value. It's like `join()` + reading the result in one call.
- Why is the lambda a `Callable` and not a `Runnable`? Because it *returns* something (`api.estimate(...)` gives a double), and because `estimate` throws `InterruptedException`. A Callable may throw checked exceptions, and a Runnable may not.

### Step 3: two tasks: why the pool size matters

```java
for (int poolSize = 1; poolSize <= 2; poolSize++) {
    ExecutorService executor = Executors.newFixedThreadPool(poolSize);
    long start = System.currentTimeMillis();
    Future<Double> f1 = executor.submit(() -> api.estimate(3.5));
    Future<Double> f2 = executor.submit(() -> api.estimate(10));
    double total = f1.get() + f2.get();
    System.out.printf("pool %d: %.2f in %d ms%n", poolSize, total, System.currentTimeMillis() - start);
    executor.shutdown();
}
```
Expected:
```
pool 1: 767.50 in 1003 ms
pool 2: 767.50 in 503 ms
```
- Pool of 1: task 2 **waits in the queue** until the only thread finishes task 1, so 500 + 500 ms.
- Pool of 2: both run at the same time, so 500 ms.
- **Break it:** write it as `executor.submit(...).get() + executor.submit(...).get()` (pool 2). That gives about **1000 ms**: `get()` waits for task 1 *before* task 2 is even submitted. Same rule as start/join in 1.1: **submit everything first, then `get()` everything.**

Pool types (L 39):

| Factory | Threads | When all are busy | Use for |
|---|---|---|---|
| `newSingleThreadExecutor()` | 1 | tasks queue up, run in order | strictly one-at-a-time work |
| `newFixedThreadPool(n)` | exactly `n` | tasks queue up | CPU work (`n` = cores), or limiting load |
| `newCachedThreadPool()` | grows as needed, idle ones die after 60 s | creates a new thread | many short I/O tasks |

### Step 4: don't wait forever: `get` with a timeout (L 46–47)

```java
ExecutorService executor = Executors.newSingleThreadExecutor();
Future<Double> slow = executor.submit(() -> api.estimate(1));
try {
    slow.get(200, TimeUnit.MILLISECONDS);   // wait at most 200 ms
} catch (TimeoutException e) {
    System.out.printf("Timeout: %s%n", e);
}
executor.shutdownNow();                     // interrupts the task that's still running
```
Expected: `Timeout: java.util.concurrent.TimeoutException`.
- `shutdown()` lets running tasks finish. **`shutdownNow()` interrupts them** (L 38). Here we don't want the result any more, so we stop it.

### Step 5: the aud task: all rides at once

Now all 5 rides from the input. A **ride** is one input line such as `R1 3.5`: `main` already put its id into `ids` and its km into `kms` **at the same index**, so ride `i` is `ids.get(i)` together with `kms.get(i)`. Instead of writing everything in `main`, put each version in its own method, the way a lab spec would ask.

**5a.** In class `FareEstimator` implement
```java
public static double totalSequential(FareApi api, List<String> ids, List<Double> kms) throws InterruptedException
```
It goes through the rides **one after another, without any executor**. For ride `i` it calls `api.estimate(...)` with that ride's km and prints one line in the form `R1: 237.50` (the id from `ids`, the fare with 2 decimals; `printf` with `%.2f` does that). It returns the sum of all fares.

In `main`, call it, measure how long the call takes with `System.currentTimeMillis()` and print `Sequential: <ms> ms`.

**5b.** In class `FareEstimator` implement
```java
public static double totalWithPool(FareApi api, List<Double> kms, int poolSize) throws Exception
```
It computes the same total, but in parallel:
- It creates its **own** fixed thread pool with `poolSize` threads.
- For every km it submits **one** `Callable<Double>` that estimates that ride. It must submit **all** rides before it waits for any result (step 3 explains why), so the `Future`s need to be kept somewhere until then.
- After everything is submitted, it waits for each result and adds it to the total.
- Before returning, it shuts the pool down and waits until the pool has really terminated (at most 5 seconds). Otherwise each call leaves threads behind and the program never ends.
- It returns the total.

In `main`, call it for pool size 5 and then 2, timing each call, and print `Pool <n>: total <sum> in <ms> ms` (total with 2 decimals).

Expected:
```
R1: 237.50
R2: 530.00
R3: 134.00
R4: 431.00
R5: 102.50
Sequential: 2507 ms
Pool 5: total 1435.00 in 507 ms
Pool 2: total 1435.00 in 1502 ms
```
*Why 1500 with 2 threads?* 5 tasks on 2 threads run in 3 rounds (2 + 2 + 1) of 500 ms.

If you get stuck on 5b, the full loop is in Part 3 at the end of this file.

---

## 1.5 `invokeAll` and `Semaphore` (L 48–49, L 63–65)

The lecture covers these, but the aud doesn't use them. Same `FareEstimator`, continuing with step 6.

### Step 6: `invokeAll`: submit a whole list at once (L 48)

`executor.invokeAll(listOfCallables)` takes a `List<Callable<T>>`, runs all of them on the pool and returns a `List<Future<T>>`, but only **once every task has finished**. So it replaces your "submit loop" and the waiting in one call. By the time you call `get()` on those futures, they're already done.

In class `FareEstimator` implement
```java
public static double totalWithInvokeAll(FareApi api, List<Double> kms, int poolSize) throws Exception
```
It returns the same total as `totalWithPool`, but without calling `submit` at all:
- First it builds a `List<Callable<Double>>` with one task per km. Building the list doesn't run anything yet.
- It creates a fixed pool of `poolSize`, passes the whole list to `invokeAll`, and sums the results of the returned futures.
- It shuts the pool down before returning.

In `main`, call it with pool size 5 and print the total and time. Expected: `total 1435.00`, about 500 ms, the same as `totalWithPool(api, kms, 5)`.
- `invokeAny(tasks)` instead returns the result of whichever task finishes **first** (L 49).


### Step 7: limit concurrent calls with a `Semaphore` (L 63–64)

New rule: **the real fare API allows only 2 requests at the same time.** A lock lets 1 thread in. A **`Semaphore(n)`** lets **n** threads in.
- `acquire()` takes a permit, and **waits** if none are left.
- `release()` gives it back. **Always in `finally`**, or an exception "loses" a permit forever.

In class `FareApi` add a `Semaphore` field. The constructor creates it with `maxConcurrent` permits. Then change `estimate` so that a thread must **hold a permit for the whole time it sleeps**: it takes one before the 500 ms of work (waiting if none are free) and gives it back afterwards, even if the sleep is interrupted.

Then in `main`, create a second API object `FareApi limited = new FareApi(2);` and call `totalWithInvokeAll(limited, kms, 5)`. You don't need a new method: the limit lives inside `FareApi`, so the same method now behaves differently.

Expected: `total 1435.00` in about **1500 ms**. There are 5 threads, but the semaphore lets only 2 into `estimate` at a time. With `new FareApi(100)` it's still about 500 ms.

### Step 8: give up instead of waiting: `tryAcquire` (L 64–65)

`tryAcquire(300, TimeUnit.MILLISECONDS)` waits at most 300 ms for a permit and returns `true`/`false` instead of waiting forever.

**8a.** In class `FareApi` implement
```java
public double estimateOrFail(double km) throws InterruptedException
```
It works like `estimate`, but it doesn't wait forever for a permit. If it can't get one within 300 ms, it throws `new IllegalStateException("API busy")`. If it does get one, it sleeps 500 ms and returns the fare, and the permit must be given back however the method ends.

**8b.** In class `FareEstimator` implement
```java
public static int countSuccessful(FareApi api, List<Double> kms, int poolSize) throws Exception
```
It submits one `estimateOrFail` task per km to a fixed pool of `poolSize`, then checks every future:
- If `get()` returns normally, that ride counts as successful.
- If the task threw, `get()` throws an **`ExecutionException`** that wraps the real exception. In that case print `failed: ` followed by the **original** exception's message (`e.getCause()` gives you the original).

It shuts the pool down, prints `ok <successful> busy <failed>`, and returns the number of successful rides.

In `main`, call `countSuccessful(limited, kms, 5)`.

Expected:
```
failed: API busy
failed: API busy
failed: API busy
ok 2 busy 3
```
2 calls get a permit and take 500 ms. The other 3 give up after 300 ms. An exception thrown inside a task doesn't crash main: it comes out of `f.get()` wrapped in an `ExecutionException`.

---

## 1.6 Thread-safe TTL cache (aud task 4, L 50–52, L 61–62)

**The task (aud spec, shortened):** a cache in front of a slow search service. Check the cache first and return the entry if it exists and hasn't expired. Otherwise call the service and store the result with a new **TTL** (time to live). A scheduled background task deletes expired entries. Many threads search at the same time without data races.

Our version is a **route cache** in front of a slow maps API (400 ms per call). Everything goes in `prep6-5-cache/RouteCache.java`, built up in 7 steps. As in 1.4, keep each finished step in `main` (or comment it out) and add the next one below it.

### Step 1: the slow API, no cache

Implement class `MapsApi`:
- field `final AtomicInteger calls = new AtomicInteger();` to count how often the API was really called (an atomic, because many threads will call it later, see 1.2)
- `public List<String> route(String from, String to)`: `calls.incrementAndGet()`, sleep 400 ms (catch `InterruptedException`), return `List.of(from, "Boulevard Partizanski", to)`

In `main`, call `api.route("Center", "Airport")` 3 times in a row and print the calls and the time.

Expected: `no cache: API calls 3, 1202 ms`. The same question 3 times means 3 slow calls, and that's what a cache fixes.

### Step 2: a simple cache, one thread

The idea of every cache: look it up first, and only call the API on a **miss**.

```java
Map<String, List<String>> cache = new HashMap<>();
String key = "Center->Airport";
List<String> route = cache.get(key);
if (route == null) {                       // miss
    route = api.route("Center", "Airport");
    cache.put(key, route);
}
// else: hit, no API call
```

Run this lookup 3 times in a loop (reset `api.calls.set(0)` first). Expected: `HashMap cache: API calls 1, 400 ms`, because calls 2 and 3 are hits.

### Step 3: now from 4 threads at once: it breaks

Switch to a **`ConcurrentHashMap`** (**aud only, not in lecture**). It's a `HashMap` that many threads can use at the same time. A plain `HashMap` can corrupt itself under concurrent writes.

Put the same `get` / `if null` / `put` lookup into a task and submit it 4 times to a `newFixedThreadPool(4)`, then `shutdown()` + `awaitTermination`. Print the calls.

Expected: `check-then-act, 4 threads: API calls 4, 409 ms`.

*Why 4 calls, if the map is "thread-safe"?* Each single `get` and `put` is safe, but **the combination is not**. All 4 threads do `get` at the same moment, all see `null`, and all call the API. This is called **check-then-act**, and it's the same kind of race as `count++` in 1.2 (read, decide, write).

### Step 4: make check + fetch + store one atomic step

`ConcurrentHashMap` has methods that do the whole "check, compute if missing, store" **atomically per key**. Other threads asking for the same key wait, then see the stored value.

```java
ConcurrentHashMap<String, List<String>> cache = new ConcurrentHashMap<>();
// inside each task:
cache.computeIfAbsent("Center->Airport", k -> api.route("Center", "Airport"));
```

Expected: `computeIfAbsent, 4 threads: API calls 1, 403 ms`. One thread calls the API, and the other 3 wait for it and get its result.

Now use the real input: submit one lookup per input line (`from to`) to the pool of 4. Expected: `12 requests, API calls: 3`, one per distinct route.

### Step 5: entries that expire (TTL)

The aud wants every entry to expire. So the map can't store just the route: it stores an object with the route **and** its expiry time. Implement class `CachedRoute`:
- fields `private List<String> steps;` and `private long expiresAt;`
- constructor `CachedRoute(List<String> steps, long ttlMs)`: `expiresAt = System.currentTimeMillis() + ttlMs`
- `boolean isExpired()`: `System.currentTimeMillis() > expiresAt`
- `List<String> getSteps()`
- `void update(List<String> steps, long ttlMs)`: new steps, new `expiresAt`

`computeIfAbsent` only handles "missing", not "expired". For that there's **`compute(key, (k, old) -> newValue)`**, which runs your lambda atomically for that key. `old` is the current value or `null`, and whatever you return is stored. This is exactly the aud's `search` method. Put it in `RouteCache`:

```java
private final ConcurrentHashMap<String, CachedRoute> cache = new ConcurrentHashMap<>();

public List<String> getRoute(String from, String to) {
    String key = from + "->" + to;
    CachedRoute e = cache.get(key);
    if (e != null && !e.isExpired()) return e.getSteps();      // fast path: a hit needs no locking

    return cache.compute(key, (k, old) -> {                     // one thread per key in here
        if (old != null && !old.isExpired()) return old;        // someone refreshed it while we waited
        List<String> fresh = api.route(from, to);
        if (old == null) return new CachedRoute(fresh, ttlMs);
        old.update(fresh, ttlMs);
        return old;
    }).getSteps();
}
```

Give `RouteCache` a constructor `RouteCache(MapsApi api, long ttlMs)` and `public int size()`. In `main`, use TTL 1000 ms. Run the 12 input lookups on the pool (3 API calls), then `Thread.sleep(1600)`, look up `Center Airport` once more and print the calls. Expected: **4**, because the entry had expired, so it was fetched again.

### Step 6: protect each entry with a `ReadWriteLock` (L 61–62)

`update()` changes **two** fields (`steps`, `expiresAt`). Meanwhile another thread on the fast path may call `getSteps()` or `isExpired()` on the same object, *outside* `compute`, so it could see a half-done update.

A **`ReadWriteLock`** has two locks: **many readers at once**, *or* **one writer alone**. Reads (which are most calls) don't block each other, and a write waits until no one is reading.

```java
private final ReadWriteLock lock = new ReentrantReadWriteLock();

public List<String> getSteps() {
    lock.readLock().lock();
    try { return List.copyOf(steps); }     // copy: callers can't modify our list
    finally { lock.readLock().unlock(); }
}
```

Do the same with the **read** lock in `isExpired()`, and with the **write** lock (`lock.writeLock()`) in `update()`. The output doesn't change: this step prevents a rare bug instead of fixing a visible one. The aud's `SearchResult` does exactly this.

### Step 7: a background cleaner: `ScheduledExecutorService` (L 50–52)

First, try it on its own:
```java
ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
long t0 = System.currentTimeMillis();
scheduler.scheduleAtFixedRate(
        () -> System.out.printf("tick at %d ms%n", (System.currentTimeMillis() - t0) / 100 * 100),
        500, 500, TimeUnit.MILLISECONDS);   // first run after 500 ms, then every 500 ms
Thread.sleep(2200);
scheduler.shutdown();                       // like every executor: or the program never ends
```
Expected: `tick at 500 ms`, `tick at 1000 ms`, `tick at 1500 ms`, `tick at 2000 ms`.
- `scheduleWithFixedDelay` waits the period *after* each run ends, instead of at a fixed rate. `schedule(task, delay, unit)` runs it once (L 50–52).

Then the real cleaner. In `RouteCache` add a `ScheduledExecutorService cleaner` field, `public void startCleaner(long periodMs)` and `public void stop()`:
```java
cleaner.scheduleAtFixedRate(() ->
        cache.entrySet().removeIf(en -> {
            boolean expired = en.getValue().isExpired();
            if (expired) System.out.printf("[Cleanup] removing %s%n", en.getKey());
            return expired;
        }),
        periodMs, periodMs, TimeUnit.MILLISECONDS);
```
`removeIf` on a `ConcurrentHashMap` is safe while other threads use the map.

**The final run** (this is the whole aud task): `startCleaner(500)`, the 12 lookups on the pool, print `Requests / API calls / cache size`, sleep 1600, print the size again, one more lookup, print the calls, `stop()`. Expected (cleanup order may vary):
```
Requests: 12, API calls: 3, cache size: 3, time 816
[Cleanup] removing Center->Airport
[Cleanup] removing Karpos->Center
[Cleanup] removing Aerodrom->Karpos
After TTL, cache size: 0
API calls: 4
```
**Break it:** remove `awaitTermination` after `shutdown()`. You reproduce the aud's bug: the summary prints *before* the lookups are done.

---

## 1.7 Producer/consumer: taxi dispatch (aud task 5, L 57–60)

**The task (aud spec, shortened):**
- 2+ threads keep producing **riders** (id, x, y) into a shared **queue**.
- 2+ threads keep producing **drivers** into a shared **list** that only one dispatcher may use at a time.
- 3 **dispatchers** take riders from the queue. Each waits **up to 2 s** for the driver list and **rejects** the rider on timeout or if the list is empty. Otherwise it sleeps a bit, scans all drivers (with a small delay per driver), picks the **closest** one, removes it and records the match.
- A **monitor** prints matches, rejections, average distance, waiting riders and available drivers every few seconds.
- The simulation runs about 15–20 s, then **stops all threads gracefully**.

Everything goes in `prep6-6-dispatch/Dispatch.java`, in 6 steps. Steps 1, 2 and 4 are small experiments in `main`. Steps 3, 5 and 6 build the real classes.

### Step 1: a `BlockingQueue`: `take()` waits for you (**aud only, not in lecture**)

A **`BlockingQueue`** is a thread-safe queue where **`take()` waits** until an element exists, and `put()` adds one. One side produces and the other consumes, with no locks or loops of your own. This is the **producer/consumer** pattern.

```java
BlockingQueue<String> queue = new LinkedBlockingQueue<>();
Thread producer = new Thread(() -> {
    try {
        for (int i = 1; i <= 5; i++) {
            Thread.sleep(200);
            queue.put("R" + i);
            System.out.printf("put R%d%n", i);
        }
    } catch (InterruptedException e) { }
});
producer.start();
long start = System.currentTimeMillis();
for (int i = 0; i < 5; i++) {
    String r = queue.take();                     // waits until the producer has put something
    System.out.printf("main took %s at %d ms%n", r, (System.currentTimeMillis() - start) / 100 * 100);
}
producer.join();
```
Expected (each `put`/`took` pair can swap order):
```
put R1
main took R1 at 200 ms
put R2
main took R2 at 400 ms
...
main took R5 at 1000 ms
```
main didn't spin or check `isEmpty()`. `take()` slept until each rider arrived.

### Step 2: a consumer that runs forever, and how to stop it

A dispatcher is a `while (true) { take(); ... }` loop, so how does it ever end? With an **interrupt**. `t.interrupt()` makes a thread that is blocked in `take()`, `sleep()` or `tryLock(timeout)` throw **`InterruptedException`**. Catch it **outside** the loop, and the thread ends cleanly.

```java
Thread consumer = new Thread(() -> {
    try {
        while (true) {
            System.out.printf("consumer took %s%n", queue.take());
        }
    } catch (InterruptedException e) {           // outside the loop: interrupt = leave the loop
        System.out.printf("consumer stopped%n");
    }
});
consumer.start();
queue.put("R6");
queue.put("R7");
Thread.sleep(300);
consumer.interrupt();
consumer.join();
System.out.printf("main done%n");
```
Expected: `consumer took R6`, `consumer took R7`, `consumer stopped`, `main done`.
- **Break it:** move the `try/catch` *inside* the `while`. The interrupt is caught, the loop just continues, and the program never ends.
- Later, `executor.shutdownNow()` calls `interrupt()` on every pool thread for you.

### Step 3: the domain classes and a lock-protected driver list (L 57)

Implement:
- `Rider` and `Driver`: `private final String id; private final double x, y;`, a constructor and getters.
- `DispatchService` with fields:
  - `final BlockingQueue<Rider> riders = new LinkedBlockingQueue<>();`
  - `final List<Driver> drivers = new ArrayList<>();`. A plain list, so the rule is: **only touch it while holding `driverLock`**.
  - `final ReentrantLock driverLock = new ReentrantLock();`
  - `final AtomicInteger matches, rejectedTimeout, rejectedEmpty, taken;` and `final AtomicLong totalDistance;` (distance × 1000, rounded, since there's no `AtomicDouble`)
- `public void addRider(Rider r) throws InterruptedException`: `riders.put(r)`
- `public void addDriver(Driver d)` and `public int driverCount()`, both using the **lock pattern**:
  ```java
  driverLock.lock();
  try {
      drivers.add(d);
  } finally {
      driverLock.unlock();      // ALWAYS in finally: otherwise one exception locks everyone out forever
  }
  ```
- `public double averageDistance()`: `totalDistance / 1000.0 / matches`, or 0 if there are no matches.

`ReentrantLock` is `synchronized` as an object. "Reentrant" means the thread that holds it may lock it again without deadlocking itself (L 57, L 60). Why not just `synchronized`? Because of step 4.

### Step 4: `tryLock(timeout)`: wait, but not forever (L 58–59)

The aud says a dispatcher waits **at most 2 seconds** for the driver list. `lock()` would wait forever. **`tryLock(2, TimeUnit.SECONDS)`** waits up to 2 s and returns `true` (you got it, so you must unlock later) or `false` (you didn't, so you must **not** unlock). `synchronized` can't do this.

Experiment in `main`:
```java
ReentrantLock lock = new ReentrantLock();
Thread holder = new Thread(() -> {
    lock.lock();
    try {
        System.out.printf("holder: got the lock, keeping it 3 s%n");
        Thread.sleep(3000);
    } catch (InterruptedException e) {
    } finally {
        lock.unlock();
        System.out.printf("holder: released%n");
    }
});
holder.start();
Thread.sleep(100);                               // let the holder grab it first

long start = System.currentTimeMillis();
boolean got = lock.tryLock(2, TimeUnit.SECONDS);
System.out.printf("tryLock(2 s): %b after %d ms%n", got, (System.currentTimeMillis() - start) / 100 * 100);
if (got) lock.unlock();

start = System.currentTimeMillis();
got = lock.tryLock(2, TimeUnit.SECONDS);
System.out.printf("tryLock(2 s) again: %b after %d ms%n", got, (System.currentTimeMillis() - start) / 100 * 100);
if (got) lock.unlock();
holder.join();
```
Expected:
```
holder: got the lock, keeping it 3 s
tryLock(2 s): false after 2000 ms
holder: released
tryLock(2 s) again: true after 800 ms
```
The first try gives up after 2 s (that's a "rejected: waited too long"). The second succeeds as soon as the holder releases, about 3 s after it took the lock.

### Step 5: one dispatcher, a known input

In `DispatchService` add `static double distance(Rider r, Driver d)` (`Math.hypot(dx, dy)`, which is `sqrt(dx*dx + dy*dy)`) and `public void dispatchLoop()`. This combines steps 2–4:

```java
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
                drivers.remove(best);
            } finally {
                driverLock.unlock();                              // step 3: always unlock
            }
            matches.incrementAndGet();                            // atomics: no lock needed
            totalDistance.addAndGet(Math.round(bestDist * 1000));
            System.out.printf("[MATCH] %s -> %s (dist=%.2f)%n", r.getId(), best.getId(), bestDist);
        }
    } catch (InterruptedException e) {                            // step 2: interrupt = stop
        System.out.printf("%s stopped%n", Thread.currentThread().getName());
    }
}
```
Fill in the TODO. For a random sleep use `ThreadLocalRandom.current().nextInt(300)` (a `Random` per thread, so threads don't fight over a shared one).

Test with fixed data and **one** dispatcher thread: add drivers `D1 (0,0)`, `D2 (5,5)`, `D3 (9,9)` and riders `R1 (1,1)`, `R2 (8,8)`, `R3 (4,4)`, `R4 (0,0)`. Start `new Thread(service::dispatchLoop, "dispatcher-1")`, sleep 3 s, `interrupt()` it, `join()`, and print `matches` and `rejectedEmpty`.

Expected:
```
[MATCH] R1 -> D1 (dist=1.41)
[MATCH] R2 -> D3 (dist=1.41)
[MATCH] R3 -> D2 (dist=1.41)
[REJECT] R4: no drivers
dispatcher-1 stopped
matches=3 rejectedEmpty=1
```

### Step 6: the full simulation (the aud task)

Now the random version from the spec.

**6a.** In class `Dispatch` implement
```java
public static Runnable riderProducer(DispatchService service, AtomicInteger ids)
public static Runnable driverProducer(DispatchService service, AtomicInteger ids)
```
Each returns a `Runnable` (a lambda is fine) that, when run, **keeps producing until it is interrupted**:
- the rider producer adds a new rider with id `"R" + <next number from ids>` and random coordinates in [0, 10), then sleeps a random 0–300 ms
- the driver producer does the same with drivers (`"D" + ...`) and sleeps 250–600 ms

Both ids come from the **same** shared `AtomicInteger`, so no two people get the same number. An interrupt must end the producer quietly (step 2 shows where the `catch` has to go). For random values use `ThreadLocalRandom.current()` (`nextDouble(10)`, `nextInt(300)`).

**6b.** In `main`, run the simulation:
- **One** fixed pool of 7 threads runs everything: 3 dispatchers (`service::dispatchLoop`), 2 rider producers and 2 driver producers.
- A separate **monitor** (a `ScheduledExecutorService`, see 1.6 step 7) prints, first after 2 s and then every 3 s, one line:
  `matches=<..> rejTimeout=<..> rejEmpty=<..> waiting=<riders in the queue> drivers=<driverCount()> avg=<averageDistance(), 2 decimals>`
- After `seconds` seconds, stop **both** executors so that every thread is interrupted. Then wait at most 5 s for the pool to terminate and print `all stopped` if it did, otherwise `still running`.
- Finally print `taken=<taken> sum=<matches + rejectedTimeout + rejectedEmpty>`.

The `[MATCH]`/`[REJECT]` lines from step 5 will now flood the output, so comment them out for this step. Expected shape (numbers vary):
```
matches=4 rejTimeout=0 rejEmpty=21 waiting=1 drivers=0 avg=5.05
matches=11 rejTimeout=0 rejEmpty=50 waiting=6 drivers=2 avg=5.01
pool-1-thread-2 stopped
pool-1-thread-3 stopped
pool-1-thread-1 stopped
all stopped
taken=99 sum=96
```
- *Why is `taken` bigger than `sum`?* Up to 3 riders were taken but still inside the dispatcher's `sleep` when the interrupt hit.
- You'll rarely see timeout rejections, because a dispatcher holds the lock for well under 2 s. Change `tryLock` to 200 ms and watch `rejTimeout` climb.
- **Break it:** move `driverLock.unlock()` out of `finally` to the end of the `try`. The empty-list `continue` now skips it, so the lock is never released. The monitor prints **nothing** (stuck in `driverCount()`), and at the end you get `still running`. Plain `lock()` ignores interrupts; only `tryLock(timeout)` and `lockInterruptibly()` respond to them.

---

# 2. The lab

The lab text isn't here yet. Once you send it, this part will contain the build order, a test checklist and the lab's own traps. Until then, the patterns most likely to be graded:

**Common mistakes**

| Symptom | Cause | Fix |
|---|---|---|
| Result is 0 or too small | read results before threads finished | `join()` each thread / `get()` each future first |
| No speedup | `run()` instead of `start()`, or start+join in the same loop | start all, then join all |
| Count is a bit low and different every run | `++` on a shared field from many threads | `synchronized`, a lock, or `AtomicInteger` |
| Program never ends | executor or scheduler not shut down, or threads in `while (true)` never interrupted | `shutdown()`/`shutdownNow()` and catch `InterruptedException` outside the loop |
| Everything hangs after an exception | `unlock()`/`release()` not in `finally` | lock, then `try { } finally { unlock(); }` |
| `IllegalMonitorStateException` | `unlock()` on a lock this thread doesn't hold (e.g. after a failed `tryLock`) | unlock only if you actually got the lock |
| Same slow work done several times | check-then-act on a map (`get` then `put`) | `compute` / `computeIfAbsent` |
| `ConcurrentModificationException` | changing a plain `ArrayList`/`HashMap` while another thread loops over it | guard both with the same lock, or use a concurrent collection |
| "variable used in lambda must be final" | changing a loop variable used inside the lambda | copy it into a new local variable first |

---

# 3. Aud 8 vs this README, plus bugs in the posted solutions

| Aud task | Covered in | Changed here, and why |
|---|---|---|
| 1. Log processing | 1.1 | lines come from stdin plus a 300 ms sleep instead of files |
| 2. Large file | 1.3 | text from stdin + `repeat` instead of `large_text.txt` |
| 3. API calls | 1.4, 1.5 | a 500 ms fake API instead of OpenAI (no key needed) |
| 4. Search cache | 1.6 | same design, as a route cache; shorter TTLs so you see cleanup quickly |
| 5. Taxi company | 1.7 | same design, plus a graceful stop |

**Step 5 of 1.4, full pool loop** (only if you're stuck):
```java
int[] poolSizes = {5, 2};
for (int pool : poolSizes) {
    ExecutorService executor = Executors.newFixedThreadPool(pool);
    long start = System.currentTimeMillis();
    List<Future<Double>> futures = new ArrayList<>();
    for (double km : kms) {
        Callable<Double> task = () -> api.estimate(km);
        futures.add(executor.submit(task));
    }
    double total = 0;
    for (Future<Double> f : futures) {
        total += f.get();
    }
    executor.shutdown();
    executor.awaitTermination(5, TimeUnit.SECONDS);
    System.out.printf("Pool %d: total %.2f in %d ms%n", pool, total, System.currentTimeMillis() - start);
}
```

Bugs in the posted solutions, worth recognizing:
- **Task 2** prints `"Parallel time (2 threads)"` but calls `countParallel(text, 4)`.
- **Task 4:** `awaitTermination` is commented out, so `"All threads finished"` prints immediately while tasks still run. The comment says `TTL = 10 seconds` but the code passes 5.
- **Task 4:** the cleaner removes an entry while holding only that entry's *read* lock. It works because the map is concurrent, but the lock isn't doing anything there.
- **Task 5:** it runs 60 s instead of 15–20 s, and the 3 dispatcher threads are plain `Thread`s that are never interrupted, so the program **never exits** ("stop gracefully" isn't met). Here they run in the executor, so `shutdownNow()` stops them.
- **Tasks 1/2:** `Files.lines(file)` is never closed. It should be in try-with-resources.

---

# 4. Extra, not in auds or lecture

Only if you have time. You don't need any of this for the lab.

- **`volatile boolean running`**: a stop flag one thread sets and others read in `while (running)`. Without `volatile`, a thread may never see the change. It's an alternative to interrupts.
- **`CountDownLatch(n)`**: `countDown()` n times, and `await()` waits until it hits 0. For example, "start the simulation only when all 3 dispatchers are ready".
- **`computeIfAbsent(key, k -> fetch(k))`**: a shorter `compute` when there's no expiry logic.
- **`CompletableFuture.supplyAsync(() -> ...).thenApply(...).join()`**: chains async steps without blocking `get()` calls.
- **Parallel streams:** `list.parallelStream().filter(...).count()` splits the work for you, like 1.3, in one line.
- **Virtual threads (Java 21):** `Executors.newVirtualThreadPerTaskExecutor()` gives cheap threads, so you can run thousands of I/O tasks.

Sources: [Aud 8 (EN)](https://finki-mk.github.io/NP_2025/en/), [Aud 8 (MK)](https://finki-mk.github.io/NP_2025/mk/), lecture NP26-10.
