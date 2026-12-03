package lab8;

import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;

public final class ModelChecks {
    private static void check(boolean condition, String reason) {
        if (!condition) throw new AssertionError(reason);
    }
    public static void main(String[] args) throws Exception {
        for (int score = 0; score <= 100; score++) {
            DataRecord row = new DataRecord(1, "边界", score);
            check(row.isPass() == (score >= 60), "及格边界");
            check(row.grade().equals(score >= 90 ? "A" : score >= 80 ? "B" : score >= 60 ? "C" : "D"), "等级边界");
        }
        for (int score : new int[] {-1, 101}) {
            try { new DataRecord(1, "非法", score); throw new AssertionError("非法分数应拒绝"); }
            catch (IllegalArgumentException expected) { }
        }
        System.out.println("PASS 1：0~100 全部分数及分数上下界");
        ArrayList<DataRecord> original = new ArrayList<>(List.of(new DataRecord(1, "测试", 88)));
        Dataset isolated = new Dataset("copy", original);
        original.clear();
        check(isolated.records().size() == 1, "防御性复制");
        try { isolated.records().clear(); throw new AssertionError("应不可修改"); }
        catch (UnsupportedOperationException expected) { }
        System.out.println("PASS 2：不可变对象和数据集防御性复制");
        String csv = "id,name,score\n1,甲,88\n2,乙,120\n3,丙,abc\n4,缺列\n1,重复,92\n";
        CsvLoader.Loaded loaded = CsvLoader.load("test", new StringReader(csv));
        check(loaded.dataset().records().size() == 1 && loaded.warnings().size() == 4, "跳过脏数据");
        try { CsvLoader.load("bad", new StringReader("wrong\n")); throw new AssertionError("表头应拒绝"); }
        catch (IOException expected) { }
        System.out.println("PASS 3：越界、非整数、缺列、重复学号和错误表头");
        Dataset sample = DataInsight.loadSample(false);
        check(sample.records().size() == 6, "样例记录数");
        check(new BasicAnalyzer().analyze(sample).contains("总分 455 平均 75.83"), "基础统计");
        check(new GradeAnalyzer().analyze(sample).contains("{A=2, B=1, C=1, D=2}"), "等级聚合");
        check(new ParallelAnalyzer().analyze(sample).contains("总分 455 平均 75.83"), "并行合并");
        System.out.println("PASS 4：串行、等级聚合与并行统计相符");
        Dataset empty = new Dataset("empty", List.of());
        check(new BasicAnalyzer().analyze(empty).contains("无有效记录"), "空数据集");
        check(new ParallelAnalyzer().analyze(empty).contains("无有效记录"), "空并行数据集");
        check(AnalyzerRegistry.load(java.nio.file.Path.of("config/analyzers.txt")).size() == 3, "插件注册");
        System.out.println("PASS 5：空数据集不除零，三个分析器从配置动态加载");
        check(CsvLoader.load("roundtrip", new StringReader(sample.toCsv())).dataset().records()
                .equals(sample.records()), "CSV往返");
        System.out.println("PASS 6：CSV 编码/解析往返保留全部记录");
        System.out.println("全部 6 组模型测试通过；网络/JDBC/事务结果由各运行入口另行验证。");
    }
    private ModelChecks() { }
}
