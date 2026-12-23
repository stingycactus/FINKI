# APS prep: Lab 8 (Search trees)

**The lab (part B from this week):** a database index keeps record IDs in a **binary search tree**, inserted in the order they're read. Duplicate IDs are ignored. Read `N`, then `N` IDs, then `a b`. Print how many IDs are in `[a, b]`; if that count is more than 0, print those IDs in increasing order on the second line.

```
input:  9
        8 2 11 1 5 19 3 6 13
        3 11
output: 5
        3 5 6 8 11
```

**Based on:** lecture APS_10 (Search trees): BST search / insert / delete, balanced trees, AVL rotations, heap sort, B-trees. The lab itself only needs sections 1 and 2; 3 to 8 are the rest of the lecture, which the second midterm covers.

**Setup:** module `prep\lab8Prep`, one class per section in `src`. Every class already has its tree classes as **static nested classes** and a `main` with hardcoded tests. Each expected output is the comment next to the line that prints it. The `TODO` methods return placeholders, so everything compiles and runs from the start; your job is to make the output match the comments.

| Section | Class | Time |
|---|---|---|
| 0 What's new compared to lab 7 | (read only) | 5 min |
| 1 Insert, search, min/max, inorder | `BstBasics` | 20 min |
| 2 Range query (mock lab) | `BstRange` | 15 min |
| 3 Height, size, balanced | `BstHeight` | 10 min |
| 4 Delete | `BstDelete` | 15 min |
| 5 AVL rotations | `AvlRotations` | 25 min |
| 6 Heap sort | `HeapSort` | 20 min |
| 7 B-trees (paper) | none | 15 min |
| 8 Theory facts | (read only) | 5 min |

---

# 0. What's new compared to lab 7

- Lab 7 trees had **no order**: you said where each child goes (`addChild(parent, LEFT, ...)`).
- A **binary search tree (BST)** decides the position itself, from one rule that holds at every node: everything in the **left** subtree is **smaller**, everything in the **right** subtree is **bigger**. No duplicates.
- So you never pick a side yourself. You compare and walk: smaller goes left, bigger goes right, until you hit `null`, and that's where the new node goes.
- Consequence you'll use constantly: **inorder traversal of a BST prints the values sorted.**
- No `parent` field and no `BTree.addChild` here. Nodes only have `info`, `left`, `right`.

**Comparing generic values: `compareTo`**

`E extends Comparable<E>` means "E must be comparable", so you can call `value.compareTo(node.info)`. You can't use `<` on a generic `E`.

| You want | Write |
|---|---|
| `value < node.info` | `value.compareTo(node.info) < 0` |
| `value > node.info` | `value.compareTo(node.info) > 0` |
| `value == node.info` | `value.compareTo(node.info) == 0` |

Tip: store it once, `int comparison = value.compareTo(node.info);`, then branch on `comparison`. Works for `Integer` and `String` (alphabetical) alike.

---

# 1. Insert, search, min/max, inorder (`BstBasics`)

## 1.1 Search: solved example

The public method is a **wrapper** that starts the recursion at the root; the private one does the work on "the subtree starting at `node`". That's the same structure the lecture's `find(x, T)` uses.

```java
boolean contains(E value) {
    return contains(value, root);
}

private boolean contains(E value, BNode<E> node) {
    if (node == null) return false;                     // fell off the tree: not here
    int comparison = value.compareTo(node.info);
    if (comparison < 0) return contains(value, node.left);   // smaller: only the left side can have it
    if (comparison > 0) return contains(value, node.right);  // bigger: only the right side
    return true;                                        // equal: found
}
```

Each step throws away one whole side, so search costs the **height** of the tree, not the number of nodes.

