package lab8;

import java.util.List;

public record Dataset(String name, List<DataRecord> records) {
    public Dataset {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("数据集名称不能为空");
        }
        records = List.copyOf(records);
    }
    public String toCsv() {
        StringBuilder csv = new StringBuilder("id,name,score\n");
        for (DataRecord r : records) {
            csv.append(r.id()).append(',').append(r.name())
               .append(',').append(r.score()).append('\n');
        }
        return csv.toString();
    }
}
