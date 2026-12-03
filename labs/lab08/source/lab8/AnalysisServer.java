package lab8;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/** 一次连接处理一个请求，以单独一行的点号结束响应。 */
public final class AnalysisServer implements AutoCloseable {
    private final ServerSocket server;
    private final ExecutorService workers;
    private final Thread acceptor;
    private final Map<String, Dataset> datasets;
    private final List<Analyzer> analyzers;
    private volatile boolean running = true;

    public AnalysisServer(int port, Map<String, Dataset> datasets,
                          List<Analyzer> analyzers) throws IOException {
        this.datasets = Map.copyOf(datasets);
        this.analyzers = List.copyOf(analyzers);
        server = new ServerSocket(port, 50, InetAddress.getByName("127.0.0.1"));
        AtomicInteger sequence = new AtomicInteger();
        workers = Executors.newFixedThreadPool(4,
                job -> new Thread(job, "socket-worker-" + sequence.incrementAndGet()));
        acceptor = new Thread(this::acceptLoop, "socket-acceptor");
        acceptor.start();
    }
    public int port() { return server.getLocalPort(); }
    public void await() throws InterruptedException { acceptor.join(); }
    private void acceptLoop() {
        while (running) {
            try {
                Socket socket = server.accept();
                workers.submit(() -> handle(socket));
            } catch (IOException ex) {
                if (running) System.err.println("接收失败：" + ex.getClass().getSimpleName());
            }
        }
    }
    private void handle(Socket socket) {
        try (socket;
             BufferedReader in = new BufferedReader(new InputStreamReader(
                     socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true,
                     StandardCharsets.UTF_8)) {
            socket.setSoTimeout(5000);
            String request = in.readLine();
            if (request == null) return;
            boolean fetch = request.startsWith("FETCH ");
            String name = fetch ? request.substring(6)
                    : request.startsWith("ANALYZE ") ? request.substring(8) : request;
            Dataset dataset = datasets.get(name);
            if (dataset == null) {
                out.println("ERR 未找到数据集：" + name);
            } else if (fetch) {
                out.print(dataset.toCsv());
            } else {
                out.println("OK 数据集=" + name + " 处理线程=" + Thread.currentThread().getName());
                try {
                    for (Analyzer analyzer : analyzers) out.println(analyzer.analyze(dataset));
                } catch (Exception ex) {
                    out.println("ERR 分析失败：" + ex.getClass().getSimpleName());
                }
            }
            out.println(".");
        } catch (IOException ex) {
            System.err.println("连接结束：" + ex.getClass().getSimpleName());
        }
    }
    @Override
    public void close() throws IOException {
        running = false;
        server.close();
        workers.shutdown();
        try {
            acceptor.join(1000);
            if (!workers.awaitTermination(6, TimeUnit.SECONDS)) workers.shutdownNow();
        } catch (InterruptedException ex) {
            workers.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
    public static void main(String[] args) throws Exception {
        Dataset data = DataInsight.loadSample(false);
        int port = args.length == 0 ? 9098 : Integer.parseInt(args[0]);
        try (AnalysisServer server = new AnalysisServer(port, Map.of(data.name(), data),
                AnalyzerRegistry.load(java.nio.file.Path.of("config/analyzers.txt")))) {
            System.out.println("AnalysisServer 监听 127.0.0.1:" + server.port());
            server.await();
        }
    }
}