**Exercise:** type this into `BstBasics` yourself (don't paste). The first two lines of `main` should print `true`, `false`.

## 1.2 Insert: the "return the node" pattern

This is the one piece of syntax that's new. The method returns **what should stand at this spot** after inserting:

- If the spot is empty (`node == null`), the answer is a new node: `return new BNode<>(value);`
- Otherwise go left or right, and **re-attach** what comes back: `node.left = insert(value, node.left);`
- If equal, do nothing (duplicates are ignored).
- Finally `return node;` (this spot keeps its node).

In one sentence: **recursion walks down to the empty spot, the new node gets assigned into `node.left` / `node.right` of its parent, and every call ends with `return node;` so its own parent re-assigns it to the same place (no change).**

Trace: tree 8 / 2 / 11, insert 5.

```
root = insert(5, node8)                 5 < 8: pause on  node.left = insert(5, node2)
   insert(5, node2)                     5 > 2: pause on  node.right = insert(5, null)
      insert(5, null)                   null: return new node 5
   node2.right = node5                  <- the only assignment that changes anything
   return node2
node8.left = node2                      (same as before)
return node8
root = node8                            (same as before)
```

Two returns, two jobs: `return new BNode<>(value);` hands up the **new** node (only the call that hit `null`); `return node;` hands up the node that call was standing on, so the parent's assignment keeps it in place.

Why not let the `null` call attach the node itself? Its `node` is only a local copy of `node2.right`; `node = new BNode<>(value)` changes the copy, not the tree. The parent has to do the assigning. The root works the same way: for an empty tree, `root = insert(value, root)` stores the first node.

**Loop version** (equally fine for the lab, works like lab 7's `addChild`): walk down with `current`; when the side you need is `null`, do `current.left = new BNode<>(value)` (or `right`) and stop; if `compareTo` is 0, stop without adding.

**Exercise:**
1. Write `insert(E value, BNode<E> node)` using the 4 bullets above. Use `compareTo` once.
2. Run. The tree is built from `8 2 11 1 5 19 3 6 13` (the lab's example). Draw it on paper first: 8 is the root, 2 goes left, 11 right, 1 left of 2, 5 right of 2, and so on.
3. Break it on purpose: change `node.left = insert(value, node.left);` to just `insert(value, node.left);`. Run: the tree only ever has its root, because nothing gets linked. Put it back.

## 1.3 Min and max

- Min = keep going **left** until there is no left child. Max = keep going **right**.
- A `while` loop is enough, no recursion needed: `BNode<E> current = root; while (current.left != null) current = current.left;`
- Trap: an empty tree. Return `null` if `root == null`, or the loop crashes with a `NullPointerException`.

**Exercise:** write `findMin` and `findMax`. Expected: `1`, `19`, and `null` for the empty tree at the end of `main`.

## 1.4 Inorder = sorted

Same inorder as lab 7: left subtree, this node, right subtree.

**Exercise:** write `printInorder(BNode<E> node)` (print `node.info + " "`). Expected:

```
1 2 3 5 6 8 11 13 19
1 2 3 5 6 8 11 13 19      (after inserting 5 again: duplicate ignored)
apple banana kiwi mango pear
apple
```

If the strings come out sorted too, your `compareTo` usage is right for any type.

---

# 2. Range query: mock lab (`BstRange`)

Same as the lab, with different numbers. IDs: `50 30 70 20 40 60 80 30 65 35` (30 appears twice).

## 2.1 Collect the values in `[low, high]`

Plain version: do an inorder walk and only add values with `low <= value <= high`. Inorder already gives increasing order, so the list is sorted for free.

Better version (what a real index does): **skip subtrees that can't contain anything**.
- Only go **left** if `low < node.info` (otherwise everything on the left is too small).
- Add `node.info` if it's inside the range.
- Only go **right** if `node.info < high`.
- Keep this order (left, node, right) so the result stays sorted.

**Exercise:** write `collectInRange`. Start with the plain version, then add the two `if`s. Expected:

```
[35, 40, 50, 60, 65]
[20]
[]
```

Edge checks: the range ends are **inclusive** (`35` and `65` are in, `20` is in `[10, 20]`).

## 2.2 Output format

**Exercise:** write `report(tree, low, high)`: count on the first line, then the values separated by spaces on the second line **only if** count > 0. Expected:

```
5
35 40 50 60 65
0
```

For a clean line without a trailing space: build it with a `StringBuilder` and `.trim()`, or use `String.join(" ", ...)` on a list of strings, or a stream: `found.stream().map(String::valueOf).collect(Collectors.joining(" "))`.

**Modern:** Java's `TreeSet` is a balanced BST (a red-black tree, a cousin of AVL). `add` ignores duplicates and `subSet(low, true, high, true)` gives the range, sorted. It's allowed in labs and is a good way to double-check your output, but the lab is testing whether you can write the BST, so write your own first.

```java
TreeSet<Integer> ids = new TreeSet<>();
ids.add(50); ids.add(30); ids.add(30);           // second 30 ignored
NavigableSet<Integer> inRange = ids.subSet(35, true, 65, true);
```

---

# 3. Height, size, balanced (`BstHeight`)

- **Height** = number of edges on the longest path down. Convention here: empty tree = `-1`, single node = `0`. Then `height(node) = 1 + max(height(left), height(right))`.
- **Balanced** (lecture definition): at **every** node, the heights of the left and right subtree differ by at most 1.
- Why it matters: search, insert and delete all cost O(height). Balanced: about log2(n). Inserting sorted data into a plain BST gives a chain: height n−1, as slow as a list.

**Exercise:** write `height`, `countNodes` (same as lab 7) and `isBalanced` (check this node, then both children recursively). Expected:

```
lab tree: height 3, nodes 9, balanced false
sorted: height 6, nodes 7, balanced false
perfect: height 2, nodes 7, balanced true
empty: height -1, nodes 0, balanced true
```

Why is the lab tree not balanced? Look at node `11`: its left is empty (height −1), its right is `19 → 13` (height 1). The difference is 2.

---

# 4. Delete (`BstDelete`)

Same "return the node" pattern as insert: find the value by comparing, then decide what replaces it.

| Case | What to return in its place |
|---|---|
| Leaf (no children) | `null` |
| One child | that child (it moves up) |
| Two children | keep the node, but copy in the **minimum of the right subtree**, then delete that minimum from the right subtree |

The lecture's code for the two-children case: `tmp = find_min(T->right); T->element = tmp->element; T->right = delete(T->element, T->right);`. The minimum of the right subtree is the next bigger value, so the BST rule still holds.

Tip: cases 1 and 2 merge into one line: `node = (node.left != null) ? node.left : node.right;` (if both are null, that's `null`).

**Exercise:**
1. Write `findMinNode` (like 1.3 but returns the node, starting from any node).
2. Write `remove(E value, BNode<E> node)`. Expected (preorder after each delete):

```
8 2 1 5 3 6 11 19 13
8 2 1 5 3 6 11 19        remove 13: leaf
8 2 1 5 3 6 19           remove 11: one child, 19 moves up
8 3 1 5 6 19             remove 2: two children, replaced by 3
19 3 1 5 6               remove 8 (root): replaced by 19
19 3 1 5 6               remove 100: not there, nothing changes
```

Draw the tree before and after `remove(2)` and check that 3 really was the smallest value right of 2.

**Lazy deletion** (lecture, AVL part): instead of unlinking, mark the node as deleted (a `boolean deleted` field) and skip it in searches and prints. Simpler, but the tree never shrinks.

---

# 5. AVL rotations (`AvlRotations`)

An **AVL tree** is a BST that stays balanced (section 3's rule) after every insert. Each node stores its `height`; after inserting, on the way back up, you check the **balance** `height(left) − height(right)`. If it's `2` or `−2`, rotate.

`AvlNode` uses `int` instead of a generic `E` so you can focus on the pointers (`<` works directly).

**Single rotation**, e.g. `rotateRight(node)` (the left side is too tall):

```
        node              newTop
       /                 /     \
    newTop       →     A       node
    /    \                     /
   A      B                   B
```

- `newTop = node.left`, `node.left = newTop.right` (B changes parent), `newTop.right = node`.
- Update heights **bottom first**: `node`, then `newTop`. Return `newTop`; the caller re-attaches it (same pattern as insert).
- `rotateLeft` is the mirror image: swap every `left` and `right`.

**Which rotation** (checked at the node whose balance is ±2):

| Inserted value went... | Shape | Fix |
|---|---|---|
| left of the left child | left-left (a line) | `rotateRight(node)` |
| right of the right child | right-right | `rotateLeft(node)` |
| right of the left child | left-right (a zigzag) | `node.left = rotateLeft(node.left);` then `rotateRight(node)` (double rotation) |
| left of the right child | right-left | `node.right = rotateRight(node.right);` then `rotateLeft(node)` |

A zigzag needs two rotations because one rotation just turns it into the opposite zigzag (the lecture shows this: "a single rotation does not help").

**Exercise:**
1. Write `rotateRight` and `rotateLeft`.
2. Write `insert`: normal BST insert, then `updateHeight(node)`, compute the balance, and apply the table. Use `value < node.left.info` / `value > node.right.info` to tell a line from a zigzag.
3. Expected:

```
20 10 30 (height 1)       30 20 10: left-left
20 10 30 (height 1)       10 20 30: right-right
20 10 30 (height 1)       30 10 20: left-right
20 10 30 (height 1)       10 30 20: right-left
4 2 1 3 6 5 7 (height 2)
7 4 2 1 3 6 5 10 9 8 12 11 13 (height 3)
```

All four 3-node cases must end as the same tree. If one of them prints `10 20 30` or similar, that case's rotation is wrong. The last line uses the lecture's keys `13 12 11 10 9 8`; redraw the tree after each insert on paper and compare with the lecture's AVL slides.

---

# 6. Heap sort (`HeapSort`)

- A **max-heap** is a complete binary tree stored in an **array**, with each parent ≥ its children. The root (index 0) is the maximum.
- No nodes or pointers: the children of index `i` are `2*i + 1` and `2*i + 2`. The lecture is **1-indexed** (children of `j` are `2j` and `2j+1`); Java arrays start at 0, so use the `+1` / `+2` version.
- `siftDown` (lecture: `ADJUST`): while the element has a child inside `size`, swap it with its **bigger** child if that child is bigger; stop when it's ≥ both.
- Build the heap: `siftDown` every non-leaf, from index `length/2 − 1` back to `0`.
- Sort (lecture: `HSORT`): swap the root (max) with the last element, shrink `size` by one, `siftDown(0)`. Repeat. The array fills up sorted from the back. O(n log n), in place.

**Exercise:**
1. Write `siftDown`. Trap: check the right child exists (`< size`) before comparing it.
2. Write `buildMaxHeap` and `heapSort`. Expected:

```
[10, 5, 3, 4, 1]
[75, 63, 58, 46, 27, 12, 32, 20, 5, 9]      lecture's array as a max-heap
[5, 9, 12, 20, 27, 32, 46, 58, 63, 75]
[]
```

3. On paper: draw the lecture's array `32 9 75 5 63 12 58 20 46 27` as a tree (level by level) and run the build step by hand. You should end at the second line above.

---

# 7. B-trees (paper only)

Not the same thing as lab 7's `BTree` class: that name is short for **B**inary **Tree**. A **B-tree** is a different structure where each node holds **several keys** and has many children. Labs don't code B-trees; they show up in theory questions. A **B-tree of order m**:
- Every node holds several sorted keys; a node with `k` keys has `k + 1` children.
- The root has between 2 and m children (unless it's a leaf); every other inner node has between ⌈m/2⌉ and m.
- All leaves are on the **same level**, so the tree is always perfectly balanced.
- **Search:** in each node, find between which keys the value falls and go down that child.
- **Insert:** add the key to the right leaf. If the leaf now has too many keys, **split** it in two and push the middle key up to the parent. That can make the parent split too, all the way up; a split root is the only way the tree gets taller.
- **Delete:** remove the key. If a node now has too few, borrow from a sibling or **merge** with one (pulling a key down from the parent). Merging can propagate up.

**Exercise (paper):**
1. Copy the lecture's order-4 example tree. Before you look at its slides, insert `19`, `2`, `20`, `29` yourself, one by one, splitting when a node gets 4 keys. Then compare with the slides.
2. Same for the lecture's delete example (`15`).
3. Answer: why are B-trees used for databases and file systems? (Each node is one disk block, and the tree is very shallow, so a search reads only a few blocks.)

---

# 8. Theory facts (quick list)

- A binary tree of depth `d` (counting levels) has at most `2^d − 1` nodes. So `n` nodes need at least `log2(n + 1)` levels.
- BST search / insert / delete: O(h). Balanced: O(log n). Worst case (sorted input): O(n).
- Inorder of a BST = sorted order. The min is the leftmost node, the max is the rightmost.
- Delete with two children: replace with the minimum of the right subtree (or the maximum of the left).
- AVL: every node has a balance of −1, 0 or 1. Height stays O(log n). Insert needs at most one single or double rotation. Delete is harder; the lecture mentions lazy deletion.
- Heap: complete tree in an array; build is bottom-up with ADJUST; heap sort is O(n log n), in place, not stable.
- B-tree of order m: all leaves on one level; insert splits, delete merges.

---

# Part 2: the lab

Make a new class for it (e.g. `labs\lab8\...` or here as `DbIndex`). Read with `Scanner(System.in)`, the same way as lab 7.

**Build order:**
1. Paste `BNode` and `BinarySearchTree` with your `insert` (1.2) as static nested classes.
2. Read `N`, then `N` ints, inserting each one (duplicates are already ignored by `insert`).
3. Read `a` and `b`.
4. Collect the IDs in `[a, b]` with your `collectInRange` (2.1).
5. Print in the format from 2.2.

**Tests** (type the input in the Run console):

| Input | Expected output |
|---|---|
| `9` / `8 2 11 1 5 19 3 6 13` / `3 11` | `5` / `3 5 6 8 11` |
| `5` / `4 4 2 9 2` / `1 10` | `3` / `2 4 9` (duplicates counted once) |
| `3` / `5 6 7` / `8 10` | `0` (and no second line) |
| `9` / `8 2 11 1 5 19 3 6 13` / `6 6` | `1` / `6` |
| `9` / `8 2 11 1 5 19 3 6 13` / `0 100` | `9` / `1 2 3 5 6 8 11 13 19` |

**Common mistakes:**
- Tree has only the root → you called `insert(value, node.left)` without `node.left = ...` (1.2).
- Duplicates counted twice → `insert` adds equal values to one side instead of doing nothing.
- IDs come out unsorted → you're adding in preorder (node before left) instead of inorder.
- Missing the edges of the range → used `<` instead of `<=` for `a` or `b`.
- Printing an empty second line when the count is 0 → check `isEmpty()` before printing.
