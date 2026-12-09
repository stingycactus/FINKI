import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReentrantLock;

// README 1.7 - Producer/consumer: taxi dispatch  (aud 8 task 5)
// Build it up step by step (README 1.7 steps 1-6). Keep finished steps in main (or comment them out).

class Rider {
}

class Driver {
}

class DispatchService {
}

public class Dispatch {

    public static void main(String[] args) throws Exception {
        int seconds = 8;   // step 6: how long the simulation runs (the aud says 15-20)

        // Step 1: BlockingQueue - a producer thread puts, main takes

        // Step 2: a consumer that loops forever, stopped with interrupt()

        // Step 3: Rider, Driver, DispatchService (fields, addRider, addDriver, driverCount, averageDistance)

        // Step 4: tryLock(2, SECONDS) experiment

        // Step 5: dispatchLoop with 1 dispatcher and fixed drivers/riders

        // Step 6: the full simulation (pool of 7, producers, monitor, shutdownNow)
    }
}
