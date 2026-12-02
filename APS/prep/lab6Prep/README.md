# APS prep: Lab 6 (hashing / maps, Part B style)

**What this is:** three practice tasks in the style of lab 6A/6B. Each one trains a different answer to the question that was hardest in the lab: *what do I store in the map?*

**Based on:** the hashing week (lecture 07 order: sorting → hashing) and your lab 6A/6B solutions. `java.util` is allowed in labs, so these use `HashMap`. No solutions included.

**Setup:** all three are separate classes in the `lab6Prep` module's `src` folder: `LoginAttempts.java`, `GpuPlacement.java`, `CourseGrades.java`. Paste a starter, fill in the `TODO`s, and right-click the class → Run. Input reading is already written; your job is the map part (declare it, store into it, answer from it). Test cases are hardcoded: `main` prints PASS/FAIL per test, plus expected vs actual on a fail. `in` behaves like `System.in` in the lab, so the code moves to a submission by swapping `new Scanner(input)` for `new Scanner(System.in)` and printing instead of appending to `out`.

---

# 1. Before you code: the four questions

Write the `Map<___, ___>` line **before** any other code. Read the task from the **queries/output** backwards:

| # | Question | Decides |
|---|---|---|
| 1 | What does a query give me? | the **key** |
| 2 | What must I print for it? | the **value** (or what lets you compute it) |
| 3 | Can the data change after it's read? | no → store the result while reading; yes → store raw data, compute at query time |
| 4 | Is a name unique only *within* something? | yes → **nested map**, the outer key is the "something" |

Then match the update words to a method:

| Statement says | Method |
|---|---|
| "replaces", "latest" | `put` / overwrite a field |
| "count", "total", "how many" | `merge(key, 1, Integer::sum)` |
| "best", "highest" | `merge(key, value, Math::max)` |
| "all X of a Y", "group" | `computeIfAbsent(key, k -> new ArrayList<>()).add(x)` |
| key might be missing in a query | `getOrDefault(key, 0)` |

---

# 2. Practice 1: Login attempts (counting)

**Trains:** question 1–2 with a **missing key**, `merge` for counting.

A server logs login attempts. Each log line has a username and a result, `OK` or `FAIL`. For each queried user, print how many failed attempts they have. If a user has **3 or more** failed attempts, also print `LOCKED`. A queried user may not appear in the logs at all; such a user has 0 failed attempts. `OK` attempts do **not** reset the count.

**Input:** N, then N lines `username result`. Then M, followed by M lines, each with a username.

**Output:** for each query, `username failedCount`, followed by ` LOCKED` (with a space before it) if the count is at least 3.

**Example:**
```
6
ana FAIL
bob OK
ana FAIL
ana OK
ana FAIL
bob FAIL
3
ana
bob
ceca
```
```
ana 3 LOCKED
bob 1
ceca 0
```

**Traps:** `ceca` is queried but never logged, so `get` returns `null`; unboxing that `null` into an `int` throws `NullPointerException`. The same user can be queried twice (test 2).

<details><summary>Check your map choice</summary>

`Map<String, Integer>`: username → failed count. Data never changes after the logs, and only FAILs matter, so count while reading. A user with only `OK` lines never gets an entry, so the query needs `getOrDefault(user, 0)`.
</details>

<details><summary>Starter LoginAttempts.java</summary>

```java
import java.util.*;

public class LoginAttempts {

    // each test: { input, expected output }
    static final String[][] TESTS = {
        {"6\nana FAIL\nbob OK\nana FAIL\nana OK\nana FAIL\nbob FAIL\n3\nana\nbob\nceca\n", "ana 3 LOCKED\nbob 1\nceca 0"},
        {"4\nmia FAIL\nmia FAIL\nmia OK\nmia OK\n2\nmia\nmia\n", "mia 2\nmia 2"},
        {"5\nleo FAIL\nleo FAIL\nleo FAIL\nleo FAIL\nzoe OK\n2\nzoe\nleo\n", "zoe 0\nleo 4 LOCKED"},
    };

    // Reading is done; fill in the TODOs. "in" works like System.in in the lab.
    static String solve(String input) {
        Scanner in = new Scanner(input);
        StringBuilder out = new StringBuilder();

        // TODO: declare your map here

        int logCount = Integer.parseInt(in.nextLine().trim());
        for (int logIndex = 0; logIndex < logCount; logIndex++) {
            String[] parts = in.nextLine().trim().split("\\s+");
            String username = parts[0];
            String result = parts[1];          // "OK" or "FAIL"
            // TODO: store
        }

        int queryCount = Integer.parseInt(in.nextLine().trim());
        for (int queryIndex = 0; queryIndex < queryCount; queryIndex++) {
            String username = in.nextLine().trim();
            // TODO: out.append(...).append("\n");
        }

        return out.toString();
    }

    public static void main(String[] args) {
        int passed = 0;
        for (int testIndex = 0; testIndex < TESTS.length; testIndex++) {
            String actual = solve(TESTS[testIndex][0]).trim();
            String expected = TESTS[testIndex][1].trim();
            if (actual.equals(expected)) {
                passed++;
                System.out.println("Test " + (testIndex + 1) + ": PASS");
            } else {
                System.out.println("Test " + (testIndex + 1) + ": FAIL\n  expected:\n" + expected + "\n  got:\n" + actual);
            }
        }
        System.out.println(passed + "/" + TESTS.length + " passed");
    }
}
```
</details>

