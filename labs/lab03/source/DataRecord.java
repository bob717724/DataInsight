public class DataRecord {
    private long id;
    private String name;
    private int score;
    private static int count = 0;
    public static final int PASS_LINE = 60;

    public DataRecord(long id, String name, int score) {
        this.id = id;
        this.name = name;
        setScore(score);
        count++;
    }

    public DataRecord(long id, String name) {
        this(id, name, 0);
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getScore() { return score; }

    public void setScore(int score) {
        if (score < 0 || score > 100) {
            System.out.println("非法分数忽略: " + score);
            return;
        }
        this.score = score;
    }

    public boolean isPass() {
        return score >= PASS_LINE;
    }

    public String grade() {
        if (score >= 90) return "A";
        if (score >= 80) return "B";
        if (score >= PASS_LINE) return "C";
        return "D";
    }

    public void printInfo() {
        System.out.printf("%d %s 分数=%d 等级=%s 及格=%s%n",
                id, name, score, grade(), isPass() ? "是" : "否");
    }

    public static int getCount() { return count; }
}
