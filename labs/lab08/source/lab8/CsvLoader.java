package lab8;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** 教学用三列 CSV，不支持带引号的逗号或多行字段。 */
public final class CsvLoader {
    public record Loaded(Dataset dataset, List<String> warnings) { }
    public static Loaded load(String name, Reader input) throws IOException {
        List<DataRecord> rows = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        Set<Long> seen = new HashSet<>();
        try (BufferedReader reader = new BufferedReader(input)) {
            if (!"id,name,score".equals(reader.readLine())) {
                throw new IOException("CSV 表头应为 id,name,score");
            }
            String line;
            int number = 1;
            while ((line = reader.readLine()) != null) {
                number++;
                try {
                    String[] fields = line.split(",", -1);
                    if (fields.length != 3) throw new IllegalArgumentException("列数错误");
                    DataRecord r = new DataRecord(Long.parseLong(fields[0].trim()),
                            fields[1].trim(), Integer.parseInt(fields[2].trim()));
                    if (!seen.add(r.id())) throw new IllegalArgumentException("学号重复");
                    rows.add(r);
                } catch (IllegalArgumentException ex) {
                    warnings.add("第 " + number + " 行跳过：" + ex.getMessage());
                }
            }
        }
        return new Loaded(new Dataset(name, rows), List.copyOf(warnings));
    }
    private CsvLoader() { }
}
