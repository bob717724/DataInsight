package lab8;

import java.util.IntSummaryStatistics;
import java.util.Locale;

public final class BasicAnalyzer implements Analyzer {
    @Override
    public String analyze(Dataset data) {
        IntSummaryStatistics stats = data.records().stream()
                .mapToInt(DataRecord::score).summaryStatistics();
        if (stats.getCount() == 0) return "基础统计：无有效记录";
        long passed = data.records().stream().filter(DataRecord::isPass).count();
        return String.format(Locale.ROOT,
                "基础统计：有效 %d 总分 %d 平均 %.2f 最高 %d 最低 %d 及格 %d 及格率 %.2f%%",
                stats.getCount(), stats.getSum(), stats.getAverage(),
                stats.getMax(), stats.getMin(), passed, passed * 100.0 / stats.getCount());
    }
}
