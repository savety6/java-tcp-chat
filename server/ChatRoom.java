import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ChatRoom {
    private final Map<String, ClientHandler> clientsByCode = new ConcurrentHashMap<>();

    public void join(ClientHandler client) {
        ClientHandler previous = clientsByCode.put(client.code(), client);

        if (previous != null) {
            previous.disconnect("You logged in from another place. Bye.");
        }

        broadcast("* " + client.name() + " joined the chat (" + clientsByCode.size() + " online)");
    }

    public void leave(ClientHandler client) {
        if (clientsByCode.remove(client.code(), client)) {
            broadcast("* " + client.name() + " left the chat (" + clientsByCode.size() + " online)");
        }
    }

    public void broadcast(String message) {
        System.out.println(message);

        for (ClientHandler client : clientsByCode.values()) {
            client.send(message);
        }
    }
}
