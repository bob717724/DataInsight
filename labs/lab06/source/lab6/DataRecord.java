package lab6;

public final class DataRecord {
    private final long id;
    private final String name;
    private final int score;
    private final String className;

    public DataRecord(long id, String name, int score, String className) {
        if (name == null || name.trim().isEmpty()
                || className == null || className.trim().isEmpty()) {
            throw new IllegalArgumentException("姓名和班级不能为空");
        }
        if (score < 0 || score > 100) {
            throw new IllegalArgumentException("分数必须在 0 到 100 之间");
        }
        this.id = id;
        this.name = name.trim();
        this.score = score;
        this.className = className.trim();
    }

    public long getId() { return id; }
    public String getName() { return name; }
    public int getScore() { return score; }
    public String getClassName() { return className; }
}
