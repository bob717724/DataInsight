package lab4;

public class Record {
    protected final long id;

    public Record(long id) { this.id = id; }
    public long getId() { return id; }
    public String summary() { return "记录 #" + id; }
}
