package lab8;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public final class AnalysisClient {
    public static String request(String host, int port, String request) throws IOException {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), 5000);
            socket.setSoTimeout(5000);
            try (BufferedReader in = new BufferedReader(new InputStreamReader(
                    socket.getInputStream(), StandardCharsets.UTF_8));
                 PrintWriter out = new PrintWriter(socket.getOutputStream(), true,
                         StandardCharsets.UTF_8)) {
                out.println(request);
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) {
                    if (line.equals(".")) return response.toString();
                    if (line.startsWith("ERR ")) throw new IOException(line);
                    response.append(line).append('\n');
                }
                throw new IOException("响应在结束标记前中断");
            }
        }
    }
    public static void main(String[] args) throws IOException {
        if (args.length != 3) {
            throw new IllegalArgumentException("用法：AnalysisClient 主机 端口 数据集名");
        }
        System.out.print(request(args[0], Integer.parseInt(args[1]), args[2]));
    }
    private AnalysisClient() { }
}
