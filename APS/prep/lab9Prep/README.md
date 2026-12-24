# APS prep: Lab 9 (Graphs, part B)

**The lab:** part B had at least two versions, both about a network of `N` routers and `M` two-way links.
- **Failing router:** router `R` goes down. How many routers are in the largest cluster that's left? (DFS)
- **Hop limit:** a packet can make at most `K` hops. Which router reaches the most other routers? (BFS)

Here you build both, in 8 small steps, with different stories: **islands and ferry lines** for the first, **metro stations and tickets** for the second. Steps 5 and 8 are complete mock labs with the same input format as the real ones.

**Based on:** aud 10 (`10_Grafovi_Voved_EN.pdf`), mainly recursive DFS (slide 38), BFS (slide 51) and Problem 2 (slides 52 to 56). What the lab needs beyond the aud is marked **not in aud**.

**How each step works:** read the solved example, run it, then write the exercise right under it. The exercise is always 80 to 90% the same as the example, and "What changes" tells you the rest.

**Setup:** module `prep\lab9Prep`, one class per step in `src`. The solved example is already in the class and works. Your method has a `// TODO` and returns a placeholder, so everything compiles from the start. The expected output is the comment next to each `println`.

| Step | Class | You write | Time |
|---|---|---|---|
| 1 | `Step1ReadGraph` | reading a two-way graph | 10 min |
| 2 | `Step2MostNeighbors` | best vertex with a tie rule | 5 min |
| 3 | `Step3GroupSize` | DFS that returns a count | 15 min |
| 4 | `Step4LargestGroup` | largest group in the graph | 10 min |
| 5 | `Step5ClosedPort` | **mock lab 1** (failing router) | 10 min |
| 6 | `Step6Distances` | BFS with distances | 15 min |
| 7 | `Step7StopLimit` | BFS that stops after K | 10 min |
| 8 | `Step8BestStation` | **mock lab 2** (hop limit) | 10 min |
| Lab | your own empty classes | both real tasks from scratch | 30 min |

**The map used in every step** (draw it once on paper):

```
0 --- 1      5 --- 6      7
|     |
2 --- 3 --- 4
```

As input: `8` vertices, `6` lines, then `0 1`, `0 2`, `1 3`, `2 3`, `3 4`, `5 6`. Vertex 7 has no lines at all.

---

# Step 1. Read the graph (`Step1ReadGraph`)

**New here**
- The vertices are numbers `0` to `N-1`, so you don't need the aud's `Map<T, Set<T>>`. A `List<List<Integer>>` does the same job: the **index** is the vertex, and `graph.get(3)` is the list of neighbors of 3.
- First add `N` empty lists, then read the lines. Otherwise `graph.get(0)` throws `IndexOutOfBoundsException`.
- The tests are strings: `new Scanner("8\n6\n0 1...")`. In the lab you only change that to `new Scanner(System.in)`.

**Solved example:** the lines are one-way. `0 1` means you can go from 0 to 1, but not back.

```java
static List<List<Integer>> readOneWay(Scanner scanner) {
    int vertexCount = scanner.nextInt();
    int edgeCount = scanner.nextInt();

    List<List<Integer>> graph = new ArrayList<>();
    for (int vertex = 0; vertex < vertexCount; vertex++) {
        graph.add(new ArrayList<>());          // an empty neighbor list for every vertex
    }

    for (int edge = 0; edge < edgeCount; edge++) {
        int from = scanner.nextInt();
        int to = scanner.nextInt();
        graph.get(from).add(to);
    }
    return graph;
}
```

Output: `[[1, 2], [3], [3], [4], [], [6], [], []]`. Read it as: 0 goes to 1 and 2, 1 goes to 3, and so on.

**Exercise 1:** write `readGraph`, where the lines are **two-way**.

*What changes:* each line has to end up in two lists instead of one.

```
[[1, 2], [0, 3], [0, 3], [1, 2, 4], [3], [6], [5], []]
```

Check it against the drawing: 3 has neighbors 1, 2 and 4. If your output looks like the solved example's, you only added one direction.

---

# Step 2. Pick the best vertex (`Step2MostNeighbors`)

From here on `readGraph` is given in every class. Compare it with yours.

**New here** (not in aud)
- Keep two variables: the best **vertex** and the best **count**.
- The tie rule is just the comparison sign. You go from 0 upwards, so with `<` or `>` the first one stays (smallest number), and with `<=` or `>=` a later one replaces it (largest number).

**Solved example:** the island with the **fewest** ferry lines. On a tie, the **largest** number.

