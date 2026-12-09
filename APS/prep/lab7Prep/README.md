# APS prep: Binary tree lab (part B)

**The lab:** four tasks on a binary tree that you build from input (`upper lower side`, side = `L` or `R`):
1. print the nodes level by level (String names);
2. print `YES` if the left-to-right order is strictly increasing, else `NO` (ints);
3. print how many nodes are leaves and how many have exactly one child (String names);
4. print all values in increasing order (ints, tree not sorted).

All four reuse the same starter (`BNode`, `BTree`, `main` that builds the tree). Only the code at `// your code here` changes.

**Based on:** aud 08 (`08_Hierarhiski_Strukturi_Drva_EN.pdf`, binary tree slides and Problems 3 to 7) and the lecture `APS_09_Hierarhiski_Strukturi_Drva_EN.pdf`. Queues come from aud 05 (`java.util.ArrayDeque` is allowed). Aud-only material that the four tasks don't need is in **Extras** at the end.

**How to use this:** one IntelliJ module, one class per exercise or task, each with its own `main` (class name suggested next to each one). The class files are already created for you in `src` (BNode and BTree pasted in as static nested classes, see "Module setup"); open the one named next to each section. Each section has a solved example you read and run, then an **Exercise** you write yourself. Expected outputs are given so you can self-check. No input files: tests are hardcoded strings.

## Module setup (paste the starter into each class)

Each exercise or task is its own class, and you paste the starter (`BNode`, `BTree`) into it. If those two classes sit at the top level of several files in the same package, IntelliJ reports **"Duplicate class: BNode"**. Two fixes:
- **Static nested classes (recommended):** paste `BNode` and `BTree` *inside* your class, each marked `static`:
```java
public class TreeBasics {
    static class BNode<E> { /* starter body */ }
    static class BTree<E> { /* starter body */ }

    public static void main(String[] args) { ... }
}
```
  The starter's `static int LEFT = 1;` inside `BNode` is fine in a static nested class.
- **One package per file:** put each class in its own package (`package tree1;`, `package tree2;`, ...) and keep `BNode` and `BTree` top-level.

`buildTree` (1.2) is also pasted into each class that needs it, as a `static` method of that class.

Suggested classes, in order: `TreeBasics`, `TreeFromInput`, `TreeRecursion`, `Traversals`, `PreviousValue`, `LevelOrder`, then `LabCountLeaves`, `LabSortedValues`, `LabIncreasing`, `LabLevels`, then `Extras` (one class, or one per item).

---

# 1. Concepts

## 1.1 What a binary tree is (aud 08, lecture slides "Binary tree"), class `TreeBasics`

- `SLLNode` has `info` and `succ` (one next). `BNode` has `info`, `left`, `right`, so it forks. `parent` is the way back up, like `pred` in a DLL.
- The first node is the **root** (like `first` in a list). A node with no children is a **leaf**: `left == null && right == null`.
- Each child is itself the root of a smaller tree (a **subtree**). This is what makes recursion natural.
- **Level** = distance from the root (root is level 0 in this lab). **Depth** of a node = path length from the root.
- `addChild(node, where, elem)` makes a new `BNode` with `parent = node` and hangs it on `node.left` or `node.right`. It returns `null` if that side is taken. `BNode.LEFT` and `BNode.RIGHT` are just labels.

```
        10
      /    \
     5      20
    / \       \
   3   7       30
      /
     6
```

**Exercise** (class `TreeBasics`, file already in `src`):
1. Build the tree above by hand: `tree.makeRoot(10);` then `addChild(tree.root, BNode.LEFT, 5)` and so on. Keep the returned node in a variable when you need to add children under it.
2. Print `tree.root.left.info`, `tree.root.right.left` and `tree.root.left.right.left.parent.info`.

```
5
null
7
```

(`tree.root.right.left` is `null`: 20 has no left child. Java prints `null`.)


## 1.2 The starter `main` (building from input), class `TreeFromInput`

- Input: `N`, the root value, then `N-1` lines `upper lower side`.
- `HashMap nodes` maps a value to its `BNode`, so `nodes.get(upper)` finds the parent immediately.
- Each new node is put in the map too, because it can be an `upper` later.
- The lab uses `String` names in tasks 1 and 3 and `Integer` values in tasks 2 and 4. For ints use `BTree<Integer>`, `Map<Integer, BNode<Integer>>` and `sc.nextInt()`. The side stays `sc.next()`.
- **Modern:** wrap the building in a method that takes the input text, so you can test several trees without typing:

