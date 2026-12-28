package client;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class ChatClient {
    public static void main(String[] args) throws IOException {

        try (Socket socket = new Socket("localhost", 5000);
             PrintWriter writer = new PrintWriter(
                     socket.getOutputStream(), true)) {
             System.out.println("Connected to server");

             Scanner scanner = new Scanner(System.in);

             //Establish username
            System.out.println("Please enter your name: ");
            String username = scanner.nextLine();

            writer.println("LOGIN||"+ username);

            //chatsession
            while (scanner.hasNextLine()) {
                String message = scanner.nextLine();

                if (message.equals("/exit")){
                    break;
                }
                writer.println(message);
            }
        }
    }
}