---

# 3. Practice 2: Placing tasks on GPUs (data changes)

**Trains:** question 3 = **yes**: keep the raw data, compute at query time.

Like lab 6B: each GPU has 16 GB, and each cluster line lists the **occupied** VRAM of its GPUs (at least one GPU per cluster; the number varies). There's no X per cluster. Instead, M operations follow, applied in order:

- `STATUS cluster X`: print the cluster's status for a task needing X GB, with the same rules as 6B: `AVAILABLE` if one GPU has at least X free, else `FRAGMENTED` if the total free is at least X, else `INSUFFICIENT`.
- `PLACE cluster X`: try the GPU with the **most free memory** (if several are tied, the one listed first). If X fits there, increase that GPU's occupied memory by X and print its position, counting from 1. If it doesn't fit, print `WAIT` and change nothing.

A `PLACE` changes the cluster, so later operations on it see the new values.

**Input:** N, then N lines `cluster occupied1 occupied2 ...`. Then M, followed by M lines with operations.

**Output:** one line per operation.

**Example:**
```
2
cuda-0 8 8 8 8
gpgpu-1 0 16 16 16
4
STATUS cuda-0 12
PLACE gpgpu-1 12
STATUS gpgpu-1 12
PLACE cuda-0 8
```
```
FRAGMENTED
1
INSUFFICIENT
1
```

**Traps:** ties go to the **first** GPU, so update the best only on a strictly larger free value (`>`, not `>=`). A task that fills a GPU exactly (free = X) fits (test 3). Positions are 1-based, list indexes are 0-based.

<details><summary>Check your map choice</summary>

`Map<String, List<Integer>>`: cluster → occupied VRAM per GPU. Unlike 6B, `PLACE` changes the numbers, so you can't store a status string up front. The status depends on the current numbers, so compute it inside the operation loop. Update a GPU with `list.set(index, list.get(index) + x)`.
</details>

<details><summary>Starter GpuPlacement.java</summary>

```java
import java.util.*;

public class GpuPlacement {

    // each test: { input, expected output }
    static final String[][] TESTS = {
        {"2\ncuda-0 8 8 8 8\ngpgpu-1 0 16 16 16\n4\nSTATUS cuda-0 12\nPLACE gpgpu-1 12\nSTATUS gpgpu-1 12\nPLACE cuda-0 8\n", "FRAGMENTED\n1\nINSUFFICIENT\n1"},
        {"1\nn1 10 4 4\n5\nPLACE n1 6\nPLACE n1 6\nPLACE n1 7\nSTATUS n1 7\nSTATUS n1 19\n", "2\n3\nWAIT\nFRAGMENTED\nINSUFFICIENT"},
        {"1\nx 16 0\n3\nPLACE x 16\nSTATUS x 1\nPLACE x 1\n", "2\nINSUFFICIENT\nWAIT"},
    };

    // Reading is done; fill in the TODOs. "in" works like System.in in the lab.
    static String solve(String input) {
        Scanner in = new Scanner(input);
        StringBuilder out = new StringBuilder();

        // TODO: declare your map here

        int clusterCount = Integer.parseInt(in.nextLine().trim());
        for (int clusterIndex = 0; clusterIndex < clusterCount; clusterIndex++) {
            String[] parts = in.nextLine().trim().split("\\s+");
            String clusterName = parts[0];
            for (int gpuIndex = 1; gpuIndex < parts.length; gpuIndex++) {
                int occupied = Integer.parseInt(parts[gpuIndex]);
                // TODO: store
            }
        }

        int operationCount = Integer.parseInt(in.nextLine().trim());
        for (int operationIndex = 0; operationIndex < operationCount; operationIndex++) {
            String[] parts = in.nextLine().trim().split("\\s+");
            String operation = parts[0];       // "STATUS" or "PLACE"
            String clusterName = parts[1];
            int requiredMemory = Integer.parseInt(parts[2]);
            if (operation.equals("STATUS")) {
                // TODO: out.append(status).append("\n");
            } else {
                // TODO: place it, out.append(position or "WAIT").append("\n");
            }
        }

        return out.toString();
    }

    public static void main(String[] args) {
        int passed = 0;
        for (int testIndex = 0; testIndex < TESTS.length; testIndex++) {
            String actual = solve(TESTS[testIndex][0]).trim();
            String expected = TESTS[testIndex][1].trim();
            if (actual.equals(expected)) {
                passed++;
                System.out.println("Test " + (testIndex + 1) + ": PASS");
            } else {
                System.out.println("Test " + (testIndex + 1) + ": FAIL\n  expected:\n" + expected + "\n  got:\n" + actual);
            }
        }
        System.out.println(passed + "/" + TESTS.length + " passed");
    }
}
```
</details>

