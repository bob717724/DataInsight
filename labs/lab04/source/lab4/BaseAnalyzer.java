package lab4;

public abstract class BaseAnalyzer implements Analyzer {
    protected final String name;

    protected BaseAnalyzer(String name) { this.name = name; }
    public String getName() { return name; }

    @Override
    public abstract String analyze(Dataset ds);

    public final void printResult(Dataset ds) {
        System.out.println("[" + name + "] " + analyze(ds));
    }
}
