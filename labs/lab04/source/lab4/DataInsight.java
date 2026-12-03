package lab4;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.ServiceLoader;

public class DataInsight {
    public static void main(String[] args) {
        Record[] records = {
            new ScoreRecord(1, 88), new SensorRecord(2, 23.5, "℃"),
            new SalesRecord(3, 1299.50), new ScoreRecord(4, 92),
            new ScoreRecord(5, 59), new ScoreRecord(6, 76),
            new ScoreRecord(7, 95)
        };
        System.out.println("=== 任务一：继承与多态 ===");
        List<ScoreRecord> scores = new ArrayList<>();
        long sum = 0;
        for (Record record : records) {
            System.out.println(record.summary());
            if (record instanceof ScoreRecord) {
                ScoreRecord scoreRecord = (ScoreRecord) record;
                scores.add(scoreRecord);
                sum += scoreRecord.getScore();
            }
        }
        if (scores.isEmpty()) {
            System.out.println("没有成绩记录，无法计算平均分。");
            return;
        }
        System.out.printf(Locale.ROOT, "成绩记录=%d 平均分=%.2f%n",
                scores.size(), (double) sum / scores.size());
        Dataset ds = new Dataset(scores.toArray(new ScoreRecord[0]));

        List<Analyzer> loaded = new ArrayList<>();
        for (Analyzer analyzer : ServiceLoader.load(Analyzer.class)) {
            loaded.add(analyzer);
        }
        Analyzer[] analyzers = loaded.toArray(new Analyzer[0]);
        if (analyzers.length == 0) {
            throw new IllegalStateException("未配置分析器服务，请使用 run.sh");
        }
        System.out.println("\n=== 任务二：Analyzer[] 统一调用 ===");
        System.out.println("已加载分析器=" + analyzers.length);
        for (Analyzer analyzer : analyzers) {
            System.out.println(analyzer.analyze(ds));
        }

        System.out.println("\n=== 任务三：复用 BaseAnalyzer.printResult ===");
        for (Analyzer analyzer : analyzers) {
            if (analyzer instanceof BaseAnalyzer) {
                ((BaseAnalyzer) analyzer).printResult(ds);
            }
        }
    }
}
