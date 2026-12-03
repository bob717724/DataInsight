package lab4;

public class MaxMinAnalyzer extends BaseAnalyzer {
    public MaxMinAnalyzer() { super("最高最低分分析器"); }

    @Override
    public String analyze(Dataset ds) {
        return "最高分=" + ds.max() + " 最低分=" + ds.min();
    }
}
