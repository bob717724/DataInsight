package lab8;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public final class ParallelAnalyzer implements Analyzer {
    @Override
    public String analyze(Dataset data) throws Exception {
        if (data.records().isEmpty()) return "并行统计：无有效记录";
        int parts = Math.min(3, data.records().size());
        ExecutorService pool = Executors.newFixedThreadPool(parts);
        List<Callable<Long>> jobs = new ArrayList<>();
        for (int p = 0; p < parts; p++) {
            final int from = p * data.records().size() / parts;
            final int to = (p + 1) * data.records().size() / parts;
            jobs.add(() -> {
                long local = 0;
                for (int i = from; i < to; i++) local += data.records().get(i).score();
                return local;
            });
        }
        try {
            long total = 0;
            for (Future<Long> future : pool.invokeAll(jobs)) total += future.get();
            return String.format(Locale.ROOT, "并行统计：分块 %d 总分 %d 平均 %.2f",
                    parts, total, total / (double) data.records().size());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw ex;
        } finally {
            pool.shutdownNow();
        }
    }
}
