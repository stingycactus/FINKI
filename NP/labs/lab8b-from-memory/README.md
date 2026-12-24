# Lab 8B: Concert ticket sale, live simulation

> Reconstructed from memory after the lab, so the wording is not the original. The exact delays, the category numbers, the sleep inside the lock and the printed statistics are best guesses.

The tickets for a concert are divided into 3 categories: 1, 2 and 3. Each ticket has a unique id and a category. Each customer has a unique id and wants one ticket of a given category. A ticket can be sold only once.

In Part A all customers were known in advance. Now they keep arriving while the cashiers are working. There is no input. The simulation runs for 15 seconds and then stops.

Write a program that simulates the sale with threads as follows.

1. Create the list `allTickets` with 20 tickets for each category. The ids come from one counter that increases with every ticket, so two tickets never have the same id, even in different categories.
2. Start 2 threads that create customers for 15 seconds. In each step, a thread creates a customer with a new id and a random category, puts the customer into a shared `BlockingQueue`, and sleeps for a random time between 150 and 300 milliseconds.
3. Create an `ExecutorService` with 3 threads and submit 3 cashiers. Each cashier works in an endless loop and takes the next customer with `poll(500, TimeUnit.MILLISECONDS)`. If no customer arrives in that time, the cashier tries again. For each customer:
   - The cashier calls `tryLock(2, TimeUnit.SECONDS)` on one shared `ReentrantLock` (`salesLock`). If it fails, the customer is rejected and counted as a timeout.
   - If it succeeds, the cashier sleeps for a random time between 50 and 150 milliseconds while holding the lock, and then looks for the free ticket with the smallest id in the requested category. If such a ticket exists, it is marked as sold. Otherwise the customer is rejected.
   - `salesLock` is always unlocked in a `finally` block.
   - Handled customers, sold tickets, rejected customers and timeouts are counted with `AtomicInteger`.
4. Create a `ScheduledExecutorService` that prints the current statistics of the sale with a fixed delay of 2 seconds, including the number of sold and free tickets in each category.
5. After 15 seconds, stop the simulation. The customer threads, the cashiers and the printer must all be shut down, and the program must end by itself. Customers who are still in the queue are not handled.

The customers and the delays are random, so the printed numbers are different in every run.
