package com.datainsight.network;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public final class ChatClient {
    private ChatClient() { }

    public static void main(String[] args) throws IOException {
        String host = args.length > 0 ? args[0] : "127.0.0.1";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : ChatServer.DEFAULT_PORT;
        String name = args.length > 2 ? args[2] : "";
        if (name.contains("\r") || name.contains("\n")) {
            throw new IllegalArgumentException("昵称必须为单行文本");
        }

        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), 5000);
            try (BufferedReader input = new BufferedReader(
                         new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                 BufferedWriter output = new BufferedWriter(
                         new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8))) {
                sendLine(output, name);
                System.out.printf("[客户端] 已连接 %s:%d，昵称参数：%s%n", host, port, name);
                Thread sender = new Thread(() -> sendKeyboard(socket, output), "键盘发送");
                sender.setDaemon(true);
                sender.start();

                String line;
                while ((line = input.readLine()) != null) {
                    System.out.println(line);
                }
            }
        }
    }

    private static void sendKeyboard(Socket socket, BufferedWriter output) {
        BufferedReader keyboard = new BufferedReader(
                new InputStreamReader(System.in, StandardCharsets.UTF_8));
        try {
            String line;
            while ((line = keyboard.readLine()) != null) {
                line = line.strip();
                if (line.isEmpty()) continue;
                sendLine(output, line);
                if (line.equalsIgnoreCase("/quit")) break;
            }
            socket.shutdownOutput();
        } catch (IOException failure) {
            if (!socket.isClosed()) {
                System.err.println("[客户端] 发送已中断");
                try {
                    socket.close();
                } catch (IOException ignored) {
                    // 连接已经结束。
                }
            }
        }
    }

    private static void sendLine(BufferedWriter output, String line) throws IOException {
        output.write(line);
        output.newLine();
        output.flush();
    }
}
