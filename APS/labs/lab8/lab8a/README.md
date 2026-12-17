# Lab 8 part A: Slow queries (max-heap)

## The task

A database monitor keeps the execution times (ms) of slow queries in an **array organised as a max-heap**. The element at position `i` (from 0) has children at `2i+1` and `2i+2`, and every element is ≥ its children. There are `N` commands:

- `DODADI x`: a new slow query with time `x`. Put it at the **end** of the array and **move it up**: while it is strictly greater than its parent (position `(i+1)/2 − 1`), swap them.
- `NAJBAVNO`: print the slowest time (the max), without removing it.
- `OPTIMIZIRAJ`: print the slowest time and **remove** it. The **last** element goes to position 0 and **moves down**: if a child is larger, swap with the **larger** child (the **left** one if both children are equal), until it is ≥ both children.

If there are no queries, `NAJBAVNO` and `OPTIMIZIRAJ` print `PRAZNO`. At the end, print the array in position order separated by spaces, or `PRAZNO` if it's empty. **No `PriorityQueue` and no sorting.**

**Input:** `N`, then `N` lines with one command each.
**Output:** one line per `NAJBAVNO` / `OPTIMIZIRAJ`, then the final array.

```
input:              output:
8                   40
DODADI 12           40
DODADI 40           33
DODADI 7            33 25 7 12
NAJBAVNO
DODADI 33
OPTIMIZIRAJ
DODADI 25
NAJBAVNO
```

**Explanation of the example:** after `DODADI 12` the array is `12`. `DODADI 40`: 40 goes to the end, is larger than its parent 12, so it moves up: `40 12`. `DODADI 7`: `40 12 7`. `NAJBAVNO` prints 40. `DODADI 33`: 33 is at position 3, its parent is 12 (position 1), they swap; the parent 40 is larger, so it stops: `40 33 7 12`. `OPTIMIZIRAJ` prints 40; the last element 12 goes to position 0 and moves down below the larger child 33: `33 12 7`. `DODADI 25`: it moves up above 12: `33 25 7 12`. `NAJBAVNO` prints 33. At the end the array is `33 25 7 12`.
