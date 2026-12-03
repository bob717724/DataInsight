package lab5;

public final class DataRecord {
    private final long id;
    private final String name;
    private final int score;

    public DataRecord(long id, String name, int score) {
        this.id = id;
        this.name = name;
        this.score = score;
    }

    public long getId() { return id; }
    public String getName() { return name; }
    public int getScore() { return score; }

    public void printInfo() {
        System.out.println(id + " " + name + " 分数=" + score);
    }
}
