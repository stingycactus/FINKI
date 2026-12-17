# Lab 7 B: LabSystem, part B (reconstructed from memory)

> Reconstructed after the lab from what was remembered. Class/method names, the `Statistics` fields and the exact grouping of method 2 are best guesses; the required techniques match the real task.

**Important:** Continue working on your Part A solution. All existing functionality must preserve its original behavior.

---

## 1. Class `Statistics` (given)

The class `Statistics` is given with four fields: the number of submissions (`total`), the number of passed submissions (`passed`), the sum of all points (`sum`) and the highest points (`max`).

- Make the method `public void record(Submission s)` thread-safe using a `ReentrantLock`. It updates all four fields for one submission.
- Implement the four getters `public int getTotal()`, `public int getPassed()`, `public int getSum()` and `public int getMax()`.

In `LabSystem` implement:

```java
public Statistics statisticsConcurrently() throws InterruptedException
```

Creates one `Statistics` object and uses **one thread per laboratory**. Every thread calls `record` for each submission of its laboratory. Returns the filled `Statistics` object.

---

## 2. Students with at least one passed submission

```java
public Map<String, Integer> studentsWithPassByRoom() throws InterruptedException, ExecutionException
```

For each laboratory, returns the number of **different** students who have at least one passed submission in it. A student is counted only once, no matter how many passed submissions they have (e.g. a student with 40 and then 70 points counts once; another passed submission by the same student does not count again).

Use an `ExecutorService` with **one `Callable<Integer>` per laboratory**, started with `submit`. Store the `Future` objects in a map and read the results with `get()`. The result is sorted by laboratory.

---

## 3. Best student per task

For each task, the best student is the one with the **highest points** on that task (only their best submission counts). On equal points, the student with the **smaller index** is chosen. The method returns a map `task -> index of the best student`, sorted by task.

```java
public Map<String, String> bestStudentPerTask(int numThreads) throws InterruptedException
```

Split all submissions into `numThreads` parts of almost equal size (the last part takes the rest). Use an `ExecutorService` with `numThreads` threads and submit **one task per part**. All tasks write into the same concurrent map. The method must also work when there are more threads than submissions.

---

## Test (Part A sample data)

```java
Statistics st = system.statisticsConcurrently();
System.out.printf("total=%d passed=%d sum=%d max=%d%n", st.getTotal(), st.getPassed(), st.getSum(), st.getMax());
System.out.printf("%s%n", system.studentsWithPassByRoom());
System.out.printf("%s%n", system.bestStudentPerTask(3));
System.out.printf("%s%n", system.bestStudentPerTask(20));
```

Expected output:

```
total=8 passed=6 sum=520 max=95
{LAB117=2, LAB138=2, LAB200=0}
{T1=221001, T2=221002}
{T1=221001, T2=221002}
```

The solution is in `src/LabSystem7B.java` (best-per-task done as `task -> (student -> best points)` with `computeIfAbsent` + `merge`, then the max per task).
