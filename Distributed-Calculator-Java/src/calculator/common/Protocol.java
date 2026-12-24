package calculator.common;

/** Small line-based TCP protocol; no third-party JSON library is required. */
public final class Protocol {
    public static final String DEFAULT_HOST = "127.0.0.1";
    public static final int DEFAULT_PORT = 5050;
    private Protocol() { }

    public static String request(String id, String operation, double a, double b) {
        return "CALC|" + id + "|" + operation + "|" + Double.toString(a) + "|" + Double.toString(b);
    }

    public static String success(String id, String result) {
        return "RESULT|" + id + "|OK|" + result;
    }

    public static String error(String id, String message) {
        String safe = message == null ? "Unknown error" : message.replace('|', '/').replace('\n', ' ').replace('\r', ' ');
        return "RESULT|" + id + "|ERROR|" + safe;
    }
}
