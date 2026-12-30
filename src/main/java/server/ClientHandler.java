package server;

import java.net.Socket;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ClientHandler implements Runnable {

    private String username;

    private final Socket socket;

    private final ClientRegistry registry;

    private volatile String currentRoom = "lobby";

    public ClientHandler(Socket socket, ClientRegistry registry) {
        this.socket = socket;
        this.registry = registry;
    }

    private void setCurrentRoom(String room) {
        this.currentRoom = room;
    }

    public String getCurrentRoom() {
        return currentRoom;
    }

    private PrintWriter writer;

    public synchronized void sendMessage(String message) {
        writer.println(message);
    }

    private String formatMessage(String type, String sender, String target, String payload) {
        String timestamp = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
        );
        return String.join("|", timestamp, type, sender, target, payload);
    }

    @Override
    public void run() {
        try (socket;
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(socket.getInputStream()))) {

            String message;

            writer =  new PrintWriter(socket.getOutputStream(), true);

            while ((message = reader.readLine()) != null) {
                String[] fields = message.split("\\|", 3);

                if (fields.length != 3) {
                    System.out.println("Invalid message received");
                    continue;
                }

                String type = fields[0];
                String target = fields[1];
                String payload = fields[2];

                if (username == null && !type.equals("LOGIN")) {
                    System.out.println("Client must log in first");
                    continue;
                }

                switch (type) {
                    case "LOGIN" -> {
                        if (username != null || payload.isBlank()) {
                            sendMessage("LOGIN_ERROR|Invalid login");
                        } else if (registry.register(payload, this)) {
                            username = payload;
                            sendMessage("LOGIN_OK");
                            System.out.println(username + " logged in");
                        } else {
                            sendMessage("LOGIN_ERROR|Username already in use");
                            return;
                        }
                    }
                    case "TEXT" -> {
                        registry.broadcast(formatMessage("TEXT", username, currentRoom, payload),this);
                    }
                    case "PRIVATE" -> {
                        ClientHandler recipient = registry.getClient(target);

                        if (recipient != null) {
                            recipient.sendMessage(formatMessage("PRIVATE", username, target, payload)
                            );
                        } else {
                            sendMessage(formatMessage("ERROR", "server", username, "Recipient is not online"));
                        }

                    }
                    case "JOIN" -> {
                        setCurrentRoom(payload);
                        sendMessage(formatMessage("JOIN", "Chatroom", username, payload));
                    }
                    default -> {
                        System.out.println("Unknown message received");
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Connection error.");
        } finally {
            if (username != null) {
                registry.unregister(username);
            }
        }
        System.out.println("Client disconnected.");
    }
}