package lab7;

import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;

public class FileAnalysisDemo {
    private static final int[] DELAYS = {500, 750, 1000, 1250, 1500};

    private static void analyze(int index, AtomicInteger completed)
            throws InterruptedException {
        Thread.sleep(DELAYS[index]);
        completed.incrementAndGet();
        System.out.printf("%s 完成 file%d，模拟耗时 %d ms%n",
                Thread.currentThread().getName(), index + 1, DELAYS[index]);
    }

    // 方式一：实现 Runnable，任务与线程对象分离。
    private static class FileTask implements Runnable {
        private final int index;
        private final AtomicInteger completed;
        FileTask(int index, AtomicInteger completed) {
            this.index = index;
            this.completed = completed;
        }
        @Override public void run() {
            try {
                analyze(index, completed);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    // 方式二：继承 Thread，并重写 run()。
    private static class FileThread extends Thread {
        private final FileTask task;
        FileThread(int index, AtomicInteger completed) {
            super("Thread子类-" + (index + 1));
            task = new FileTask(index, completed);
        }
        @Override public void run() { task.run(); }
    }

    public static void main(String[] args) throws InterruptedException {
        Locale.setDefault(Locale.ROOT);
        AtomicInteger completed = new AtomicInteger();
        long start = System.nanoTime();
        for (int i = 0; i < DELAYS.length; i++) analyze(i, completed);
        double serialMs = (System.nanoTime() - start) / 1_000_000.0;
        System.out.printf("串行完成=%d，总耗时=%.2f ms%n", completed.get(), serialMs);

        completed.set(0);
        Thread[] workers = new Thread[DELAYS.length];
        start = System.nanoTime();
        for (int i = 0; i < workers.length; i++) {
            workers[i] = i < 2 ? new FileThread(i, completed)
                    : new Thread(new FileTask(i, completed), "Runnable-" + (i + 1));
            workers[i].start();
        }
        for (Thread worker : workers) worker.join();
        double parallelMs = (System.nanoTime() - start) / 1_000_000.0;
        if (completed.get() != DELAYS.length) throw new AssertionError("任务未全部完成");
        System.out.printf("join后并行完成=%d，总耗时=%.2f ms%n", completed.get(), parallelMs);
        System.out.printf("本次耗时比（串行/并行）=%.2f%n", serialMs / parallelMs);
    }
}
