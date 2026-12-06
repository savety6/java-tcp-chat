import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final Map<String, String> namesByCode;
    private final ChatRoom room;
    private PrintWriter output;
    private String code;
    private String name;

    public ClientHandler(Socket socket, Map<String, String> namesByCode, ChatRoom room) {
        this.socket = socket;
        this.namesByCode = namesByCode;
        this.room = room;
    }

    @Override
    public void run() {
        System.out.println("Connected: " + socket.getRemoteSocketAddress());

        try (socket;
             BufferedReader input = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter writer = new PrintWriter(
                     new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)) {
            output = writer;

            if (login(input)) {
                chat(input);
            }
        } catch (IOException e) {
            System.out.println("Connection lost: " + e.getMessage());
        }
    }

    public String code() {
        return code;
    }

    public String name() {
        return name;
    }

    public void send(String message) {
        output.println(message);
    }

    public void disconnect(String reason) {
        send(reason);
        try {
            socket.close();
        } catch (IOException e) {
            System.out.println("Could not close connection: " + e.getMessage());
        }
    }

    private boolean login(BufferedReader input) throws IOException {
        send("Welcome to the Java TCP chat. Please log in.");

        while (true) {
            send("Name:");
            String typedName = input.readLine();
            send("Code:");
            String typedCode = input.readLine();

            if (typedName == null || typedCode == null) {
                return false;
            }

            String expectedName = namesByCode.get(typedCode.strip());
            if (expectedName != null && expectedName.equalsIgnoreCase(typedName.strip())) {
                code = typedCode.strip();
                name = expectedName;
                send("Hello, " + name + "! Type a message and press Enter. Type /quit to leave.");
                return true;
            }

            send("Wrong name or code. Try again.");
        }
    }

    private void chat(BufferedReader input) throws IOException {
        room.join(this);
        try {
            String message;
            while ((message = input.readLine()) != null && !message.equals("/quit")) {
                if (!message.isBlank()) {
                    room.broadcast(name + ": " + message.strip());
                }
            }
        } finally {
            room.leave(this);
        }
    }
}
