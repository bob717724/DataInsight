package lab4;

public class Dataset {
    private final ScoreRecord[] records;

    public Dataset(ScoreRecord[] records) {
        if (records == null || records.length == 0) {
            throw new IllegalArgumentException("数据集不能为空");
        }
        for (ScoreRecord record : records) {
            if (record == null) {
                throw new IllegalArgumentException("记录不能为 null");
            }
        }
        this.records = records.clone();
    }

    public int size() { return records.length; }
    public ScoreRecord[] getRecords() { return records.clone(); }

    public double average() {
        long sum = 0;
        for (ScoreRecord record : records) sum += record.getScore();
        return (double) sum / records.length;
    }

    public int max() {
        int result = records[0].getScore();
        for (ScoreRecord record : records) {
            if (record.getScore() > result) result = record.getScore();
        }
        return result;
    }

    public int min() {
        int result = records[0].getScore();
        for (ScoreRecord record : records) {
            if (record.getScore() < result) result = record.getScore();
        }
        return result;
    }

    public int passCount() {
        int count = 0;
        for (ScoreRecord record : records) {
            if (record.getScore() >= 60) count++;
        }
        return count;
    }

    public double passRate() { return passCount() * 100.0 / size(); }
}
