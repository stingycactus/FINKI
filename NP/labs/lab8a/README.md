# Lab 8A: Concert ticket sale

The tickets for a concert are divided into categories 1, 2, …, K. Each ticket has a unique id and a category. Each customer has a unique id and wants one ticket of a given category. A ticket can be sold only once.

Read the input and simulate the sale with threads as follows.

1. Start 4 threads: 2 for the tickets and 2 for the customers. Thread number k (k = 0 or 1) handles the elements of its list at positions k, k+2, k+4, … Tickets are added to a shared list `allTickets` while holding the write lock of a `ReentrantReadWriteLock`, and customers are put into a `BlockingQueue`. Wait for all 4 threads with `join()`.
2. Create an `ExecutorService` with 3 threads and submit 3 cashiers. Each cashier takes a customer with `poll()` and works until the queue is empty.
3. For each customer, the cashier calls `tryLock(2, TimeUnit.SECONDS)` on one shared `ReentrantLock` (`salesLock`). If it fails, the customer is rejected and counted as a timeout. If it succeeds, the cashier looks for the free ticket with the smallest id in the requested category, holding the read lock of the `ReentrantReadWriteLock` during the search. If such a ticket exists, it is marked as sold. Otherwise the customer is rejected. `salesLock` is always unlocked in a `finally` block.
4. Handled customers, rejected customers and timeouts are counted with `AtomicInteger`.
5. When all cashiers have finished, the main thread prints the result.

## Input

```
K T C
T lines:  ticketId category
C lines:  customerId category
```

## Output

```
CATEGORY c SOLD s REJECTED r FREE f     (one line for each category 1..K)
HANDLED h
SOLD s
REJECTED r
TIMEOUTS t
DOUBLE_SOLD d
```

`FREE` is the number of unsold tickets in the category. `REJECTED` in the totals includes the timeouts. `DOUBLE_SOLD` is the number of sales minus the number of different tickets sold, and with correct locking it is 0.

## Example

Input:

```
2 3 4
1 1
2 1
3 2
10 1
11 1
12 1
13 2
```

Output:

```
CATEGORY 1 SOLD 2 REJECTED 1 FREE 0
CATEGORY 2 SOLD 1 REJECTED 0 FREE 0
HANDLED 4
SOLD 3
REJECTED 1
TIMEOUTS 0
DOUBLE_SOLD 0
```

Which customer is rejected depends on the threads, so the tests check only these numbers.