```java
static int fewestNeighbors(List<List<Integer>> graph) {
    int bestVertex = 0;
    int bestCount = Integer.MAX_VALUE;
    for (int vertex = 0; vertex < graph.size(); vertex++) {
        int neighborCount = graph.get(vertex).size();
        if (neighborCount <= bestCount) {      // <= lets a later vertex win a tie
            bestCount = neighborCount;
            bestVertex = vertex;
        }
    }
    return bestVertex;
}
```

Output: `7` for the map, and `3` for the line `0 - 1 - 2 - 3` (0 and 3 both have one neighbor).

**Exercise 2:** write `mostNeighbors`: the **most** lines, and on a tie the **smallest** number.

*What changes:* the comparison sign, and the starting value of `bestCount` (it must be lower than any real count).

```
3
1       (1 and 2 tie with two neighbors each)
```

---

# Failing router (steps 3 to 5)

# Step 3. DFS that returns a number (`Step3GroupSize`)

**New here**
- It's the recursive DFS you know. Instead of printing, every call **returns** a result for itself plus everything it reached. Same idea as `sumValues` and `countNodes` on trees in lab 7.
- In a tree you stopped at `null`. Here `visited` does the stopping.

**Solved example:** each island has some residents. How many people live on all the islands you can reach from `current`, including `current`?

```java
static int totalResidents(int current, List<List<Integer>> graph, int[] residents, Set<Integer> visited) {
    visited.add(current);
    int total = residents[current];                    // this island
    for (int neighbor : graph.get(current)) {
        if (!visited.contains(neighbor)) {
            total += totalResidents(neighbor, graph, residents, visited);   // plus what the neighbor found
        }
    }
    return total;
}
```

Residents are `10 20 30 40 50 60 70 80` for islands 0 to 7. Trace from island 0:

```
totalResidents(0)               starts with 10
   totalResidents(1)            starts with 20
      totalResidents(3)         starts with 40
         totalResidents(2)      returns 30    (0 and 3 are already visited)
         totalResidents(4)      returns 50    (3 is already visited)
      returns 40 + 30 + 50 = 120
   returns 20 + 120 = 140
   neighbor 2 is already visited, skip it
returns 10 + 140 = 150
```

Output: `150` from island 0, `130` from island 5.

**Exercise 3:** write `groupSize`: **how many islands** you can reach from `current`, including `current`.

*What changes:* what one island adds to the total. The `residents` parameter is gone.

```
5
2
1
```

**Break it on purpose:**
1. Drop the `+=` and just call `groupSize(...)`. You get `1 1 1`: the recursion runs, but you throw its answers away.
2. Remove the `if (!visited.contains(neighbor))`. You get a `StackOverflowError`, because 0 and 1 keep calling each other.

---

# Step 4. Go through all groups (`Step4LargestGroup`)

**New here** (not in aud)
- One DFS only finds the group of its start. To find every group, loop over all vertices and start a DFS from each one that isn't visited yet.
- Each time you start a DFS from this loop, you've found a **new group**.
- There is **one** `visited` set for the whole loop, created before it.

**Solved example:** how many separate groups are there?

```java
static int countGroups(List<List<Integer>> graph) {
    Set<Integer> visited = new HashSet<>();   // one set, shared by all the DFS calls
    int groups = 0;
    for (int start = 0; start < graph.size(); start++) {
        if (!visited.contains(start)) {       // not in any group we already walked
            markGroup(start, graph, visited); // plain DFS, marks the whole group
            groups++;
        }
    }
    return groups;
}
```

On the map: start 0 marks 0, 1, 2, 3, 4. Then 1 to 4 are skipped. Start 5 marks 5 and 6. 6 is skipped. Start 7 marks itself. Output: `3`.

**Exercise 4:** paste your `groupSize` from Step 3, then write `largestGroup`: the size of the largest group.

*What changes:* instead of adding 1 for each group, get its size and keep the biggest one (`Math.max`).

```
5
3       (second map: groups 0-1, 2-3-4 and 5, so the largest is not the first)
```

**Break it on purpose:** in `countGroups`, move `new HashSet<>()` inside the loop. It prints `8` and `6` instead of `3` and `3`, because every island looks new.

---

# Step 5. One vertex fails: mock lab 1 (`Step5ClosedPort`)

**New here** (not in aud)
- You don't have to delete anything from the graph. Put the closed vertex in `visited` **before** the loop. The loop never starts from it, and the DFS never steps on it, so nothing can pass through.

**Solved example:** how many groups are left when island `closed` shuts its port?

