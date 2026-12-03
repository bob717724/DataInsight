package lab8;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** 本地可信配置指定实现类，主程序只依赖 Analyzer 接口。 */
public final class AnalyzerRegistry {
    public static List<Analyzer> load(Path file) throws Exception {
        List<Analyzer> analyzers = new ArrayList<>();
        for (String line : Files.readAllLines(file)) {
            String name = line.trim();
            if (!name.isEmpty() && !name.startsWith("#")) {
                Class<? extends Analyzer> type = Class.forName(name).asSubclass(Analyzer.class);
                analyzers.add(type.getDeclaredConstructor().newInstance());
            }
        }
        if (analyzers.isEmpty()) throw new IOException("未配置分析器");
        return List.copyOf(analyzers);
    }
    private AnalyzerRegistry() { }
}
