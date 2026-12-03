package lab6;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class CollectionChecks {
    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
    private static void reject(Runnable action) {
        try { action.run(); }
        catch (IllegalArgumentException expected) { return; }
        throw new AssertionError("应拒绝非法输入");
    }
    public static void main(String[] args) {
        List<DataRecord> rs = CsvParser.parse(GroupAgg.sampleCsv());
        check(rs instanceof ArrayList && rs.size() == 8, "ArrayList/数量");
        check(rs.get(0).getId() == 2024001L
                && rs.get(0).getName().equals("张三")
                && rs.get(0).getClassName().equals("软件2401"), "trim/类型转换");
        check(rs.get(7).getName().equals("吴十"), "List 保持输入顺序");
        System.out.println("PASS 1：CSV split/trim、包装类解析、ArrayList 顺序");

        Map<String, Integer> dist = GroupAgg.distribution(rs);
        check(dist.equals(Map.of("A", 3, "B", 2, "C", 2, "D", 1)), "等级人数");
        check(dist.values().stream().mapToInt(Integer::intValue).sum() == 8,
                "人数守恒");
        System.out.println("PASS 2：merge 等级分布 A=3、B=2、C=2、D=1");

        Map<String, List<DataRecord>> groups = GroupAgg.groupByClass(rs);
        check(groups.size() == 3, "班级去重");
        check(groups.get("软件2401").size() == 3
                && groups.get("软件2402").size() == 3
                && groups.get("大数据2401").size() == 2, "分组人数");
        check(GroupAgg.average(groups.get("软件2401")) == 79.0, "均值 79");
        check(Math.abs(GroupAgg.average(groups.get("软件2402")) - 226.0 / 3) < 1e-10,
                "浮点均值");
        check(GroupAgg.average(groups.get("大数据2401")) == 89.0, "均值 89");
        check(GroupAgg.aggregateReport(rs).contains("班级数 = 3"), "Set 报告");
        System.out.println("PASS 3：班级数 3；均值 79.00、75.33、89.00");

        for (int score = 0; score <= 100; score++) {
            String expected = score < 60 ? "D" : score < 80 ? "C"
                    : score < 90 ? "B" : "A";
            check(GroupAgg.grade(score).equals(expected), "等级边界 " + score);
        }
        reject(() -> GroupAgg.grade(-1));
        reject(() -> GroupAgg.grade(101));
        System.out.println("PASS 4：0 到 100 的全部整数等级及越界输入");

        for (String line : new String[] {null, "", "1,张三,90", "1,张三,90,",
                "1,,90,软件2401", "abc,张三,90,软件2401",
                "1,张三,abc,软件2401", "1,张三,-1,软件2401",
                "1,张三,101,软件2401", "1,张三,90,软件2401,多余"}) {
            reject(() -> CsvParser.parseLine(line));
        }
        check(CsvParser.parseLine("1,甲,0,一班").getScore() == 0, "0 合法");
        check(CsvParser.parseLine("2,乙,100,二班").getScore() == 100, "100 合法");
        reject(() -> CsvParser.parse(null));
        System.out.println("PASS 5：缺失/空字段/非数字/越界均被拒绝");

        List<DataRecord> empty = CsvParser.parse(new String[0]);
        check(GroupAgg.groupByClass(empty).isEmpty(), "空分组");
        check(GroupAgg.distribution(empty).isEmpty(), "空等级映射");
        check(GroupAgg.recordReport(empty).contains("记录数 = 0"), "空 List 报告");
        check(GroupAgg.aggregateReport(empty).contains("暂无记录"), "空聚合报告");
        reject(() -> GroupAgg.average(empty));
        List<DataRecord> one = List.of(new DataRecord(1, "甲", 60, "一班"));
        check(GroupAgg.average(one) == 60.0, "单记录");
        check(GroupAgg.aggregateReport(one).contains("A : 0 人"), "缺失等级显示 0");
        System.out.println("PASS 6：空输入、单记录与缺失等级，不发生除零");
        System.out.println("全部 6 组验证通过。");
    }
}
