import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

// README 1.2 - Race conditions, synchronized, atomics
// Implement everything from Exercise 1.2 (fields, the 4 increment methods, hammer). main is given.

public class Stats {

    private int unsafeCount = 0;
    private int syncCount = 0;
    private int blockCount = 0;
    private final Object lock = new Object();
    private final AtomicInteger atomicCount = new AtomicInteger();

    public void incrementUnsafe() {
        unsafeCount++;
    }

    public synchronized void incrementSynchronized() {
        syncCount++;
    }

    public void incrementBlock() {
        synchronized (lock) {
            blockCount++;
        }
    }

    public void incrementAtomic() {
        atomicCount.incrementAndGet();
    }

    public static void hammer(Runnable action, int threads, int perThread) throws InterruptedException {
        List<Thread> list = new ArrayList<>();
        for (int i = 0; i < threads; i++) {
            Thread t = new Thread(() -> {
                for (int j = 0; j < perThread; j++) {
                    action.run();
                }
            });
            list.add(t);
            t.start();
        }
        for (Thread thread : list) {
            thread.join();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        int threads = 4;
        int perThread = 100000;

        Stats s = new Stats();
        hammer(s::incrementUnsafe, threads, perThread);
        hammer(s::incrementSynchronized, threads, perThread);
        hammer(s::incrementBlock, threads, perThread);
        hammer(s::incrementAtomic, threads, perThread);

        System.out.printf("Expected:     %d%n", threads * perThread);
        System.out.printf("Unsafe:       %d%n", s.unsafeCount);
        System.out.printf("Synchronized: %d%n", s.syncCount);
        System.out.printf("Block:        %d%n", s.blockCount);
        System.out.printf("Atomic:       %d%n", s.atomicCount.get());
    }
}
