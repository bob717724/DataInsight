public class Dataset {
    private final DataRecord[] records;
    private static int count = 0;

    public Dataset(DataRecord[] records) {
        if (records == null) {
            throw new IllegalArgumentException("记录数组不能为 null");
        }
        for (DataRecord record : records) {
            if (record == null) {
                throw new IllegalArgumentException("记录不能为 null");
            }
        }
        this.records = records.clone();
        count++;
    }

    public int size() { return records.length; }

    private void requireNonEmpty() {
        if (records.length == 0) {
            throw new IllegalStateException("空数据集无可统计的成绩");
        }
    }

    public double average() {
        requireNonEmpty();
        long sum = 0;
        for (DataRecord record : records) sum += record.getScore();
        return (double) sum / records.length;
    }

    public int max() {
        requireNonEmpty();
        int result = records[0].getScore();
        for (DataRecord record : records) {
            if (record.getScore() > result) result = record.getScore();
        }
        return result;
    }

    public int min() {
        requireNonEmpty();
        int result = records[0].getScore();
        for (DataRecord record : records) {
            if (record.getScore() < result) result = record.getScore();
        }
        return result;
    }

    public int passCount() {
        int result = 0;
        for (DataRecord record : records) {
            if (record.isPass()) result++;
        }
        return result;
    }

    public double passRate() {
        requireNonEmpty();
        return passCount() * 100.0 / records.length;
    }

    public static int getCount() { return count; }
}
