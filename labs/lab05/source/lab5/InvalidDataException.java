package lab5;

public class InvalidDataException extends Exception {
    private static final long serialVersionUID = 1L;

    public enum Reason {
        MISSING_FIELD("字段缺失"),
        NON_NUMERIC_SCORE("分数非数字"),
        OUT_OF_RANGE("分数越界"),
        INVALID_ID("学号非数字"),
        WRONG_FIELD_COUNT("字段数量错误");

        private final String label;
        Reason(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

    private final Reason reason;

    public InvalidDataException(Reason reason, String detail) {
        this(reason, detail, null);
    }

    public InvalidDataException(Reason reason, String detail, Throwable cause) {
        super(reason.getLabel() + ": " + detail, cause);
        this.reason = reason;
    }

    public Reason getReason() { return reason; }
}