---

# 4. Practice 3: Course grades (nested map)

**Trains:** question 4 = **yes** ("unique within"), plus `merge` with `Math::max`.

Exam results are logged as `course student grade`. A student name is unique **within a course**: `ana` in `aps` and `ana` in `np` are separate records. A student may retake an exam, so the same course+student can appear several times; keep the **best** grade (a lower later grade does not replace it).

Queries are either:
- `course`: print `course studentCount average`, where the average of the students' best grades is printed with exactly 2 decimals.
- `course student`: print `course student bestGrade`.

Every queried course and student exists.

**Input:** N, then N lines `course student grade`. Then M, followed by M query lines.

**Output:** one line per query.

**Example:**
```
5
aps ana 7
aps bob 9
aps ana 9
np ana 6
np ana 10
3
aps
aps ana
np ana
```
```
aps 2 9.00
aps ana 9
np ana 10
```

**Traps:**
- **Integer division:** `sum / count` with two `int`s gives `7` for 15 / 2, not `7.5`. Cast first: `(double) sum / count` (test 3).
- The count is the number of **different** students, not the number of log lines (`ana` in `aps` counts once).

<details><summary>Check your map choice</summary>

`Map<String, Map<String, Integer>>`: course → (student → best grade). Students are unique only within a course, so the course is the outer key. Fill it with `computeIfAbsent(course, k -> new HashMap<>()).merge(student, grade, Math::max)`. For a `course` query, `.size()` gives the count and `.values()` gives the grades to average.

Extra: redo it with a combined key `Map<String, Integer>` (`"aps ana"` → grade). What do you need to add so the `course` query still works? (Compare with the CBHT version of 6A.)
</details>

<details><summary>Starter CourseGrades.java</summary>

```java
import java.util.*;

public class CourseGrades {

    // each test: { input, expected output }
    static final String[][] TESTS = {
        {"5\naps ana 7\naps bob 9\naps ana 9\nnp ana 6\nnp ana 10\n3\naps\naps ana\nnp ana\n", "aps 2 9.00\naps ana 9\nnp ana 10"},
        {"4\nsp marko 10\nsp marko 6\nsp jana 7\nsp ivan 6\n2\nsp\nsp marko\n", "sp 3 7.67\nsp marko 10"},
        {"2\noop a 7\noop b 8\n1\noop\n", "oop 2 7.50"},
    };

    // Reading is done; fill in the TODOs. "in" works like System.in in the lab.
    static String solve(String input) {
        Scanner in = new Scanner(input);
        StringBuilder out = new StringBuilder();

        // TODO: declare your map here

        int resultCount = Integer.parseInt(in.nextLine().trim());
        for (int resultIndex = 0; resultIndex < resultCount; resultIndex++) {
            String[] parts = in.nextLine().trim().split("\\s+");
            String course = parts[0];
            String student = parts[1];
            int grade = Integer.parseInt(parts[2]);
            // TODO: store
        }

        int queryCount = Integer.parseInt(in.nextLine().trim());
        for (int queryIndex = 0; queryIndex < queryCount; queryIndex++) {
            String[] parts = in.nextLine().trim().split("\\s+");
            String course = parts[0];
            if (parts.length == 1) {
                // TODO: out.append(course + " " + studentCount + " " + String.format("%.2f", average)).append("\n");
            } else {
                String student = parts[1];
                // TODO: out.append(course + " " + student + " " + bestGrade).append("\n");
            }
        }

        return out.toString();
    }

    public static void main(String[] args) {
        int passed = 0;
        for (int testIndex = 0; testIndex < TESTS.length; testIndex++) {
            String actual = solve(TESTS[testIndex][0]).trim();
            String expected = TESTS[testIndex][1].trim();
            if (actual.equals(expected)) {
                passed++;
                System.out.println("Test " + (testIndex + 1) + ": PASS");
            } else {
                System.out.println("Test " + (testIndex + 1) + ": FAIL\n  expected:\n" + expected + "\n  got:\n" + actual);
            }
        }
        System.out.println(passed + "/" + TESTS.length + " passed");
    }
}
```
</details>

---

# 5. Common mistakes (from lab 6)

| Symptom | Cause | Fix |
|---|---|---|
| `ArrayIndexOutOfBoundsException: Index 1 out of bounds for length 1` | a loop read the wrong number of lines (6A: catalog loop used `n` instead of `k`), so a count line got parsed as data | check every loop bound against its own count |
| `NullPointerException` on `map.get(...)` | key never inserted (user with no FAILs, typo, trailing space/`\r`) | `getOrDefault`, `trim()` every line |
| Query prints `null` | lookup key has an extra space or `\r` | `in.nextLine().trim()` |
| Values add up instead of replacing | used `merge(..., Integer::sum)` where the task says "replaces" | `put` / assign the field |
