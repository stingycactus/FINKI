import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// README 1.3 - Splitting one big job  (aud 8 task 2)
// Implement everything from Exercise 1.3. main is given.

class LetterCounterWorker extends Thread {
    private String text;
    private int start;
    private int end;
    private int[] localCounts = new int[26];

    public LetterCounterWorker(String text, int start, int end) {
        this.text = text;
        this.start = start;
        this.end = end;
    }

    @Override
    public void run() {
        for (int i = start; i < end; i++) {
            int charToIndex = Character.toLowerCase(text.charAt(i)) - 'a';
            if (charToIndex >= 0 && charToIndex <= 26) {
                localCounts[charToIndex]++;
            }
        }
    }

    public int[] getLocalCounts() {
        return localCounts;
    }
}

public class LetterFrequencyCounter {

    public static int[] countSequential(String text) {
        int[] lettersCount = new int[26];
        for (int i = 0; i < text.length(); i++) {
            int charToIndex = Character.toLowerCase(text.charAt(i)) - 'a';
            if (charToIndex >= 0 && charToIndex < 26) {
                lettersCount[charToIndex]++;
            }
        }
        return lettersCount;
    }

    public static void main(String[] args) throws InterruptedException {
        String line = "The quick brown fox jumps over the lazy dog. ";
        int times = 2000000;
        String text = line.repeat(times);
        int threads = Runtime.getRuntime().availableProcessors();

        System.out.printf("Text length: %d%n", text.length());

        long start = System.currentTimeMillis();
        int[] seq = countSequential(text);
        System.out.printf("Sequential: %d ms%n", System.currentTimeMillis() - start);

        start = System.currentTimeMillis();
        int[] par = countParallel(text, threads);
        System.out.printf("Parallel (%d threads): %d ms%n", threads, System.currentTimeMillis() - start);

        System.out.printf("%s%n", Arrays.equals(seq, par) ? "MATCH" : "MISMATCH");
        System.out.printf("e: %d, o: %d, z: %d%n", par['e' - 'a'], par['o' - 'a'], par['z' - 'a']);
    }

    public static int[] countParallel(String text, int numThreads) throws InterruptedException {
        int chunk = text.length() / numThreads;
        List<LetterCounterWorker> tasks = new ArrayList<>();
        for (int i = 0; i < numThreads; i++) {
            int start = i * chunk;
            int end = (i == numThreads - 1) ? text.length() : start + chunk;
            LetterCounterWorker task = new LetterCounterWorker(text, start, end);
            tasks.add(task);
            task.start();
        }
        int[] globalCounts = new int[26];
        for (LetterCounterWorker task : tasks) {
            task.join();
            int[] local = task.getLocalCounts();
            for (int i = 0; i < 26; i++) {
                globalCounts[i] += local[i];
            }
        }
        return globalCounts;
    }
}
