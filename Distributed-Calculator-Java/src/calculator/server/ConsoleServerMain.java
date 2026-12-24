package calculator.server;

/** Headless server entry point for terminal/cloud environments without a desktop. */
public class ConsoleServerMain {
    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 5050;
        CalculatorServer server = new CalculatorServer(port, new CalculatorServer.Listener() {
            @Override public void onLog(String message) { System.out.println(message); }
            @Override public void onClientCountChanged(int count) { System.out.println("Connected clients: " + count); }
            @Override public void onServerStopped() { System.out.println("Server stopped."); }
        });
        Runtime.getRuntime().addShutdownHook(new Thread(server::stop));
        server.start();
    }
}
