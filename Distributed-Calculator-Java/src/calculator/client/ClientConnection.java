package calculator.client;

import calculator.common.Protocol;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicLong;

/** Synchronous request/response connection used by the GUI background worker. */
public class ClientConnection implements AutoCloseable {
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private final AtomicLong requestCounter = new AtomicLong(0);

    public void connect(String host, int port) throws IOException {
        Socket newSocket = new Socket(host, port);
        newSocket.setSoTimeout(10000);
        socket = newSocket;
        in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
    }

    public synchronized String calculate(String operation, double a, double b) throws IOException {
        if (!isConnected()) throw new IOException("Not connected to the server.");
        String id = String.valueOf(requestCounter.incrementAndGet());
        out.println(Protocol.request(id, operation, a, b));
        if (out.checkError()) throw new IOException("Could not send request to the server.");
        String response = in.readLine();
        if (response == null) throw new IOException("Server closed the connection.");
        String[] parts = response.split("\\|", 4);
        if (parts.length < 4 || !"RESULT".equals(parts[0]) || !id.equals(parts[1])) {
            throw new IOException("Invalid response received from server.");
        }
        if ("OK".equals(parts[2])) return parts[3];
        throw new IOException(parts[3]);
    }

    public boolean isConnected() { return socket != null && socket.isConnected() && !socket.isClosed(); }

    @Override public void close() {
        try { if (socket != null) socket.close(); } catch (IOException ignored) { }
        socket = null; in = null; out = null;
    }
}
