package lab4;

import java.util.ServiceLoader;

public class AnalyzerChecks {
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static Dataset dataset(int... scores) {
        ScoreRecord[] records = new ScoreRecord[scores.length];
        for (int i = 0; i < scores.length; i++) {
            records[i] = new ScoreRecord(i + 1, scores[i]);
        }
        return new Dataset(records);
    }

    private static void rejects(Runnable action) {
        try { action.run(); }
        catch (IllegalArgumentException expected) { return; }
        throw new AssertionError("应拒绝非法数据");
    }

    public static void main(String[] args) throws ReflectiveOperationException {
        Record[] mixed = {new ScoreRecord(1, 88),
                new SensorRecord(2, 23.5, "℃"), new SalesRecord(3, 1299.50)};
        check(mixed[0].summary().equals("成绩 #1 分数=88"), "成绩重写");
        check(mixed[1].summary().equals("传感器 #2 读数=23.5 ℃"), "传感器重写");
        check(mixed[2].summary().equals("销售 #3 金额=1299.50 元"), "销售重写");
        check(new Record(9).summary().equals("记录 #9"), "父类方法");
        int count = 0, sum = 0;
        for (Record record : mixed) {
            if (record instanceof ScoreRecord) {
                count++; sum += ((ScoreRecord) record).getScore();
            }
        }
        check(count == 1 && sum == 88, "仅统计成绩子类");
        System.out.println("[通过] 三种重写、动态绑定、super 与 instanceof 筛选");

        Dataset ds = dataset(88, 92, 59, 76, 95);
        check(ds.average() == 82 && ds.max() == 95 && ds.min() == 59,
                "平均与极值");
        check(ds.passCount() == 4 && ds.passRate() == 80, "及格统计");
        check(new AvgAnalyzer().analyze(ds).equals("平均分=82.00"), "平均分析器");
        check(new PassRateAnalyzer().analyze(ds)
                .equals("及格人数=4/5 及格率=80.00%"), "及格率分析器");
        check(new MaxMinAnalyzer().analyze(ds)
                .equals("最高分=95 最低分=59"), "极值分析器");
        check(new DistributionAnalyzer().analyze(ds)
                .equals("等级分布 A=2 B=1 C=1 D=1"), "分布分析器");
        System.out.println("[通过] 样例全部统计指标与四个分析器");

        Dataset boundaries = dataset(0, 59, 60, 79, 80, 89, 90, 100);
        check(new DistributionAnalyzer().analyze(boundaries)
                .equals("等级分布 A=2 B=2 C=2 D=2"), "等级边界");
        check(boundaries.passCount() == 6 && boundaries.passRate() == 75,
                "60 分及格边界");
        check(dataset(100).average() == 100 && dataset(0).passRate() == 0,
                "单条记录");
        System.out.println("[通过] 0/59/60/79/80/89/90/100 边界及单条记录");

        rejects(() -> new ScoreRecord(1, -1));
        rejects(() -> new ScoreRecord(1, 101));
        rejects(() -> new Dataset(null));
        rejects(() -> dataset());
        rejects(() -> new Dataset(new ScoreRecord[]{null}));
        ScoreRecord[] input = {new ScoreRecord(1, 88)};
        Dataset copied = new Dataset(input);
        input[0] = new ScoreRecord(2, 0);
        copied.getRecords()[0] = new ScoreRecord(3, 0);
        check(copied.average() == 88, "内部数组保护");
        System.out.println("[通过] 非法成绩、空集、null 拒绝与数组封装");

        int providers = 0;
        for (Analyzer analyzer : ServiceLoader.load(Analyzer.class)) {
            check(analyzer instanceof BaseAnalyzer, "抽象基类复用");
            check(analyzer.getClass().getMethod("printResult", Dataset.class)
                    .getDeclaringClass() == BaseAnalyzer.class, "继承公共打印方法");
            providers++;
        }
        check(providers == 4, "应加载四个服务实现");
        System.out.println("[通过] 四个服务实现与 BaseAnalyzer 打印方法复用");
        System.out.println("全部 5 组验证通过。");
    }
}
