import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class ChatClient {
    public static void main(String[] args) throws IOException {
        String host = args.length > 0 ? args[0] : "localhost";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 6967;

        try (Socket socket = new Socket(host, port);
             BufferedReader server = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter output = new PrintWriter(
                     new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
             BufferedReader keyboard = new BufferedReader(new InputStreamReader(System.in))) {

            Thread listener = new Thread(() -> printMessages(server));
            listener.setDaemon(true);
            listener.start();

            String line;
            while ((line = keyboard.readLine()) != null) {
                output.println(line);
            }
        }
    }

    private static void printMessages(BufferedReader server) {
        try {
            String message;
            while ((message = server.readLine()) != null) {
                System.out.println(message);
            }
        } catch (IOException e) {
            System.out.println("Connection error: " + e.getMessage());
        }
        System.out.println("Disconnected from server.");
        System.exit(0);
    }
}
