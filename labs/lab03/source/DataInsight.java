import java.util.Locale;

public class DataInsight {
    public static void main(String[] args) {
        Locale.setDefault(Locale.ROOT);
        System.out.println("=== DataInsight：类与对象建模 ===");
        DataRecord[] students = {
            new DataRecord(2024001L, "张三", 88),
            new DataRecord(2024002L, "李四", 92),
            new DataRecord(2024003L, "王五", 76),
            new DataRecord(2024004L, "赵六", 59),
            new DataRecord(2024005L, "钱七", 120),
            new DataRecord(2024006L, "孙八")
        };
        System.out.println("两参数构造的默认成绩: " + students[5].getScore());
        students[5].setScore(95);
        System.out.println("合法修改后的成绩: " + students[5].getScore());
        students[0].setScore(-1);
        System.out.println("非法修改后张三成绩保持: " + students[0].getScore());
        System.out.println("非法初始分数被拒绝，钱七成绩为默认值: "
                + students[4].getScore());

        Dataset dataset = new Dataset(students);
        System.out.println("\n--- 学生明细 ---");
        for (DataRecord student : students) student.printInfo();
        System.out.println("\n--- 数据集统计 ---");
        System.out.printf("记录数: %d%n", dataset.size());
        System.out.printf("平均分: %.2f%n", dataset.average());
        System.out.printf("最高分: %d%n最低分: %d%n",
                dataset.max(), dataset.min());
        System.out.printf("及格人数: %d%n及格率: %.2f%%%n",
                dataset.passCount(), dataset.passRate());
        System.out.printf("已创建 DataRecord: %d%n", DataRecord.getCount());
        System.out.printf("已创建 Dataset: %d%n", Dataset.getCount());
    }
}
