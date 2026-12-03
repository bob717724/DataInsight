package lab4;

public class PassRateAnalyzer extends BaseAnalyzer {
    public PassRateAnalyzer() { super("及格率分析器"); }

    @Override
    public String analyze(Dataset ds) {
        return String.format(java.util.Locale.ROOT,
                "及格人数=%d/%d 及格率=%.2f%%",
                ds.passCount(), ds.size(), ds.passRate());
    }
}
