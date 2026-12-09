# APS: Lab 7, part A (campus network, `TreeInfo`)

## The task (verbatim)

A campus network is organised hierarchically: the main router is at the top, and any number of other devices can be connected under each device.

Before maintenance on a device, the administrator wants to know:
1. how many hops the device is from the main router (the router itself is 0),
2. how many devices will be left without network if the device is switched off (the device itself and all devices connected under it, directly or indirectly),
3. how many hops it is from the device to the farthest device under it (0 if nothing is under it).

Q such requests are given.

**Input:** The first line contains the number of devices N, and the second the name of the main router. Each of the next N-1 lines contains `upper lower`: device `lower` is connected under device `upper` (which has always been mentioned before). Then the number of requests Q is given, followed by Q lines, each with one device name. Names are unique.

**Output:** For each request, on its own line, three numbers separated by spaces: the number of hops from the main router, the number of devices left without network, and the number of hops to the farthest device under it.

**Explanation of the first test case:** Router Koren is 0 hops away, if it is switched off the whole network of 7 devices goes down, and the farthest device under it is F, 3 hops down: `0 7 3`. A is 1 hop away, under it are C, E and (through C) F, 4 devices including itself, and F is 2 hops below it: `1 4 2`. F is 3 hops away with nothing under it: `3 1 0`. B is 1 hop away and only D is under it: `1 2 1`.

**Example**

Input:
```
7
Koren
Koren A
Koren B
A C
B D
A E
C F
4
Koren
A
F
B
```
Result:
```
0 7 3
1 4 2
3 1 0
1 2 1
```

---

## What this really is

The tree is the same idea as part B, but it is a **general tree**: a node can have any number of children, not just left and right. Your three numbers are three classic tree measures:

| Number | Name | Direction | Technique |
|---|---|---|---|
| hops from the router | **depth** of the node | go **up** | loop with `tree.parent(...)` |
| devices left without network | **size of the subtree** | go **down** | recursion (like `countNodes`) |
| hops to the farthest device under it | **height** of the node | go **down** | recursion (like depth, with `max`) |

The picture for the example (Koren is the root):
```
        Koren
        /    \
       A      B
      / \      \
     C   E      D
     |
     F
```

## What the starter gives you (don't change it)

The file already has `Tree`, `SLLTree` and `main` that builds the tree and reads the Q names. Your code goes at `// vashiot kod ovde`, inside the loop over requests, where you already have `node` for the current device.

How `SLLTree` stores children: each node has `firstChild` and `sibling`. The children of one node form a little linked list (like an SLL) hanging off `firstChild`. You don't have to touch that, because the interface gives you:

```java
tree.parent(node)         // parent node, or null for the root
tree.children(node)       // Iterator over the children's NAMES (values), not nodes
node.getElement()         // the name stored in the node
```
and `main` already keeps `nodes`, a `Map<String, Tree.Node<String>>` from name to node. So **name -> node** is `nodes.get(name)`. That is how you go from a child's name (what the iterator returns) back to the child's node.

## Plan: three small methods

Write each as its own `static` method above `main`, then call all three in the request loop and print the results.

### 1. Depth: go up
Start at `node`, and as long as the parent is not `null`, move up one and count. The count when you stop is the depth.
- Root: no parent, so the answer is 0.
- Test it by hand: for `F`, the chain is F, C, A, Koren, which is 3 steps.

### 2. Subtree size: go down (recursion)
Same shape as `countNodes` from part B:
- this node counts as **1**,
- plus the size of every child's subtree.

The children are not `left` and `right` but a list, so you need a **loop over the children** inside the method: `Iterator<String> it = tree.children(node); while (it.hasNext()) { ... nodes.get(it.next()) ... }`. A leaf has no children, so the loop does nothing and the answer is 1. You don't need a separate base case with `null` as in the binary version.

### 3. Height: go down (recursion)
The farthest device under a node is the best of its children, plus one hop to reach that child:
- a node with no children has height **0**,
- otherwise, height = **1 + the biggest height among its children**.

Use a variable like `best = 0`, loop over the children, and do `best = Math.max(best, 1 + height(child))`. Because `best` starts at 0, a leaf automatically returns 0.

### 4. Put it together
Inside the loop over requests, print the three numbers with a single `System.out.println(depth + " " + size + " " + height);`. The methods need `tree` and `nodes`, so pass them as parameters (or make them `static` fields in `TreeInfo`).

## The bug in the first attempt

`while (pointer != null || pointer != node)` is always true (a value can't be both `null` and `node`), so it never ends. You don't need to search from the root at all: you already have `node`. Depth goes **up** from `node`, and size and height go **down** from `node`.

## Hand check on the example

| Query | depth | size | height |
|---|---|---|---|
| Koren | 0 | 7 | 3 |
| A | 1 | 4 | 2 |
| F | 3 | 1 | 0 |
| B | 1 | 2 | 1 |

Walk through `A` by hand once: size is 1 (A) plus C's subtree (C and F = 2) plus E's subtree (1) = 4. Height is 1 + max(height(C), height(E)) = 1 + max(1, 0) = 2.

## Extra tests

I ran a reference solution on these.

| Input (lines separated by `/`) | Expected |
|---|---|
| `1 / A / 1 / A` | `0 1 0` |
| `3 / A / A B / B C / 3 / C / B / A` | `2 1 0`, `1 2 1`, `0 3 2` |
| `5 / R / R X / R Y / R Z / Y W / 3 / R / Y / Z` | `0 5 2`, `1 2 1`, `1 1 0` |

(Type each part after a `/` on its own line. The first row is a single device, so there are no `upper lower` lines. The third has a node with three children.)

## Common mistakes

- **Infinite loop** or `NullPointerException` while going up: stop when `tree.parent(pointer) == null`, before you call `parent` on the root's `null`.
- **Size off by one:** forgetting the `1` for the node itself.
- **Height off by one:** returning the number of nodes on the path instead of the number of hops (hops are one fewer). A leaf must be 0.
- **Only the first child counted:** the iterator must be looped with `while (it.hasNext())`, not called once.
- **Using `==` on names:** `String` values should be compared with `.equals`. You don't compare names in this task, but keep it in mind.