```java
static BTree<Integer> buildTree(String input) {
    Scanner sc = new Scanner(input);
    BTree<Integer> tree = new BTree<>();
    Map<Integer, BNode<Integer>> nodes = new HashMap<>();
    int nodeCount = sc.nextInt();
    int rootValue = sc.nextInt();
    tree.makeRoot(rootValue);
    nodes.put(rootValue, tree.root);
    for (int lineIndex = 1; lineIndex < nodeCount; lineIndex++) {
        int upper = sc.nextInt(), lower = sc.nextInt();
        String side = sc.next();
        int where = side.equals("L") ? BNode.LEFT : BNode.RIGHT;
        nodes.put(lower, tree.addChild(nodes.get(upper), where, lower));
    }
    return tree;
}
```

**Exercise:** (class `TreeFromInput`; paste `buildTree` into it as a static method)
1. Add `buildTree` to `TreeFromInput` (copy the snippet above, or write it yourself first) and replace the hand-built tree with `buildTree("7\n10\n10 5 L\n10 20 R\n5 3 L\n5 7 R\n7 6 L\n20 30 R")`. Print the same three things as 1.1. Same output as before.
2. Break it on purpose: change `10 20 R` to `10 20 L` (10's left child 5 is already there). `addChild` does **not** overwrite: it returns `null`, and `20` goes into the map with a `null` node. Nothing crashes on that line. The crash comes later, at `20 30 R`: `nodes.get(20)` is `null`, so `addChild(null, ...)` reads `node.right` on `null` and throws `NullPointerException`. This is what a bad input line looks like: the error shows up lines after the actual mistake.

**From here on, `tree1` is this 7-node tree.**


## 1.3 Recursion on a tree (aud 08 Problems 4, 5, 6), class `TreeRecursion`

Write one method that handles one node and calls itself on both children. `null` is the base case: an empty subtree.

```java
static int countNodes(BNode<Integer> node) {
    if (node == null) return 0;                       // base case
    return 1 + countNodes(node.left) + countNodes(node.right);
}
```

Read it as: "a tree has 1 (this node) plus however many nodes the left subtree has plus the right subtree". Without the `null` check you'd get `NullPointerException` on every leaf, since `leaf.left` is `null`.

Solved example output on `tree1`: `countNodes(tree1.root)` prints `7`.

**Exercise:** write three methods, same shape, on `tree1`:
1. `sumValues` returns the sum of all values. Expected: `81`.
2. `countEven` returns how many values are even. Expected: `4` (10, 20, 30, 6).
3. `maxValue` returns the largest value (hint: base case returns `Integer.MIN_VALUE`, then `Math.max(...)`). Expected: `30`.


## 1.4 Traversals: preorder, inorder, postorder (aud 08 "Binary tree traversal"), class `Traversals`

They only differ in where the "do something" line goes relative to the two recursive calls.

| Order | Sequence | `tree1` result |
|---|---|---|
| preorder | node, left, right | `10 5 3 7 6 20 30` |
| inorder | left, node, right | `3 5 6 7 10 20 30` |
| postorder | left, right, node | `3 6 7 5 30 20 10` |

```java
static void preorder(BNode<Integer> node) {
    if (node == null) return;
    System.out.print(node.info + " ");   // node first
    preorder(node.left);
    preorder(node.right);
}
```

- Inorder on a **binary search tree** gives sorted output. `tree1` happens to be one, but in the lab (tasks 2 and 4) the tree is arbitrary, so don't assume it.
- Task 2's phrase "reading from left to right" means exactly inorder.
- A tree isn't always limited to printing. Any traversal can instead collect values into a `List` instead of printing. You'll need that.

**Exercise:**
1. Write `inorder` and `postorder` and check them against the table.
2. Write `collectPreorder(node, List<Integer> values)` that adds each `info` to the list. In `main`, create the list, call it, and print `values.size()` and `values`. Expected: `7` and `[10, 5, 3, 7, 6, 20, 30]`.
3. Pass the list as a parameter, so there's no global state yet.


## 1.5 Remembering something while recursing (static fields), class `PreviousValue`

Sometimes a node needs to know what happened before it, for example the previous value inorder. A local variable can't do this (each call has its own). Use a `static` field or a holder object.

Solved example: count how many times the inorder sequence goes **up** (a value bigger than the one before it):

```java
static Integer previous = null;      // null = nothing visited yet
static int ascents = 0;

static void countAscents(BNode<Integer> node) {
    if (node == null) return;
    countAscents(node.left);
    if (previous != null && node.info > previous) ascents++;
    previous = node.info;
    countAscents(node.right);
}
```

Traps: reset `previous = null; ascents = 0;` before each new tree, and note the first node has no predecessor, so check `previous != null`.

**Exercise:** build `tree2 = buildTree("4\n4\n4 9 L\n4 2 R\n9 1 R")` (inorder is `9 1 4 2`).
1. Run `countAscents` on `tree2`. Expected: `1` (only 1 → 4).
2. Write `countDescents` (value smaller than previous). Expected: `2` (9 → 1 and 4 → 2).
3. Run both on `tree1`. Expected: `6` ascents, `0` descents (it's sorted). Remember to reset the statics between trees.


## 1.6 Level order with a queue (BFS) (queue from aud 05), class `LevelOrder`

Depth-first goes down one branch first. Level order visits the tree row by row with a queue:

```java
static void levelOrder(BNode<Integer> root) {
    Queue<BNode<Integer>> queue = new ArrayDeque<>();
    queue.add(root);
    while (!queue.isEmpty()) {
        BNode<Integer> node = queue.poll();
        System.out.print(node.info + " ");
        if (node.left != null) queue.add(node.left);
        if (node.right != null) queue.add(node.right);
    }
}
```

On `tree1` this prints `10 5 20 3 7 30 6`. Note that `ArrayDeque` throws `NullPointerException` if you `add(null)`, so the `!= null` checks matter.

To separate levels, take a snapshot of the queue size at the start of each round:
```java
while (!queue.isEmpty()) {
    int levelSize = queue.size();               // everything in the queue now is ONE level
    for (int step = 0; step < levelSize; step++) {
        BNode<Integer> node = queue.poll();
        // handle node; its children go to the back and belong to the NEXT round
    }
    // one level finished here
}
```

**Exercise:** on `tree1`, using the snapshot loop:
1. Count the levels. Expected: `4`.
2. Find the widest level (most nodes). Expected: `3` (3, 7, 30).
3. Print the **last** node of each level, one per line. Expected: `10`, `20`, `30`, `6`.

(Printing every level's full contents is lab task 1, so it's saved for Part 2.)


---

# 2. The lab

One class per task, each with its own `main`, with the starter pasted in (tasks 1 and 3 use `String` names, so their build loop stays as in the starter). Hardcode the test inputs (`new Scanner("...")` instead of `System.in`) while testing. For the real submission use `System.in`.

## Build order (do them in this order)

1. **Task 3, count leaves and one-child nodes**, class `LabCountLeaves` (uses 1.3). Leaf: both children null. One child: exactly one null (`(left == null) != (right == null)`). Two counters, any traversal. Output `leaves oneChild`.
2. **Task 4, sorted values**, class `LabSortedValues` (uses 1.4 and 1.2). Switch the starter to `Integer`. The tree is *not* a BST, so collect all values first, then sort. Output on one line, space-separated.
3. **Task 2, strictly increasing**, class `LabIncreasing` (uses 1.4 and 1.5). Inorder plus a `previous` value; any violation means `NO`. Output `YES` or `NO`.
4. **Task 1, level by level**, class `LabLevels` (uses 1.6). The snapshot loop; one line per level; no trailing space (`String.join(" ", ...)` on a list of names helps).

Test after each task before moving on.

## Starter files (one per task)

`LabCountLeaves`, `LabSortedValues`, `LabIncreasing` and `LabLevels` are already in `src`. Each is the lab starter with the input hardcoded (the first test from the table) and `// your code here`. For the real lab, swap the `new Scanner("...")` for `System.in` as noted in the comment, and paste the top-level `BNode`/`BTree` from the original starter.

## Test checklist

| Task (class) | Input | Expected |
|---|---|---|
| 1 (`LabLevels`) | `6 / A / A B L / A C R / B D L / C E R / D F R` | `A`, `B C`, `D E`, `F` (4 lines) |
| 1 (`LabLevels`) | `1 / A` | `A` |
| 2 (`LabIncreasing`) | `7 / 8 / 8 3 L / 8 10 R / 3 1 L / 3 6 R / 10 14 R / 6 4 L` | `YES` |
| 2 (`LabIncreasing`) | `3 / 5 / 5 7 L / 5 9 R` | `NO` (inorder is 7 5 9) |
| 2 (`LabIncreasing`) | `1 / 5` | `YES` |
| 3 (`LabCountLeaves`) | `6 / A / A B L / A C R / B D L / C E R / D F R` | `2 3` |
| 3 (`LabCountLeaves`) | `1 / A` | `1 0` |
| 4 (`LabSortedValues`) | `6 / 8 / 8 15 L / 8 3 R / 15 1 L / 3 20 R / 1 6 R` | `1 3 6 8 15 20` |
| 4 (`LabSortedValues`) | `1 / 5` | `5` |

(`/` separates input lines. Type each as separate lines, or `\n` in the hardcoded string.)

## Common mistakes

- **`NullPointerException` on leaves** → missing `if (node == null) return;` (1.3).
- **`NullPointerException` while building** → input line breaks the tree (1.2), or a type mismatch: `nextInt()` vs `next()` for names.
- **Task 2 says `YES` for `7 5 9`** → the `previous` check ran before `previous` was updated, or `previous` wasn't reset, or you used `>` where strict needs `<=` to flag a violation.
- **Task 4 not sorted** → inorder alone isn't enough here; the tree is unordered.
- **Task 1: all levels on one line or an extra blank line** → forgot the `levelSize` snapshot, or printed a newline before the first level.
- **Task 1: trailing space** → collect names in a `List<String>` and `String.join(" ", names)`.
- **Wrong count in task 3** → counting the root or two-child nodes. Check the example: A has two children and is *not* counted.

---

# 3. Extras (in the auds, not needed for these four tasks)

Likely theory or coding questions on the exam, so do them after the labs. Aud 08 problem numbers in brackets. Put the coding ones in class `Extras` (one method each, one `main` that calls them), or split into `TreeHeight`, `MirrorTree`, `RootPath` if you prefer.

1. **Height of a tree** [Problem 6]: `1 + Math.max(height(left), height(right))`, with `height(null) = 0`. *Exercise:* on `tree1`, expected `4`. (Same number as your level count in 1.6.)
2. **Mirror** [Problem 7]: at every node swap `left` and `right`, then recurse. *Exercise:* mirror `tree1` and print preorder. Expected: `10 20 30 5 7 6 3`.
3. **Count inner nodes** [Problem 4]: nodes that aren't leaves. *Exercise:* on `tree1`, expected `4` (10, 5, 20, 7). `leaves + inner = total`, so check yourself with task 3's leaf count.
4. **Path from the root to a node** [bonus Problem 9]: the only place the `parent` pointer matters. Start at the target and walk `node = node.parent` up to the root, collecting values, then reverse. *Exercise:* path to 6 in `tree1`. Expected: `10 5 7 6`.
5. **Non-recursive inorder with a stack** [Problem 3]: go left as far as possible pushing nodes; pop, visit, move to the right child; repeat. Preorder and postorder versions are the aud's homework.
6. **Rebuilding a tree from two traversals**: inorder plus preorder, or inorder plus postorder, determine the tree uniquely. Preorder plus postorder does not always (try a root with a single child: left or right gives the same two sequences). The first element of preorder (or last of postorder) is the root, and finding it in the inorder splits left and right.
7. **Unordered trees** (any number of children) [Problems 1, 2, 8]: each node stores its first child and next sibling, built on an SLL. Aud task: print the tree with indentation equal to the level, and compute the degree (the maximum number of children).
8. **Terminology (lecture)**: parent, child, ancestor, descendant, path and path length (number of edges), degree of a node and of a tree, depth vs height, forest, similar vs equivalent trees.
9. **Counting facts (lecture)**: max nodes at level `i` (root is level 1) is 2^(i-1). A full tree of depth `d` has 2^d - 1 nodes. Minimum depth for `n` nodes is ⌈log2(n+1)⌉. Full tree = every node has 0 or 2 children. Complete tree = all levels full except the last, filled from the left.
10. **Expression trees**: for `a-b*c/d+e*f`, inorder gives the expression, preorder gives `/-a*bc+d*ef`, postorder gives `abc*-def*+/` (the postfix you evaluated with `CalcPostfix` in aud 05).
11. **Any tree as a binary tree**: left child = first child, right child = next sibling ("right brother, left child"). Same for a forest.

Sources: `08_Hierarhiski_Strukturi_Drva_EN.pdf`, `APS_09_Hierarhiski_Strukturi_Drva_EN.pdf`, `05_Ednodimenzionalni_podatochni_strukturi` (queue classes).