```java
static int countGroupsWithout(List<List<Integer>> graph, int closed) {
    Set<Integer> visited = new HashSet<>();
    visited.add(closed);                      // the only new line compared to countGroups
    int groups = 0;
    for (int start = 0; start < graph.size(); start++) {
        if (!visited.contains(start)) {
            markGroup(start, graph, visited);
            groups++;
        }
    }
    return groups;
}
```

Closing 3 leaves `{0,1,2}`, `{4}`, `{5,6}`, `{7}`, so the output is `4`. Closing 7 leaves `2` groups.

**Exercise 5, mock lab 1:**

> There are N islands, numbered 0 to N-1, connected by M ferry lines that run in both directions. A storm closes the port on island P, so no ferry can arrive there, leave from there or pass through it. The other islands split into groups that can still reach each other. Print how many islands the largest group has.
>
> **Input:** N, then M, then M lines with two islands each, and P on the last line.
> **Output:** one number, the size of the largest group.

Write `solve(Scanner scanner)`: read the graph with `readGraph`, read `P`, and return the answer. Paste `groupSize` from Step 3 first.

*What changes:* the example's `visited.add(closed)` goes into your Step 4 solution.

```
3       closed 3
5       closed 7
4       closed 0: 1, 2, 3 and 4 still hold together
1       star with the middle closed
0       the only island is closed
```

If the first line says `5`, the closed island isn't in `visited`.

---

# Hop limit (steps 6 to 8)

# Step 6. BFS with distances (`Step6Distances`)

**New here** (aud 10, Problem 2)
- BFS reaches the closest vertices first, so the first time it reaches a vertex is also the shortest way there.
- `int[] distance` replaces `visited`. `-1` means "not visited yet", so `distance[neighbor] == -1` does the same job as `!visited.contains(neighbor)`. The aud uses a `Map<T, Integer>` for this, because its vertices are strings.
- A neighbor is one stop further than the vertex you came from: `distance[current] + 1`.

**Solved example:** the number of stops from `start` to every station.

```java
static int[] distancesFrom(List<List<Integer>> graph, int start) {
    int[] distance = new int[graph.size()];
    Arrays.fill(distance, -1);                // -1 = not visited yet
    Queue<Integer> queue = new ArrayDeque<>();
    distance[start] = 0;
    queue.add(start);

    while (!queue.isEmpty()) {
        int current = queue.poll();
        for (int neighbor : graph.get(current)) {
            if (distance[neighbor] == -1) {
                distance[neighbor] = distance[current] + 1;
                queue.add(neighbor);
            }
        }
    }
    return distance;
}
```

Trace from station 0:

| poll | gets a distance | queue after |
|---|---|---|
| (start) | 0 is 0 | 0 |
| 0 | 1 is 1, 2 is 1 | 1, 2 |
| 1 | 3 is 2 | 2, 3 |
| 2 | nothing new | 3 |
| 3 | 4 is 3 | 4 |
| 4 | nothing new | empty |

Output: `[0, 1, 1, 2, 3, -1, -1, -1]`. Stations 5, 6 and 7 stay `-1` because there's no way to get there.

**Exercise 6:** write `fewestStops(graph, start, end)`: the fewest stops between two stations, or `-1` if there's no way. Write the BFS again yourself instead of calling `distancesFrom`, because you need it in your fingers for Step 7.

*What changes:* you can return as soon as you `poll` the `end` station. If the queue runs empty first, there's no way to get there.

```
3
2
-1
0       (start and end are the same station)
```

---

# Step 7. Stop after K (`Step7StopLimit`)

**New here** (not in aud)
- When you poll a station that is already `stops` away, the ticket is used up. `continue` skips its neighbors, so BFS never goes further than the limit.

**Solved example:** how many stations are **exactly** `stops` stops away from `start`?

```java
while (!queue.isEmpty()) {
    int current = queue.poll();
    if (distance[current] == stops) {
        count++;
        continue;                             // the ticket ends here: don't look at the neighbors
    }
    for (int neighbor : graph.get(current)) {
        if (distance[neighbor] == -1) {
            distance[neighbor] = distance[current] + 1;
            queue.add(neighbor);
        }
    }
}
return count;
```

The lines before the loop are the same as in Step 6, plus `int count = 0;`. Output: `1` from station 0 with 2 stops (station 3), and `2` from station 1 (stations 2 and 4).

**Exercise 7:** write `countWithin(graph, start, stops)`: how many **other** stations are **at most** `stops` stops away.

*What changes:* where you count. Every station that gets a distance is one you reached. The start got its `0` before the loop, so it isn't counted.

```
3
4
4       (limit 100: 5, 6 and 7 are still unreachable)
0
0       (limit 0)
```

**Break it on purpose:** remove the `if` with `continue`. The first line becomes `4` instead of `3`, because the limit is gone.

