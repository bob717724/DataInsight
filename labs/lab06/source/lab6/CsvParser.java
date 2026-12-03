package lab6;

import java.util.ArrayList;
import java.util.List;

public final class CsvParser {
    private CsvParser() { }

    // 本实验采用 id,name,score,className 四字段的简单 CSV。
    public static DataRecord parseLine(String line) {
        if (line == null || line.trim().isEmpty()) {
            throw new IllegalArgumentException("CSV 行不能为空");
        }
        String[] fields = line.split(",", -1);
        if (fields.length != 4) {
            throw new IllegalArgumentException("CSV 每行必须有 4 个字段");
        }
        for (int i = 0; i < fields.length; i++) {
            fields[i] = fields[i].trim();
            if (fields[i].isEmpty()) {
                throw new IllegalArgumentException("CSV 字段不能为空");
            }
        }
        long id = Long.parseLong(fields[0]);
        int score = Integer.parseInt(fields[2]);
        return new DataRecord(id, fields[1], score, fields[3]);
    }

    public static List<DataRecord> parse(String[] lines) {
        if (lines == null) {
            throw new IllegalArgumentException("CSV 数组不能为 null");
        }
        List<DataRecord> records = new ArrayList<>();
        for (String line : lines) {
            records.add(parseLine(line));
        }
        return records;
    }
}
