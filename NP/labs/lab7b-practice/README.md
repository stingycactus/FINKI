# Lab 7 B practice (mock): LabSystem, part B

A guess at what the real Part B could add, based on earlier labs. Lab 6 B was the "advanced tier" of 6 A's topic plus one generic utility class. Lab 7 A used `Thread` + `join`, `ConcurrentHashMap.merge`, chunks, `Callable`/`Future` and `synchronized`. The aud 8 tools it did **not** use are ReadWriteLock, `AtomicInteger`, `ConcurrentHashMap.compute`, `BlockingQueue` and `invokeAll`, so the mock is built from those.

**Continue on your Part A solution.** All existing methods must keep working. `src/LabSystemB.java` is your full Lab 7 A code plus every new B method as an empty `// TODO Bn` stub (it compiles and runs right away; the stubs return 0 / empty maps). `main` runs Part A and then all B tests, so fill the TODOs one by one and compare with the expected output at the bottom.

E1 and E2 are optional warm-ups (not in the starter); go straight to B1 → B7 if time is short.

---

## E1. Warm-up: `extends Thread` + a result field

Reminder: a thread can't `return` a value, so it stores the value in a field, and `main` reads it after `join()`:
```java
class Summer extends Thread {
    private final List<Integer> nums;
    private int sum = 0;
    Summer(List<Integer> nums) { this.nums = nums; }
    @Override public void run() { for (int x : nums) sum += x; }
    int getSum() { return sum; }
}
// main: new Summer(list) -> start() -> join() -> getSum()
```

**Task.** Create a class `RoomMax extends Thread` with a constructor `public RoomMax(List<Submission> submissions)` and a method `public int getMax()`. Its `run` finds the highest points in its list (0 for an empty list).

In `LabSystem` implement:
```java
public int maxPointsConcurrently() throws InterruptedException
```
It returns the highest points over all labs. Use one `RoomMax` per laboratory: start all of them, then join each one and keep the biggest `getMax()`.

Expected: `95`

## E2. Warm-up: lambda threads + a shared `ConcurrentHashMap`

Reminder: `new Thread(() -> { ... })`, then start all of them and join all of them. A shared map must be a `ConcurrentHashMap`, and `merge(key, 1, Integer::sum)` counts.

**Task.** In `LabSystem` implement:
```java
public Map<String, Integer> submissionsPerStudentConcurrently() throws InterruptedException
```
It returns how many submissions each student made (in all labs), sorted by index. Use one thread per laboratory, where each thread merges into the same `ConcurrentHashMap`, and return a `TreeMap` copy.

Expected: `{221001=3, 221002=2, 221003=2, 221004=1}`

---

## B1. Make `LabSystem` thread-safe: `ReadWriteLock`

Right now `rooms` is a `TreeMap` of `ArrayList`s. If several threads call `addSubmission` at the same time, submissions get lost, or you get an exception.

