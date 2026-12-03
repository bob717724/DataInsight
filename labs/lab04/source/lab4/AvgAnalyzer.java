package lab4;

public class AvgAnalyzer extends BaseAnalyzer {
    public AvgAnalyzer() { super("平均分分析器"); }

    @Override
    public String analyze(Dataset ds) {
        return String.format(java.util.Locale.ROOT,
                "平均分=%.2f", ds.average());
    }
}
