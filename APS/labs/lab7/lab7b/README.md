# APS: Lab 7, part B (binary trees)

Five tasks on the same binary tree. Each has its own class in `src` that contains only the tree (`BNode` and `BTree`, as static nested classes) and an empty `main`:

| Task | Class |
|---|---|
| 1. Level by level | `LevelByLevel` |
| 2. Strictly increasing | `StrictlyIncreasing` |
| 3. Leaves and one-child nodes | `CountLeavesOneChild` |
| 4. Sorted values | `SortedValues` |
| 5. Path to the main router (your part B task) | `PathToRouter` |

The tasks use the same input format. In every task: the first line is the number of nodes `N`, the second line is the root, and each of the next `N-1` lines is `upper lower side`. Node `lower` is the left child of `upper` if `side` is `L`, or the right child if `side` is `R` (`upper` has always been mentioned before).

---

## Task 1: level by level (names)

A binary tree is given: every node has a unique name, and each node can have a left child, a right child, both, or neither.

The nodes should be printed **level by level**: the root is on level 0, its children are on level 1, their children are on level 2, and so on. Within each level, the nodes are printed from **left to right**.

**Input:** The first line contains the number of nodes `N`, and the second the name of the root. Each of the next `N-1` lines contains `upper lower side`: node `lower` is the left child of node `upper` if `side` is `L`, or the right child if `side` is `R` (`upper` has always been mentioned before). Names are unique.

**Output:** For each level, on its own line, the names of the nodes on that level from left to right, separated by spaces.

**Explanation of the first test case:** The root `A` is alone on level 0: `A`. Its left child is `B` and its right child is `C`: `B C`. `B` has only a left child `D` and `C` has only a right child `E`, and since `B` is left of `C`: `D E`. `D` has only a right child `F`: `F`.

Input:
```
6
A
A B L
A C R
B D L
C E R
D F R
```
Result:
```
A
B C
D E
F
```

---

## Task 2: strictly increasing left to right (integers)

A binary tree is given: every node holds a unique integer, and each node can have a left child, a right child, both, or neither.

The task is to check whether the values are **strictly increasing** when the tree is read **from left to right**. Reading starts at the leftmost node of the tree and ends at the rightmost node. For every node, all nodes in its left subtree come before it, and all nodes in its right subtree come after it.

**Input:** The first line contains the number of nodes `N`, and the second the value of the root. Each of the next `N-1` lines contains `upper lower side`: node `lower` is the left child of node `upper` if `side` is `L`, or the right child if `side` is `R` (`upper` has always been mentioned before). Values are unique.

**Output:** On one line, `YES` if the values are strictly increasing from left to right, or `NO` otherwise.

**Explanation of the first test case:** Reading from left to right gives `1 3 4 6 8 10 14`. It starts at the leftmost node `1` and ends at the rightmost node `14`, and every value is greater than the one before it, so the answer is `YES`.

Input:
```
7
8
8 3 L
8 10 R
3 1 L
3 6 R
10 14 R
6 4 L
```
Result:
```
YES
```

---

## Task 3: leaves and one-child nodes (names)

A binary tree is given: every node has a unique name, and each node can have a left child, a right child, both, or neither.

The task is to find how many nodes have **no children**, and how many nodes have **exactly one child** (on either side).

**Input:** The first line contains the number of nodes `N`, and the second the name of the root. Each of the next `N-1` lines contains `upper lower side`: node `lower` is the left child of node `upper` if `side` is `L`, or the right child if `side` is `R` (`upper` has always been mentioned before). Names are unique.

**Output:** On one line, two numbers separated by a space: the number of nodes with no children, and the number of nodes with exactly one child.

**Explanation of the first test case:** The root `A` has two children, so it isn't counted. `B` has only a left child, `C` only a right child and `D` only a right child: 3 nodes with one child. `E` and `F` have no children: 2 nodes. The answer is `2 3`.

Input:
```
6
A
A B L
A C R
B D L
C E R
D F R
```
Result:
```
2 3
```

---

## Task 4: print all values sorted (integers, unsorted tree)

A binary tree is given: every node holds a unique integer, and each node can have a left child, a right child, both, or neither. The values are **not arranged in any particular order** in the tree.

The task is to print all values from the tree in **increasing order**.

**Input:** The first line contains the number of nodes `N`, and the second the value of the root. Each of the next `N-1` lines contains `upper lower side`: node `lower` is the left child of node `upper` if `side` is `L`, or the right child if `side` is `R` (`upper` has always been mentioned before). Values are unique.

**Output:** On one line, all values from the tree in increasing order, separated by spaces.

**Explanation of the first test case:** The tree holds the values `8, 15, 3, 1, 20` and `6`. Sorted from smallest to largest, they are `1 3 6 8 15 20`.

Input:
```
6
8
8 15 L
8 3 R
15 1 L
3 20 R
1 6 R
```
Result:
```
1 3 6 8 15 20
```

---

## Task 5: path to the main router (data centre network, names)

A data centre network is organised hierarchically: the main (core) router is at the top, at most two devices (left and right) can be connected under each device, and devices with nothing connected under them are servers.

When a server sends data out of the data centre, the data goes up device by device to the main router. For each of Q requests (a device name), print how many hops it is to the main router and which devices the data passes through.

**Input:** The first line contains the number of devices N. The second line contains the name of the main router. Each of the next N-1 lines contains `upper lower side`: device `lower` is connected under device `upper`, on the left (`L`) or right (`R`) side. Device `upper` has always been mentioned before. Device names are unique (no spaces). Then the number of requests Q is given, followed by Q lines, each with one device name.

**Output:** For each request, on its own line: the number of hops to the main router, then the names of the devices on the path, starting with the given device and ending with the main router, all separated by spaces.

**Explanation of the first test case:** From `H` the data goes to `I`, then `G`, then `F`: that is 3 hops, so print `3 H I G F`. From `E` it goes to `D`, then `F`: `2 E D F`. The main router `F` itself is 0 hops away: `0 F`.

**Example:**

```
input:              output:
10                  3 H I G F
F                   2 E D F
F D L               0 F
D B L
B A L
B C R
D E R
F G R
G I R
I H L
I J R
3
H
E
F
```
