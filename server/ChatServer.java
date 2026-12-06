import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class ChatServer {
    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 6967;
        Path studentsFile = Path.of(args.length > 1 ? args[1] : "students.csv");

        Map<String, String> namesByCode = loadStudents(studentsFile);
        ChatRoom room = new ChatRoom();

        try (ServerSocket server = new ServerSocket(port)) {
            System.out.println("Chat server listening on port " + port + " with " + namesByCode.size() + " students");

            while (true) {
                Socket socket = server.accept();
                new Thread(new ClientHandler(socket, namesByCode, room)).start();
            }
        }
    }

    private static Map<String, String> loadStudents(Path file) throws IOException {
        Map<String, String> namesByCode = new HashMap<>();

        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            if (line.isBlank() || line.startsWith("#")) {
                continue;
            }
            String[] parts = line.split(",");
            namesByCode.put(parts[1].strip(), parts[0].strip());
        }

        return Map.copyOf(namesByCode);
    }
}