---

# Step 8. Try every start: mock lab 2 (`Step8BestStation`)

**New here** (not in aud)
- To compare starts, run a **new BFS for each one**. The `distance` array is created inside the method, so every BFS starts clean.
- Then it's Step 2 again: keep the best vertex and the best count, and pick the sign for the tie rule.

**Solved example:** which station has the most stations **exactly** `stops` stops away? On a tie, the **largest** number.

```java
static int bestExactly(List<List<Integer>> graph, int stops) {
    int bestStation = 0;
    int bestCount = -1;
    for (int start = 0; start < graph.size(); start++) {
        int count = countExactly(graph, start, stops);   // a new BFS for every start
        if (count >= bestCount) {                        // >= : a later station wins a tie
            bestCount = count;
            bestStation = start;
        }
    }
    return bestStation;
}
```

With 2 stops, stations 1, 2 and 4 each have two stations exactly 2 stops away. Output: `4`.

**Exercise 8, mock lab 2:**

> A metro has N stations, numbered 0 to N-1, and M direct lines that run in both directions. A ticket is valid for at most K stops. Find the station from which you can reach the most other stations with one ticket. If several stations are equally good, print the one with the smallest number.
>
> **Input:** N, then M, then M lines with two stations each, and K on the last line.
> **Output:** the number of the station.

Write `solve(Scanner scanner)`. Paste `countWithin` from Step 7 first.

*What changes:* the counting method, the tie rule, and reading `K` after the graph.

```
1       ticket for 2 stops: 1, 2 and 3 all reach four stations
3       ticket for 1 stop: the station with the most neighbors, as in Step 2
0       ticket for 0 stops: everyone ties with zero
2       second map
```

If you get `3 3 7 4`, you kept the example's `>=`.

---

# The lab

Now both real tasks, each in a new empty class, without looking at your steps. Read with `new Scanner(System.in)` and type the input in the Run console.

## Failing router

There are N routers, numbered 0 to N-1, connected by M two-way links. Router R fails, and the network splits into clusters that aren't connected to each other. Print the number of routers in the largest cluster. Input: N, M, M lines with pairs of connected routers, then R.

This text comes from a classmate's description, so read the real one carefully in case the input order is different.

| Input | Output |
|---|---|
| `5` / `4` / `0 1` / `1 2` / `2 3` / `2 4` / `1` | `3` |
| same links, R = `0` | `4` |
| same links, R = `2` | `2` |
| `4` / `0` / `2` (no links) | `1` |
| `5` / `5` / `0 1` / `1 2` / `2 3` / `3 4` / `4 0` / `2` (a ring) | `4` |

**Build order:** read the graph (1), DFS that returns a size (3), mark R as visited (5), loop and keep the largest (4), print.

## Hop limit

There are N routers, numbered 0 to N-1, connected by M undirected links. A packet can make at most K hops (its TTL), so it reaches every router at distance K or less. Find the router that reaches the most other routers. On a tie, print the smallest number. Input: N, M, M lines with pairs, then K.

| Input | Output |
|---|---|
| `5` / `4` / `0 1` / `1 2` / `1 3` / `3 4` / `1` | `1` |
| same links, K = `2` | `1` |
| same links, K = `0` | `0` |
| same links, K = `10` | `0` |
| `5` / `4` / `0 1` / `1 2` / `2 3` / `3 4` / `2` | `2` |
| `6` / `4` / `0 1` / `2 3` / `3 4` / `4 5` / `1` | `3` |

**Build order:** read the graph (1), BFS with distances (6), stop at K and count (7), loop over every start with `>` (8), print.

## Common mistakes

- `IndexOutOfBoundsException` on `graph.get(...)`: the empty lists weren't added before reading the links.
- Groups come out too small, or the wrong router wins: the link was added in one direction only.
- Every group has size 1: the result of the recursive call isn't added (`size += ...`).
- The answer ignores R: `visited.add(R)` is missing, or it comes after the loop.
- Largest number instead of smallest on a tie: `>=` instead of `>`.
- The counts in Step 7 are one too high: you counted the start as well.
- `StackOverflowError` even though the `visited` check is there: the recursion is too deep. A chain of 5,000 vertices was enough in my test, 1,000 was fine. Count the group with BFS instead: same `visited`, and `size++` for every `poll`.

**Modern:** `boolean[] visited` with `if (!visited[neighbor])` is faster than a `Set<Integer>` when the vertices are 0 to N-1. `ArrayDeque` is the usual choice for a queue today, and the aud's `LinkedList` works the same way.

Sources: aud 10 "Introduction to Graphs", the hop limit task text, and a classmate's description of the failing router task.
