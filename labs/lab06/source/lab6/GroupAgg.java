package lab6;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

public final class GroupAgg {
    private GroupAgg() { }

    public static String[] sampleCsv() {
        return new String[] {
            " 2024001 , 张三 , 95 , 软件2401 ",
            "2024002,李四,82,软件2401",
            "2024003,王五,55,软件2402",
            "2024004,赵六,71,软件2402",
            "2024005,钱七,60,软件2401",
            "2024006,孙八,100,软件2402",
            "2024007,周九,88,大数据2401",
            "2024008,吴十,90,大数据2401"
        };
    }

    public static String grade(int score) {
        if (score < 0 || score > 100) {
            throw new IllegalArgumentException("非法分数");
        }
        if (score >= 90) return "A";
        if (score >= 80) return "B";
        if (score >= 60) return "C";
        return "D";
    }

    public static Map<String, Integer> distribution(List<DataRecord> rs) {
        Map<String, Integer> dist = new HashMap<>();
        for (DataRecord r : rs) {
            dist.merge(grade(r.getScore()), 1, Integer::sum);
        }
        return dist;
    }

    public static Map<String, List<DataRecord>> groupByClass(
            List<DataRecord> records) {
        Map<String, List<DataRecord>> groups = new HashMap<>();
        for (DataRecord r : records) {
            groups.computeIfAbsent(r.getClassName(),
                    key -> new ArrayList<>()).add(r);
        }
        return groups;
    }

    public static double average(List<DataRecord> records) {
        if (records.isEmpty()) {
            throw new IllegalArgumentException("空分组没有平均分");
        }
        long total = 0;
        for (DataRecord r : records) total += r.getScore();
        return total / (double) records.size();
    }

    public static String recordReport(List<DataRecord> records) {
        StringBuilder report = new StringBuilder("CSV 解析与 List 遍历报告\n");
        report.append("学号 | 姓名 | 分数 | 班级 | 等级\n");
        for (DataRecord r : records) {
            report.append(r.getId()).append(" | ")
                  .append(r.getName()).append(" | ")
                  .append(r.getScore()).append(" | ")
                  .append(r.getClassName()).append(" | ")
                  .append(grade(r.getScore())).append('\n');
        }
        return report.append("记录数 = ").append(records.size())
                     .append('\n').toString();
    }

    public static String aggregateReport(List<DataRecord> records) {
        Set<String> classes = new HashSet<>();
        for (DataRecord r : records) classes.add(r.getClassName());
        StringBuilder report = new StringBuilder("集合与分组聚合报告\n");
        report.append("不重复班级 = ").append(new TreeSet<>(classes))
              .append("\n班级数 = ").append(classes.size()).append('\n');
        Map<String, Integer> dist = distribution(records);
        for (String level : List.of("A", "B", "C", "D")) {
            report.append(level).append(" : ")
                  .append(dist.getOrDefault(level, 0)).append(" 人\n");
        }
        Map<String, List<DataRecord>> groups = groupByClass(records);
        for (String className : new TreeSet<>(groups.keySet())) {
            List<DataRecord> group = groups.get(className);
            report.append(String.format(Locale.ROOT,
                    "%s：%d 人，平均分 %.2f%n",
                    className, group.size(), average(group)));
        }
        if (records.isEmpty()) report.append("暂无记录，无班级平均分。\n");
        return report.toString();
    }

    public static void main(String[] args) {
        List<DataRecord> records = CsvParser.parse(sampleCsv());
        if (args.length == 0 || args[0].equals("csv")) {
            System.out.print(recordReport(records));
        }
        if (args.length == 0 || args[0].equals("aggregate")) {
            System.out.print(aggregateReport(records));
        }
    }
}
