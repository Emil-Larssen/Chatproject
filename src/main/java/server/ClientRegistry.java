package server;

import java.util.concurrent.ConcurrentHashMap;

public class ClientRegistry {

    private final ConcurrentHashMap<String, ClientHandler> clients = new ConcurrentHashMap<>();

    public boolean register(String username, ClientHandler client) {
        return clients.putIfAbsent(username, client) == null;
    }

    public void unregister(String username){
        clients.remove(username);
    }

    public void broadcast(String message, ClientHandler sender) {
        for (ClientHandler client : clients.values()) {
            if (client != sender && client.getCurrentRoom().equals(sender.getCurrentRoom())) {
                client.sendMessage(message);
            }
        }
    }
    public ClientHandler getClient(String username) {
        return clients.get(username);
    }
}
