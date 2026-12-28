package server;

import java.net.Socket;
import java.io.*;

public class ClientHandler implements Runnable {

    private String username;

    private final Socket socket;

    private final ClientRegistry registry;

    public ClientHandler(Socket socket, ClientRegistry registry) {
        this.socket = socket;
        this.registry = registry;
    }

    @Override
    public void run() {
        try (socket;
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(socket.getInputStream()))) {

            String message;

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
                            System.out.println("Invalid login");
                        } else if (registry.register(payload, this)) {
                            username = payload;
                            System.out.println(username + " logged in");
                        } else {
                            System.out.println("Username already taken");
                            return;
                        }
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