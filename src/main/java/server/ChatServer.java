package server;

import java.net.ServerSocket;
import java.net.Socket;
import java.io.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ChatServer {
    public static void main(String[] args) throws IOException {

        ExecutorService executor = Executors.newFixedThreadPool(10);
        ClientRegistry registry = new ClientRegistry();

        try (ServerSocket serverSocket = new ServerSocket(5000)) {

            while (true) {
                System.out.println("Waiting for client...");
                Socket socket = serverSocket.accept();
                System.out.println("Client connected!");
                executor.execute(new ClientHandler(socket, registry));
            }
        }
    }
}