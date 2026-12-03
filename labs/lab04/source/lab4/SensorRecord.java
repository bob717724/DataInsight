package lab4;

public class SensorRecord extends Record {
    private final double value;
    private final String unit;

    public SensorRecord(long id, double value, String unit) {
        super(id);
        this.value = value;
        this.unit = unit;
    }

    @Override
    public String summary() {
        return String.format(java.util.Locale.ROOT,
                "传感器 #%d 读数=%.1f %s", id, value, unit);
    }
}
