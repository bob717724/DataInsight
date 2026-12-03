package lab7;

import java.util.concurrent.atomic.AtomicLong;

public class SafeCounterDemo {
    private static long synchronizedTotal;
    private static final AtomicLong atomicTotal = new AtomicLong();

    // 所有线程获取同一个类监视器，整个读-改-写受保护。
    private static synchronized void incrementSynchronized() {
        synchronizedTotal++;
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("修复验证：同样4个线程，每个累加100000次，期望400000");
        for (int round = 1; round <= 8; round++) {
            synchronizedTotal = 0;
            RaceDemo.runWorkers(SafeCounterDemo::incrementSynchronized);
            atomicTotal.set(0);
            RaceDemo.runWorkers(atomicTotal::incrementAndGet);
            if (synchronizedTotal != RaceDemo.EXPECTED
                    || atomicTotal.get() != RaceDemo.EXPECTED) {
                throw new AssertionError("同步计数错误");
            }
            System.out.printf("第%d次：synchronized=%d，AtomicLong=%d，均通过%n",
                    round, synchronizedTotal, atomicTotal.get());
        }
        System.out.println("PASS：两种修复各8次均为400000。读取结果前已join全部工作线程。");
    }
}
