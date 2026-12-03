package lab8;

import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public final class DataInsight {
    public static Dataset loadSample(boolean verbose) throws Exception {
        CsvLoader.Loaded loaded = CsvLoader.load("sample",
                Files.newBufferedReader(Path.of("data/scores.csv"), StandardCharsets.UTF_8));
        if (verbose) {
            loaded.warnings().forEach(System.out::println);
            System.out.printf("CSV：有效 %d 条，跳过 %d 条脏数据%n",
                    loaded.dataset().records().size(), loaded.warnings().size());
        }
        return loaded.dataset();
    }
    public static void demo() throws Exception {
        Dataset data = loadSample(true);
        List<Analyzer> analyzers = AnalyzerRegistry.load(Path.of("config/analyzers.txt"));
        System.out.println("已加载分析器：" + analyzers.stream()
                .map(a -> a.getClass().getSimpleName()).toList());
        for (Analyzer analyzer : analyzers) System.out.println(analyzer.analyze(data));
        // 真正经 Socket 获取 CSV，随后解析网络响应并持久化。
        try (AnalysisServer server = new AnalysisServer(0, Map.of(data.name(), data), analyzers)) {
            String csv = AnalysisClient.request("127.0.0.1", server.port(), "FETCH sample");
            Dataset fetched = CsvLoader.load("from-network", new StringReader(csv)).dataset();
            if (!data.records().equals(fetched.records())) throw new IllegalStateException("传输不一致");
            System.out.println("TCP FETCH sample：成功接收并解析 " + fetched.records().size() + " 条");
            JdbcStore.insertBatch(fetched.records());
        }
        JdbcStore.queryReport();
    }
    public static void network() throws Exception {
        Dataset data = loadSample(false);
        List<Analyzer> analyzers = AnalyzerRegistry.load(Path.of("config/analyzers.txt"));
        try (AnalysisServer server = new AnalysisServer(0, Map.of(data.name(), data), analyzers)) {
            ExecutorService clients = Executors.newFixedThreadPool(3);
            CountDownLatch ready = new CountDownLatch(3);
            CountDownLatch start = new CountDownLatch(1);
            List<Future<String>> responses = new ArrayList<>();
            try {
                for (int i = 0; i < 3; i++) responses.add(clients.submit(() -> {
                    ready.countDown();
                    start.await();
                    return AnalysisClient.request("127.0.0.1", server.port(), "sample");
                }));
                if (!ready.await(5, TimeUnit.SECONDS)) throw new IllegalStateException("客户端未就绪");
                System.out.println("3 个客户端已就绪，同一启动信号后并发发送 sample");
                start.countDown();
                for (int i = 0; i < responses.size(); i++) {
                    String response = responses.get(i).get(10, TimeUnit.SECONDS);
                    if (!response.contains("平均 75.83")) throw new IllegalStateException("结果异常");
                    System.out.println("客户端 " + (i + 1) + "：\n" + response.strip());
                }
                try {
                    AnalysisClient.request("127.0.0.1", server.port(), "missing");
                    throw new IllegalStateException("不存在的数据集应被拒绝");
                } catch (java.io.IOException expected) {
                    if (!expected.getMessage().startsWith("ERR 未找到数据集")) throw expected;
                    System.out.println("未知数据集：已正确返回错误响应");
                }
            } finally {
                start.countDown();
                clients.shutdownNow();
            }
        }
    }
    public static void main(String[] args) throws Exception {
        String mode = args.length == 0 ? "demo" : args[0];
        switch (mode) {
            case "demo" -> demo();
            case "network" -> network();
            case "reset" -> JdbcStore.reset();
            case "security" -> SecurityDemo.main(new String[0]);
            case "query" -> JdbcStore.queryReport();
            default -> throw new IllegalArgumentException("支持 reset/demo/network/security/query");
        }
    }
    private DataInsight() { }
}
