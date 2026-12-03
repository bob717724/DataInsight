package lab7;

import java.util.concurrent.CountDownLatch;

public class RaceDemo {
    static long total = 0; // 普通 long，共享且无同步，故意保留竞态。
    static final int THREADS = 4;
    static final int ITERATIONS = 100_000;
    static final long EXPECTED = (long) THREADS * ITERATIONS;

    // 起跑门只统一开始时刻，不能使后续 total++ 变成原子操作。
    static void runWorkers(Runnable action) throws InterruptedException {
        CountDownLatch ready = new CountDownLatch(THREADS);
        CountDownLatch start = new CountDownLatch(1);
        Thread[] workers = new Thread[THREADS];
        for (int i = 0; i < workers.length; i++) {
            workers[i] = new Thread(() -> {
                ready.countDown();
                try {
                    start.await();
                    for (int j = 0; j < ITERATIONS; j++) action.run();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }, "counter-" + i);
            workers[i].start();
        }
        ready.await();
        start.countDown();
        for (Thread worker : workers) worker.join();
    }

    public static void main(String[] args) throws InterruptedException {
        int smaller = 0;
        System.out.println("4个线程，每个执行普通 long total++ 100000次；期望400000");
        for (int round = 1; round <= 8; round++) {
            total = 0;
            runWorkers(() -> total++);
            boolean lost = total < EXPECTED;
            if (lost) smaller++;
            System.out.printf("第%d次：实际=%d，期望=%d，%s%n",
                    round, total, EXPECTED, lost ? "偏小：存在丢失更新" : "本次未观察到偏小");
        }
        System.out.printf("8次中观察到偏小%d次；偶尔等于400000不能证明线程安全。%n", smaller);
    }
}
