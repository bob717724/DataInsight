package com.datainsight.network;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;

public final class ChatRoomChecks {
    public static void main(String[] args) throws Exception {
        List<Console> processes = new ArrayList<>();
        try {
            Console server = start(processes, "ChatServer", "0");
            String listening = server.expect(line -> line.startsWith("[服务端] 监听"));
            System.out.println(listening);
            String port = listening.substring(listening.lastIndexOf(':') + 1);

            Console alice = join(processes, server, port, "alice", 1);
            Console bob = join(processes, server, port, "bob", 2);
            Console charlie = join(processes, server, port, "charlie", 3);

            alice.send("大家好，欢迎加入。");
            show("bob 收到", bob.expect(line -> line.endsWith("alice: 大家好，欢迎加入。")));
            show("charlie 收到", charlie.expect(line -> line.endsWith("alice: 大家好，欢迎加入。")));
            bob.send("收到，消息正常。");
            show("alice 收到", alice.expect(line -> line.endsWith("bob: 收到，消息正常。")));

            alice.send("/users");
            show("alice /users", alice.expect(line -> line.equals("在线（3）：alice、bob、charlie")));
            System.out.println("[charlie 发送] /quit");
            charlie.send("/quit");
            charlie.awaitSuccess();
            System.out.println(server.expect(line -> line.contains("charlie 已断开，在线 2 人")));
            show("alice 收到", alice.expect(line -> line.contains("charlie 离开了聊天室")));
            show("bob 收到", bob.expect(line -> line.contains("charlie 离开了聊天室")));
            bob.send("/users");
            show("bob /users", bob.expect(line -> line.equals("在线（2）：alice、bob")));

            alice.send("/quit");
            bob.send("/quit");
            alice.awaitSuccess();
            bob.awaitSuccess();
            System.out.println("通过：3 个客户端、双向聊天、在线名单、退出广播与正常退出。");
        } finally {
            for (int i = processes.size() - 1; i >= 0; i--) {
                processes.get(i).stop();
            }
        }
    }

    private static Console join(List<Console> processes, Console server, String port,
                                String name, int count) throws Exception {
        Console client = start(processes, "ChatClient", "127.0.0.1", port, name);
        client.expect(line -> line.startsWith("欢迎 " + name + "，"));
        System.out.println(server.expect(line -> line.contains(name + " 已连接，在线 " + count + " 人")));
        return client;
    }

    private static Console start(List<Console> processes, String mainClass, String... args)
            throws IOException {
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        List<String> command = new ArrayList<>(List.of(java, "-Dfile.encoding=UTF-8",
                "-cp", System.getProperty("java.class.path"), "com.datainsight.network." + mainClass));
        command.addAll(List.of(args));
        Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
        Console console = new Console(process);
        processes.add(console);
        return console;
    }

    private static void show(String label, String line) {
        System.out.printf("[%s] %s%n", label, line);
    }

    private static final class Console {
        private final Process process;
        private final BufferedWriter keyboard;
        private final BlockingQueue<String> output = new LinkedBlockingQueue<>();

        Console(Process process) {
            this.process = process;
            keyboard = new BufferedWriter(
                    new OutputStreamWriter(process.getOutputStream(), StandardCharsets.UTF_8));
            Thread reader = new Thread(() -> {
                try (BufferedReader stream = new BufferedReader(
                             new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = stream.readLine()) != null) output.add(line);
                } catch (IOException failure) {
                    output.add(failure.toString());
                }
            }, "读取子进程输出");
            reader.setDaemon(true);
            reader.start();
        }

        void send(String command) throws IOException {
            keyboard.write(command);
            keyboard.newLine();
            keyboard.flush();
        }

        String expect(Predicate<String> match) throws InterruptedException {
            long end = System.nanoTime() + TimeUnit.SECONDS.toNanos(8);
            List<String> seen = new ArrayList<>();
            long remaining;
            while ((remaining = end - System.nanoTime()) > 0) {
                String line = output.poll(remaining, TimeUnit.NANOSECONDS);
                if (line == null) break;
                if (match.test(line)) return line;
                seen.add(line);
            }
            throw new AssertionError("未收到预期输出，已读取：" + seen);
        }

        void awaitSuccess() throws InterruptedException {
            if (!process.waitFor(8, TimeUnit.SECONDS) || process.exitValue() != 0) {
                throw new AssertionError("客户端未正常退出");
            }
        }

        void stop() throws InterruptedException {
            process.destroy();
            if (!process.waitFor(2, TimeUnit.SECONDS)) process.destroyForcibly();
        }
    }
}
