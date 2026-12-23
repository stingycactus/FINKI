# Lab 8 part B: Database index (BST range query)

## The task

A database keeps an index of record IDs as a **binary search tree**. The IDs are inserted into the BST in the order they are read. If an ID is already in the tree, it is **ignored** (no duplicates).

Read the IDs, build the tree, then answer one range query `[a, b]`: how many IDs are in the range (inclusive), and which ones.

**Input:** The first line contains `N`. The second line contains `N` integers (the IDs, in insertion order). The third line contains `a` and `b`.

**Output:** On the first line, the number of IDs `x` with `a ≤ x ≤ b`. If that number is greater than 0, the second line contains those IDs in increasing order, separated by spaces.

## Example

```
input:                    output:
9                         5
8 2 11 1 5 19 3 6 13      3 5 6 8 11
3 11
```
