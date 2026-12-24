package calculator.client;

import calculator.common.Protocol;
import java.util.Scanner;

/** Optional terminal client, useful for cloud IDEs and network demonstrations. */
public class ConsoleClientMain {
    public static void main(String[] args) throws Exception {
        String host = args.length > 0 ? args[0] : Protocol.DEFAULT_HOST;
        int port = args.length > 1 ? Integer.parseInt(args[1]) : Protocol.DEFAULT_PORT;
        try (ClientConnection connection = new ClientConnection(); Scanner scanner = new Scanner(System.in)) {
            connection.connect(host, port);
            System.out.println("Connected to " + host + ":" + port + ". Type help for operations, exit to quit.");
            while (true) {
                System.out.print("Operation (ADD/SUBTRACT/MULTIPLY/DIVIDE/POWER/SQRT/PERCENT/MODULO): ");
                String op = scanner.nextLine().trim().toUpperCase();
                if ("EXIT".equals(op)) break;
                if ("HELP".equals(op)) {
                    System.out.println("Operations: ADD, SUBTRACT, MULTIPLY, DIVIDE, POWER, SQRT, PERCENT, MODULO");
                    continue;
                }
                try {
                    System.out.print("First number: ");
                    double a = Double.parseDouble(scanner.nextLine().trim());
                    double b = 0;
                    if (!"SQRT".equals(op)) {
                        System.out.print("Second number: ");
                        b = Double.parseDouble(scanner.nextLine().trim());
                    }
                    System.out.println("Server result: " + connection.calculate(op, a, b));
                } catch (Exception e) {
                    System.out.println("Request failed: " + e.getMessage());
                }
            }
        }
        System.out.println("Disconnected.");
    }
}
