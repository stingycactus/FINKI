# Lab 7 A: Lab submissions (LabSystem)

Students solve programming tasks in the faculty laboratories. Each laboratory keeps its own list of submitted solutions. You need to build a small system that analyses these submissions.

One submission has a **student index**, a **task code** (for example `T1`) and **points** from 0 to 100. A submission is **passed** if it has at least 50 points. A student may submit the same task more than once, and in any laboratory. **Only the best result per task counts.**

The class `Submission` and the method `addSubmission(String room, Submission s)` are already given. Implement the following methods in the class `LabSystem`.

1. `List<Submission> passedSubmissions(String task)`: all passed submissions for the task, sorted by points (highest first), then by index.
2. `Map<String, Integer> totalPointsByStudent()`: for each student, the sum of their best points on every task they submitted. Sorted by index.
3. `int countPassedConcurrently()`: the number of passed submissions. The class `RoomCounter` is given in the code and extends `Thread`. Write its `run` method and use one `RoomCounter` for each laboratory.
4. `Map<String, Integer> bestPointsConcurrently(String task)`: for each student who submitted the task, their best points. Use one thread for each laboratory. All threads write into the same `ConcurrentHashMap`. The result is sorted by index.
5. `Map<String, Integer> countSubmissionsByTask(int numThreads)`: the number of submissions for each task. Use `numThreads` threads, each processing one part of all submissions. The parts are of almost equal size. The result is sorted by task. The method must also work when there are more threads than submissions.
6. `Map<String, Double> averagePointsByRoom()`: for each laboratory, the average points of all its submissions. Use an `ExecutorService`, with one `Callable<Double>` for each laboratory, and `Future`. Sorted by laboratory.
7. `int countPassedWithSharedCounter()`: the same result as method 3, but all threads update one object of the given class `SharedCounter`. Use one thread for each laboratory and `increment()` for every passed submission. Make the class thread-safe with `synchronized`.

## Rules

- Use the **Streams API** in methods 1 and 2, without loops.
- Use **threads** in methods 3, 4, 5 and 7, without `parallelStream()`.
