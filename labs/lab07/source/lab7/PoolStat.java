package lab7;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class PoolStat {
    public record Stats(long sum, int count) {
        public double average() { return count == 0 ? 0 : (double) sum / count; }
    }

    public static Stats serial(int[] values) {
        long sum = 0;
        for (int value : values) sum += value;
        return new Stats(sum, values.length);
    }

    public static Stats parallel(int[] values, int threads, int chunkSize)
            throws InterruptedException, ExecutionException, TimeoutException {
        if (threads <= 0 || chunkSize <= 0) throw new IllegalArgumentException("参数须为正");
        AtomicLong sum = new AtomicLong();
        AtomicInteger count = new AtomicInteger();
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        List<Future<?>> futures = new ArrayList<>();
        try {
            for (int from = 0; from < values.length; from += chunkSize) {
                final int begin = from;
                final int end = Math.min(from + chunkSize, values.length);
                futures.add(pool.submit(() -> {
                    long localSum = 0;
                    for (int i = begin; i < end; i++) localSum += values[i];
                    sum.addAndGet(localSum);
                    count.addAndGet(end - begin);
                }));
            }
            pool.shutdown();
            if (!pool.awaitTermination(10, TimeUnit.SECONDS)) {
                throw new TimeoutException("线程池10秒内未完成");
            }
            for (Future<?> future : futures) future.get(); // 暴露任务异常。
            return new Stats(sum.get(), count.get());
        } finally {
            if (!pool.isTerminated()) pool.shutdownNow();
        }
    }

    private static void check(int[] values, int threads, int chunkSize, String label)
            throws Exception {
        Stats expected = serial(values);
        Stats actual = parallel(values, threads, chunkSize);
        if (!expected.equals(actual)) throw new AssertionError(label);
        System.out.printf("PASS %s：sum=%d count=%d%n", label, actual.sum(), actual.count());
    }

    public static void main(String[] args) throws Exception {
        Locale.setDefault(Locale.ROOT);
        int[] values = new int[1_000_003];
        for (int i = 0; i < values.length; i++) values[i] = i % 101;
        long start = System.nanoTime();
        Stats expected = serial(values);
        double serialMs = (System.nanoTime() - start) / 1_000_000.0;
        start = System.nanoTime();
        Stats actual = parallel(values, 4, 100_000);
        double parallelMs = (System.nanoTime() - start) / 1_000_000.0;
        System.out.println("固定线程池4线程，数组1000003项，分为11块（最后3项）");
        System.out.printf("串行：sum=%d count=%d avg=%.4f，%.2f ms%n",
                expected.sum(), expected.count(), expected.average(), serialMs);
        System.out.printf("并行：sum=%d count=%d avg=%.4f，%.2f ms%n",
                actual.sum(), actual.count(), actual.average(), parallelMs);
        if (!expected.equals(actual)) throw new AssertionError("串并行结果不同");
        System.out.println("PASS 大数组串并行和/计数一致；耗时为本次实测，不保证加速。");
        check(new int[0], 2, 3, "空数组");
        check(new int[] {7}, 4, 3, "单元素/线程多于元素");
        check(new int[] {88, 92, 76, 59, 95, 63, 100, 45, 80}, 3, 4, "非整除尾块");
        check(new int[] {Integer.MAX_VALUE, Integer.MAX_VALUE, -1}, 2, 2, "long求和");
    }
}
