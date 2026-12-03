package com.datainsight.network;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public final class ChatServer implements AutoCloseable {
    public static final int DEFAULT_PORT = 9000;
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final ServerSocket listener;
    private final ExecutorService workers = Executors.newCachedThreadPool();
    private final Set<Socket> connections = ConcurrentHashMap.newKeySet();
    private final Set<ClientSession> online = ConcurrentHashMap.newKeySet();
    private final AtomicInteger nextGuest = new AtomicInteger(1);

    public ChatServer(int port) throws IOException {
        listener = new ServerSocket(port, 50, InetAddress.getByName("127.0.0.1"));
    }

    public void serve() throws IOException {
        System.out.printf("[服务端] 监听 127.0.0.1:%d%n", listener.getLocalPort());
        while (!listener.isClosed()) {
            Socket socket;
            try {
                socket = listener.accept();
            } catch (IOException failure) {
                if (listener.isClosed()) return;
                throw failure;
            }
            startSession(socket);
        }
    }

    private synchronized void startSession(Socket socket) {
        if (listener.isClosed()) {
            closeSocket(socket);
            return;
        }
        connections.add(socket);
        workers.execute(() -> handle(socket));
    }

    private void handle(Socket socket) {
        ClientSession session = null;
        try (socket;
             BufferedReader input = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             BufferedWriter output = new BufferedWriter(
                     new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8))) {
            String nickname = input.readLine();
            if (nickname == null) return;

            String name = nickname.isBlank() ? "访客" + nextGuest.getAndIncrement() : nickname.strip();
            session = new ClientSession(name, socket, output);
            online.add(session);
            System.out.printf("[服务端] %s 已连接，在线 %d 人%n", name, online.size());
            session.send("欢迎 " + name + "，输入 /users 查看名单，/quit 退出");
            broadcast(name + " 加入了聊天室");

            String line;
            while ((line = input.readLine()) != null) {
                line = line.strip();
                if (line.isEmpty()) continue;
                if (line.equalsIgnoreCase("/quit")) break;
                if (line.equalsIgnoreCase("/users")) {
                    session.send(onlineList());
                } else {
                    broadcast(name + ": " + line);
                }
            }
        } catch (IOException failure) {
            if (!listener.isClosed()) {
                System.err.println("[服务端] 客户端连接已中断");
            }
        } finally {
            connections.remove(socket);
            if (session != null) {
                online.remove(session);
                int remaining = online.size();
                System.out.printf("[服务端] %s 已断开，在线 %d 人%n", session.name, remaining);
                broadcast(session.name + " 离开了聊天室（在线 " + remaining + " 人）");
            }
        }
    }

    private String onlineList() {
        List<String> names = online.stream().map(session -> session.name).sorted().toList();
        return "在线（" + names.size() + "）：" + String.join("、", names);
    }

    private void broadcast(String message) {
        String line = "[" + LocalTime.now().format(TIME) + "] " + message;
        for (ClientSession session : online) {
            session.send(line);
        }
    }

    @Override
    public synchronized void close() throws IOException {
        try {
            listener.close();
        } finally {
            connections.forEach(ChatServer::closeSocket);
            workers.shutdown();
        }
    }

    private static void closeSocket(Socket socket) {
        try {
            socket.close();
        } catch (IOException ignored) {
            // 关闭时没有后续操作需要恢复。
        }
    }

    private static final class ClientSession {
        private final String name;
        private final Socket socket;
        private final BufferedWriter output;

        private ClientSession(String name, Socket socket, BufferedWriter output) {
            this.name = name;
            this.socket = socket;
            this.output = output;
        }

        private synchronized void send(String line) {
            try {
                output.write(line);
                output.newLine();
                output.flush();
            } catch (IOException failure) {
                closeSocket(socket);
            }
        }
    }

    private void closeOnShutdown() {
        try {
            close();
        } catch (IOException ignored) {
            // 监听套接字关闭失败时仍会关闭客户端连接和线程池。
        }
    }

    public static void main(String[] args) throws IOException {
        int port = args.length == 0 ? DEFAULT_PORT : Integer.parseInt(args[0]);
        try (ChatServer server = new ChatServer(port)) {
            Runtime.getRuntime().addShutdownHook(
                    new Thread(server::closeOnShutdown, "聊天室关闭"));
            server.serve();
        }
    }
}
