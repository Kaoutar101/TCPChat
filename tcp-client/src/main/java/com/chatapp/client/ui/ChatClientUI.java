package com.chatapp.client.ui;

import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

public class ChatClientUI {
    private JTextArea area;
    private JTextField input;
    private JLabel status;
    private PrintWriter out;

    public static void main(String[] args) throws Exception {
        Properties p = new Properties();
        try (InputStream is = ChatClientUI.class.getClassLoader().getResourceAsStream("client.properties")) {
            if (is != null) p.load(is);
        }
        String host = p.getProperty("server.host", "127.0.0.1");
        int port = Integer.parseInt(p.getProperty("server.port", "5000"));
        if (args.length > 0) host = args[0];
        if (args.length > 1) port = Integer.parseInt(args[1]);
        new ChatClientUI().start(host, port);
    }

    private void start(String host, int port) throws Exception {
        JFrame f = new JFrame("Chat Client");
        area = new JTextArea();
        area.setEditable(false);
        input = new JTextField();
        status = new JLabel("Connecting...");
        JButton send = new JButton("Send");
        JButton allUsers = new JButton("allUsers");
        JButton bye = new JButton("bye");
        JButton end = new JButton("end");
        JPanel bottom = new JPanel(new BorderLayout(8, 8));
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btns.add(allUsers);
        btns.add(bye);
        btns.add(end);
        btns.add(send);
        bottom.add(input, BorderLayout.CENTER);
        bottom.add(btns, BorderLayout.EAST);
        f.setLayout(new BorderLayout(8, 8));
        f.add(status, BorderLayout.NORTH);
        f.add(new JScrollPane(area), BorderLayout.CENTER);
        f.add(bottom, BorderLayout.SOUTH);
        f.setSize(600, 400);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setLocationRelativeTo(null);
        f.setVisible(true);

        Socket socket = new Socket(host, port);
        status.setText("Online");
        status.setForeground(new Color(0, 128, 0));
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);

        Thread reader = new Thread(() -> {
            try {
                String line;
                while ((line = in.readLine()) != null) {
                    append(line);
                }
            } catch (Exception ignored) {
            }
            status.setText("Disconnected");
            status.setForeground(Color.RED);
        });
        reader.setDaemon(true);
        reader.start();

        send.addActionListener(e -> sendInput());
        input.addActionListener(e -> sendInput());
        allUsers.addActionListener(e -> sendCommand("allUsers"));
        bye.addActionListener(e -> { sendCommand("bye"); });
        end.addActionListener(e -> { sendCommand("end"); });
    }

    private void sendInput() {
        String txt = input.getText();
        if (txt == null || txt.isBlank()) return;
        out.println(txt);
        input.setText("");
    }

    private void sendCommand(String cmd) {
        out.println(cmd);
        if (cmd.equalsIgnoreCase("bye") || cmd.equalsIgnoreCase("end")) {
            input.setEnabled(false);
        }
    }

    private void append(String s) {
        SwingUtilities.invokeLater(() -> {
            area.append(s);
            area.append(System.lineSeparator());
        });
    }
}

