package lab8;

/** 不可变成绩对象：无效数据不得进入分析或数据库。 */
public record DataRecord(long id, String name, int score) {
    public DataRecord {
        if (id <= 0 || name == null || name.isBlank() || name.length() > 50) {
            throw new IllegalArgumentException("学号/姓名不合法");
        }
        if (score < 0 || score > 100) {
            throw new IllegalArgumentException("分数不在 0~100");
        }
    }
    public boolean isPass() { return score >= 60; }
    public String grade() {
        if (score >= 90) return "A";
        if (score >= 80) return "B";
        if (score >= 60) return "C";
        return "D";
    }
}
