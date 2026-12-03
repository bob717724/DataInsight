package lab5;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lab5.InvalidDataException.Reason;

public class RobustLoader {
    public static DataRecord parseLine(String line) throws InvalidDataException {
        if (line == null || line.isBlank()) {
            throw new InvalidDataException(Reason.MISSING_FIELD, "空行或 null");
        }
        String[] fields = line.split(",", -1); // 保留末尾空字段
        if (fields.length < 3) {
            throw new InvalidDataException(Reason.MISSING_FIELD, "应有学号、姓名、分数");
        }
        if (fields.length > 3) {
            throw new InvalidDataException(Reason.WRONG_FIELD_COUNT, "应有 3 个字段");
        }
        for (int i = 0; i < fields.length; i++) {
            fields[i] = fields[i].trim();
            if (fields[i].isEmpty()) {
                throw new InvalidDataException(Reason.MISSING_FIELD, "第 " + (i + 1) + " 个字段为空");
            }
        }
        long id;
        try {
            id = Long.parseLong(fields[0]);
        } catch (NumberFormatException e) {
            throw new InvalidDataException(Reason.INVALID_ID, fields[0], e);
        }
        int score;
        try {
            score = Integer.parseInt(fields[2]);
        } catch (NumberFormatException e) {
            throw new InvalidDataException(Reason.NON_NUMERIC_SCORE, fields[2], e);
        }
        if (score < 0 || score > 100) {
            throw new InvalidDataException(Reason.OUT_OF_RANGE, fields[2]);
        }
        return new DataRecord(id, fields[1], score);
    }

    public static LoadResult loadData(String[] lines) {
        Objects.requireNonNull(lines, "输入数组不能为 null");
        List<DataRecord> records = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        Map<Reason, Integer> counts = new EnumMap<>(Reason.class);
        for (int i = 0; i < lines.length; i++) {
            try {
                records.add(parseLine(lines[i]));
            } catch (InvalidDataException e) {
                errors.add("第 " + (i + 1) + " 行跳过 → " + e.getMessage());
                counts.put(e.getReason(), counts.getOrDefault(e.getReason(), 0) + 1);
            }
        }
        return new LoadResult(records, errors, counts);
    }

    public static void main(String[] args) {
        boolean extended = args.length > 0 && "extended".equals(args[0]);
        String[] lines = extended ? DemoData.extended() : DemoData.sample();
        System.out.println(extended ? "扩展数据：15 行" : "课程示例：5 行");
        loadData(lines).printReport();
    }
}
