import java.util.concurrent.*;
import java.util.*;

public class ParallelSum {

    static final double START = 0.0;
    static final double END   = 10_000_000.0;
    static final double STEP  = 0.0001;
    static final long   TOTAL = (long)((END - START) / STEP);

    public static double parallelSum(int numThreads) throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
        List<Future<Double>> futures = new ArrayList<>();

        long chunkSize = TOTAL / numThreads;

        for (int t = 0; t < numThreads; t++) {
            final long startIdx = t * chunkSize;
            final long endIdx   = (t == numThreads - 1) ? TOTAL : startIdx + chunkSize;

            futures.add(executor.submit(() -> {
                double partialSum = 0.0;
                for (long i = startIdx; i < endIdx; i++) {
                    partialSum += START + i * STEP;
                }
                return partialSum;
            }));
        }

        double totalSum = 0.0;
        for (Future<Double> f : futures) {
            totalSum += f.get();
        }

        executor.shutdown();
        return totalSum;
    }

    public static void main(String[] args) throws Exception {
        int[] threadCounts = {1, 2, 4, 8, 16};
        for (int n : threadCounts) {
            long t0  = System.currentTimeMillis();
            double s = parallelSum(n);
            long dt  = System.currentTimeMillis() - t0;
            System.out.printf("Threads: %2d | Sum: %.2f | Time: %d ms%n", n, s, dt);
        }

        // long t0  = System.currentTimeMillis();
        // double s = parallelSum(124);
        // long dt  = System.currentTimeMillis() - t0;
        // System.out.printf("Threads: %2d | Sum: %.2f | Time: %d ms%n", 1024, s, dt);
    }
}