Reminder (the aud's `SearchResult`): many readers at once, or exactly one writer.
```java
private final ReadWriteLock lock = new ReentrantReadWriteLock();

lock.writeLock().lock();          // when CHANGING data
try { /* change */ } finally { lock.writeLock().unlock(); }

lock.readLock().lock();           // when only READING
try { return /* read */; } finally { lock.readLock().unlock(); }
```

**Task.**
- Add a `ReadWriteLock` field to `LabSystem`. `addSubmission` must change `rooms` only while holding the **write** lock.
- Implement `public int totalSubmissions()`, which returns the number of submissions in all labs, and `public int roomCount()`, which returns the number of labs. Both read under the **read** lock.

Test: 4 threads add 1000 submissions each at the same time (2 of them to `R0`, 2 to `R1`), then the original sample data is checked.
```
total=4000 rooms=2
total=8 rooms=3
```
**Break it:** remove the lock from `addSubmission`. You'll get something like `total=3604`, a different number on every run, or sometimes an exception.

## B2. `AtomicInteger` instead of `SharedCounter`

Reminder: `AtomicInteger c = new AtomicInteger();` then `c.incrementAndGet()` (safe from any thread) and `c.get()`. No `synchronized` is needed.

**Task.** Implement:
```java
public int countPassedAtomic() throws InterruptedException
```
It returns the same result as Part A method 3, but uses one lambda thread per laboratory, and all threads increment one shared `AtomicInteger`.

Expected: `6` for the sample data, and `2000` for the big system from B1. That's points `i % 100`, so 50 of every 100 pass.

## B3. Generic class `ParallelUtils`

Reminder (generic static method, like `MapUtils` from 6 B):
```java
public static <T> T firstOrNull(List<T> list) { return list.isEmpty() ? null : list.get(0); }
// <T> before the return type declares the type parameter
```
`Predicate<? super T>` means "a condition that can test a T". `Function<? super T, ? extends K>` means "turns a T into a K".

**Task.** Create a class `ParallelUtils` with two static methods. Both split the list into `numThreads` parts the aud way (`chunk = n / numThreads`, and the last thread takes the rest), with one `Thread` per part. If `list` or the function is `null`, or `numThreads < 1`, throw `IllegalArgumentException("bad arguments")`. Both must work when there are more threads than elements.

```java
public static <T> int countIf(List<T> list, Predicate<? super T> condition, int numThreads)
        throws InterruptedException
```
It returns how many elements satisfy `condition`. Use an `AtomicInteger`.

```java
public static <T, K extends Comparable<? super K>> Map<K, Integer> countBy(
        List<T> list, Function<? super T, ? extends K> key, int numThreads) throws InterruptedException
```
It returns, for every key, how many elements produce it, as a `TreeMap` sorted by key. Use a shared `ConcurrentHashMap` + `merge`.

Then in `LabSystem` implement `public Map<String, Integer> passedByStudent() throws InterruptedException`, which returns the number of passed submissions per student, sorted by index. It filters the passed submissions with a stream and then calls `ParallelUtils.countBy` with 2 threads. You must not write any new thread code in this method.

Expected:
```
5
3
{a=3, b=2, c=1}
{5=1, 6=2, 7=2, 9=1}
{221001=3, 221002=1, 221003=2}
IAE: bad arguments
IAE: bad arguments
```

## B4. `ConcurrentHashMap.compute`: the best submission per task

Reminder: `compute(key, (k, old) -> newValue)` runs atomically for that key. `old` is `null` if the key is missing, and whatever the lambda returns gets stored.
```java
map.compute("x", (k, old) -> old == null ? 1 : old * 2);
```

**Task.** Implement:
```java
public Map<String, Submission> topPerTask() throws InterruptedException
```
For each task, it returns the submission with the **highest points**. On a tie, it returns the one with the **smaller student index**. Use one thread per laboratory, all calling `compute` on one shared `ConcurrentHashMap<String, Submission>`. The result is sorted by task.

Expected (T1 is a tie, 95 vs 95, and 221001 wins): `{T1=(221001, 95), T2=(221002, 70)}`

## B5. Producer/consumer with a `BlockingQueue`

Reminder (from Dispatch): `queue.put(x)` adds. `queue.poll(200, TimeUnit.MILLISECONDS)` waits at most 200 ms and returns `null` if nothing arrived, which is a simple way for a consumer to know the work is over.

**Task.** Implement:
```java
public Map<String, Integer> gradeWithQueue(int graders) throws InterruptedException
```
- One **producer** thread puts every submission of every lab into a `LinkedBlockingQueue<Submission>`.
- `graders` **grader** threads repeatedly `poll(200 ms)` from the queue. A `null` means there is no more work, so the grader leaves its loop. For each passed submission, the grader adds 1 to that student in a shared `ConcurrentHashMap`.
- Join the producer and all graders, then return a `TreeMap` copy: passed submissions per student.

Expected for `gradeWithQueue(3)` and `gradeWithQueue(1)` (the same answer, whatever the number of graders):
```
{221001=3, 221002=1, 221003=2}
{221001=3, 221002=1, 221003=2}
```

## B6. `invokeAll`

Reminder: instead of calling `submit` in a loop, build a `List<Callable<T>>` and call `executor.invokeAll(list)`. It runs all of them, **waits for all**, and returns the `List<Future<T>>` **in the same order** as the input list.
```java
List<Callable<Integer>> jobs = List.of(() -> 1 + 1, () -> 2 * 3);
List<Future<Integer>> results = executor.invokeAll(jobs);
results.get(1).get();   // 6
```

**Task.** Implement:
```java
public Map<String, Double> averagePointsInvokeAll() throws InterruptedException, ExecutionException
```
It returns the same result as Part A method 6, but built with one `Callable<Double>` per lab in a list plus `invokeAll`. Keep a second list with the lab names in the same order so you can match each Future to its lab. The result is sorted by lab.

Expected (printed with `%.2f`):
```
LAB117: 71.25
LAB138: 68.33
LAB200: 30.00
```

## B7. Streams: ranked top-N + partitioning

**Task.**
- `public List<String> topStudents(int n)` returns the top `n` students by `totalPointsByStudent()` (Part A method 2): points descending, then index ascending. Each element is formatted as `"<rank>. <index> <points>"`, with the rank starting at 1.
- `public Map<Boolean, Long> partitionByPassed()` returns the number of passed (`true`) and failed (`false`) submissions. Use `Collectors.partitioningBy` with `Collectors.counting()`.

Expected:
```
1. 221001 155
2. 221003 145
3. 221002 110
{false=2, true=6}
```

---

## Full expected output (all TODOs done)
```
== Part A ==
[(221001, 95), (221003, 95), (221001, 80)]
{221001=155, 221002=110, 221003=145, 221004=30}
6
{221001=95, 221002=40, 221003=95, 221004=30}
{T1=5, T2=3}
LAB117: 71.25
LAB138: 68.33
LAB200: 30.00
6
== B1 ==
total=4000 rooms=2
total=8 rooms=3
== B2 ==
6
2000
== B3 ==
5
3
{a=3, b=2, c=1}
{5=1, 6=2, 7=2, 9=1}
{221001=3, 221002=1, 221003=2}
IAE: bad arguments
IAE: bad arguments
== B4 ==
{T1=(221001, 95), T2=(221002, 70)}
== B5 ==
{221001=3, 221002=1, 221003=2}
{221001=3, 221002=1, 221003=2}
== B6 ==
LAB117: 71.25
LAB138: 68.33
LAB200: 30.00
== B7 ==
1. 221001 155
2. 221003 145
3. 221002 110
{false=2, true=6}
```
