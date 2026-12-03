package lab8;

import java.util.LinkedHashMap;
import java.util.Map;

public final class GradeAnalyzer implements Analyzer {
    @Override
    public String analyze(Dataset data) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (String grade : new String[] {"A", "B", "C", "D"}) counts.put(grade, 0);
        for (DataRecord r : data.records()) counts.merge(r.grade(), 1, Integer::sum);
        return "集合聚合：" + counts;
    }
}
