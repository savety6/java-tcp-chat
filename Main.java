import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        new Server(6967).startServer();
    }
}

class ChatRoom {
    private final List<PrintWriter> outputs = new ArrayList<>();

    public void join(PrintWriter output) {
        outputs.add(output);
    }

    public void leave(PrintWriter output) {
        outputs.remove(output);
    }

    public void broadcast(String message) {
        for (PrintWriter output : outputs) {
            output.println(message);
        }
    }
}

class Server {
    private final int port;

    public Server(int port) {
        this.port = port;
    }

    public void startServer() {
        System.out.println("Server is starting....");
        try (ServerSocket server = new ServerSocket(6967)) {
            ChatRoom room = new ChatRoom();

            while (true) {

                Socket connection = server.accept();
                BufferedReader input = new BufferedReader(
                        new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8));
                PrintWriter output = new PrintWriter(
                        new OutputStreamWriter(connection.getOutputStream(), StandardCharsets.UTF_8), true);

                room.join(output);

                new Thread(new ConnectionHandler(connection, input, output, room)).start();

            }
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }
}

class ConnectionHandler implements Runnable {
    private final Socket connection;
    private final BufferedReader input;
    private final PrintWriter output;
    private final ChatRoom room;

    public ConnectionHandler(Socket connection, BufferedReader input, PrintWriter output, ChatRoom room) {
        this.connection = connection;
        this.input = input;
        this.output = output;
        this.room = room;
    }

    @Override
    public void run() {
        try {
            String name = connection.getRemoteSocketAddress().toString();
            System.out.println("Client Connected: " + name);

            String message;

            while (true) {
                message = input.readLine();
                if (message == null || message.equals("/quit")) {
                    System.out.println("bad connection");
                    room.leave(output);
                    connection.close();
                    room.broadcast(name + " no longer in chat");
                } else {
                    System.out.println("new message from " + name + ":" + message);
                    room.broadcast(message);
                    output.println("ok");
                }
            }
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }

    }

}
