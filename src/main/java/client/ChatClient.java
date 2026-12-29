package client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class ChatClient {
    public static void main(String[] args) throws IOException {

        try (Socket socket = new Socket("localhost", 5000);
             BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter writer = new PrintWriter(
                     socket.getOutputStream(), true)) {
             System.out.println("Connected to server");

             Scanner scanner = new Scanner(System.in);

             //Establish username
            System.out.println("Please enter your name: ");
            String username = scanner.nextLine();

            writer.println("LOGIN||"+ username);

            String response = reader.readLine();

            //Check login validity
            if (!"LOGIN_OK".equals(response)) {
                System.out.println("Login Failed " + response);
                return;
            }
            System.out.println("Login successful");

            Thread listenerthread = new Thread(new ServerListener(reader));
            listenerthread.start();

            //chatsession
            while (scanner.hasNextLine()) {
                String message = scanner.nextLine();

                if (message.equals("/exit")){
                    break;
                }
                if (message.startsWith("/m ")) {
                    String[] parts = message.split(" ", 3);
                    if (parts.length != 3 || parts[1].isBlank() || parts[2].isBlank()) {
                        System.out.println("Usage: /m username message");
                        continue;
                    }
                    writer.println("PRIVATE|" + parts[1] + "|" + parts[2]);
                } else{
                    writer.println("TEXT||" + message);
                }
            }
        }
    }
}
