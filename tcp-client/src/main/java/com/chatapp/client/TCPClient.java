package com.chatapp.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.InputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import java.util.Scanner;

public class TCPClient {
    public static void main(String[] args) throws Exception {
        Properties p = loadConfig();
        String host = p.getProperty("server.host", "127.0.0.1");
        int port = Integer.parseInt(p.getProperty("server.port", "5000"));
        if (args.length > 0) host = args[0];
        if (args.length > 1) port = Integer.parseInt(args[1]);
        new TCPClient().run(host, port);
    }

    private static Properties loadConfig() {
        Properties props = new Properties();
        try (InputStream is = TCPClient.class.getClassLoader().getResourceAsStream("client.properties")) {
            if (is != null) props.load(is);
        } catch (Exception ignored) {}
        return props;
    }

    private void run(String host, int port) throws Exception {
        try (Socket socket = new Socket(host, port)) {
            System.out.println("Online");
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
            Thread reader = new Thread(() -> {
                try {
                    String line;
                    while ((line = in.readLine()) != null) {
                        System.out.println(line);
                    }
                } catch (IOException ignored) {
                }
                System.out.println("Disconnected");
                System.exit(0);
            });
            reader.setDaemon(true);
            reader.start();
            Scanner sc = new Scanner(System.in, StandardCharsets.UTF_8);
            while (true) {
                if (!sc.hasNextLine()) break;
                String line = sc.nextLine();
                out.println(line);
                if (line.equalsIgnoreCase("end") || line.equalsIgnoreCase("bye")) break;
            }
        }
    }
}
