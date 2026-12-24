package calculator.server;

import calculator.common.CalculatorEngine;
import calculator.common.Protocol;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.OutputStreamWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

/** Multi-client TCP calculation server. */
public class CalculatorServer {
    public interface Listener {
        void onLog(String message);
        void onClientCountChanged(int count);
        void onServerStopped();
    }

    private final int port;
    private final Listener listener;
    private final AtomicBoolean running = new AtomicBoolean(false);
    private final Set<Socket> clients = ConcurrentHashMap.newKeySet();
    private final ExecutorService workers = Executors.newCachedThreadPool();
    private volatile ServerSocket serverSocket;

    public CalculatorServer(int port, Listener listener) {
        this.port = port;
        this.listener = listener;
    }

    public void start() throws IOException {
        if (!running.compareAndSet(false, true)) return;
        try {
            serverSocket = new ServerSocket(port);
            log("Server started on port " + port + ". Waiting for clients...");
            while (running.get()) {
                try {
                    Socket socket = serverSocket.accept();
                    clients.add(socket);
                    updateClientCount();
                    log("Client connected: " + socket.getRemoteSocketAddress());
                    workers.submit(() -> handleClient(socket));
                } catch (SocketException e) {
                    if (running.get()) log("Socket error: " + e.getMessage());
                    break;
                }
            }
        } catch (IOException e) {
            running.set(false);
            throw e;
        } finally {
            running.set(false);
            closeAllClients();
            log("Server stopped.");
            listener.onServerStopped();
        }
    }

    private void handleClient(Socket socket) {
        try (Socket client = socket;
             BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(new OutputStreamWriter(client.getOutputStream(), StandardCharsets.UTF_8), true)) {
            String line;
            while (running.get() && (line = in.readLine()) != null) {
                processRequest(line, out, client);
            }
        } catch (IOException e) {
            if (running.get()) log("Client communication ended: " + e.getMessage());
        } finally {
            clients.remove(socket);
            updateClientCount();
            log("Client disconnected: " + socket.getRemoteSocketAddress());
        }
    }

    private void processRequest(String line, PrintWriter out, Socket client) {
        String id = "0";
        try {
            String[] parts = line.split("\\|", -1);
            if (parts.length > 1) id = parts[1];
            if (parts.length != 5 || !"CALC".equals(parts[0])) {
                out.println(Protocol.error(id, "Invalid request format."));
                log("Rejected malformed request from " + client.getRemoteSocketAddress());
                return;
            }
            String operation = parts[2];
            double a = Double.parseDouble(parts[3]);
            double b = Double.parseDouble(parts[4]);
            double result = CalculatorEngine.calculate(operation, a, b);
            String formatted = CalculatorEngine.format(result);
            out.println(Protocol.success(id, formatted));
            log("Request " + id + " from " + client.getRemoteSocketAddress() + ": " + operation + " => " + formatted);
        } catch (NumberFormatException e) {
            out.println(Protocol.error(id, "Invalid numeric input."));
        } catch (IllegalArgumentException e) {
            out.println(Protocol.error(id, e.getMessage()));
            log("Calculation error for request " + id + ": " + e.getMessage());
        }
    }

    public void stop() {
        if (!running.getAndSet(false)) {
            closeAllClients();
            return;
        }
        try { if (serverSocket != null) serverSocket.close(); } catch (IOException ignored) { }
        closeAllClients();
        workers.shutdownNow();
    }

    public boolean isRunning() { return running.get(); }

    private void closeAllClients() {
        for (Socket socket : clients) {
            try { socket.close(); } catch (IOException ignored) { }
        }
        clients.clear();
        updateClientCount();
    }

    private void updateClientCount() { listener.onClientCountChanged(clients.size()); }
    private void log(String message) { listener.onLog(message); }
}
