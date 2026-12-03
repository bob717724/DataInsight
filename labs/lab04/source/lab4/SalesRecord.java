package lab4;

public class SalesRecord extends Record {
    private final double amount;

    public SalesRecord(long id, double amount) {
        super(id);
        this.amount = amount;
    }

    @Override
    public String summary() {
        return String.format(java.util.Locale.ROOT,
                "销售 #%d 金额=%.2f 元", id, amount);
    }
}
