package lab4;

public class DistributionAnalyzer extends BaseAnalyzer {
    public DistributionAnalyzer() { super("等级分布分析器"); }

    @Override
    public String analyze(Dataset ds) {
        int a = 0, b = 0, c = 0, d = 0;
        for (ScoreRecord record : ds.getRecords()) {
            int score = record.getScore();
            if (score >= 90) a++;
            else if (score >= 80) b++;
            else if (score >= 60) c++;
            else d++;
        }
        return "等级分布 A=" + a + " B=" + b + " C=" + c + " D=" + d;
    }
}
