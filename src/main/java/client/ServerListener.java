package client;

import java.io.BufferedReader;
import java.io.IOException;

public class ServerListener implements Runnable {

    private final BufferedReader reader;

    public ServerListener(BufferedReader reader) {
        this.reader = reader;
    }

    @Override
    public void run() {
        try {
            String message;

            while ((message = reader.readLine()) != null) {

                String[] fields = message.split("\\|", 5);

                if (fields.length != 5){
                    System.out.println("Invalid server message");
                    continue;
                }

                String timestamp = fields[0];
                String type = fields[1];
                String sender = fields[2];
                String target = fields[3];
                String payload = fields[4];

                switch (type) {
                    case "TEXT", "PRIVATE", "JOIN" -> {
                        System.out.println(timestamp + "|" + type + "|" + sender + "|" + target + "|" + payload);
                    }
                    default -> {
                        System.out.println("Unknown message type");
                    }
                }
            }

        } catch (IOException e) {
            System.out.println("Connection closed.");
        }
    }
}