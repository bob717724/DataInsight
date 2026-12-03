package lab5;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import lab5.InvalidDataException.Reason;

public final class LoadResult {
    private final List<DataRecord> records;
    private final List<String> errors;
    private final Map<Reason, Integer> reasonCounts;

    public LoadResult(List<DataRecord> records, List<String> errors,
                      Map<Reason, Integer> reasonCounts) {
        this.records = List.copyOf(records);
        this.errors = List.copyOf(errors);
        this.reasonCounts = new EnumMap<>(reasonCounts);
    }

    public List<DataRecord> getRecords() { return records; }
    public List<String> getErrors() { return errors; }
    public int getSuccessCount() { return records.size(); }
    public int getFailureCount() { return errors.size(); }
    public int getReasonCount(Reason reason) {
        return reasonCounts.getOrDefault(reason, 0);
    }

    public void printReport() {
        System.out.println("=== 成功记录 ===");
        for (DataRecord record : records) record.printInfo();
        System.out.println("=== 跳过记录 ===");
        for (String error : errors) System.out.println(error);
        System.out.println("成功 " + getSuccessCount() + " 失败 " + getFailureCount());
        for (Reason reason : Reason.values()) {
            System.out.println(reason.getLabel() + ": " + getReasonCount(reason));
        }
    }
}
