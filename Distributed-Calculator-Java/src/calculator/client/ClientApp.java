package calculator.client;

import calculator.common.Protocol;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/** Swing client for submitting remote arithmetic requests. */
public class ClientApp extends JFrame {
    private final JTextField hostField = new JTextField(Protocol.DEFAULT_HOST, 13);
    private final JTextField portField = new JTextField(String.valueOf(Protocol.DEFAULT_PORT), 6);
    private final JTextField firstField = new JTextField("25", 12);
    private final JTextField secondField = new JTextField("15", 12);
    private final JComboBox<Operation> operationBox = new JComboBox<Operation>(Operation.values());
    private final JLabel connectionLabel = new JLabel("● Disconnected");
    private final JLabel resultLabel = new JLabel("Result will appear here");
    private final JTextArea historyArea = new JTextArea();
    private final JButton connectButton = new JButton("Connect");
    private final JButton disconnectButton = new JButton("Disconnect");
    private final JButton calculateButton = new JButton("Calculate");
    private ClientConnection connection;

    public ClientApp() {
        super("Distributed Calculator - Client");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(680, 570);
        setLocationRelativeTo(null);
        buildUi();
        updateOperationFields();
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { disconnect(); dispose(); }
        });
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        JPanel connectionPanel = new JPanel(new GridBagLayout());
        connectionPanel.setBorder(BorderFactory.createTitledBorder("Server connection"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5); c.anchor = GridBagConstraints.WEST;
        addField(connectionPanel, c, 0, "Host:", hostField);
        addField(connectionPanel, c, 2, "Port:", portField);
        c.gridx = 4; c.gridy = 0; connectionPanel.add(connectButton, c);
        c.gridx = 5; connectionPanel.add(disconnectButton, c);
        c.gridx = 0; c.gridy = 1; c.gridwidth = 6; connectionPanel.add(connectionLabel, c);
        root.add(connectionPanel, BorderLayout.NORTH);

        JPanel calculatorPanel = new JPanel(new GridBagLayout());
        calculatorPanel.setBorder(BorderFactory.createTitledBorder("Remote calculation"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(9, 8, 9, 8); g.anchor = GridBagConstraints.WEST;
        g.gridx = 0; g.gridy = 0; calculatorPanel.add(new JLabel("Operation:"), g);
        g.gridx = 1; g.gridwidth = 2; calculatorPanel.add(operationBox, g);
        g.gridx = 0; g.gridy = 1; g.gridwidth = 1; calculatorPanel.add(new JLabel("First number:"), g);
        g.gridx = 1; g.gridwidth = 2; calculatorPanel.add(firstField, g);
        g.gridx = 0; g.gridy = 2; g.gridwidth = 1; calculatorPanel.add(new JLabel("Second number:"), g);
        g.gridx = 1; g.gridwidth = 2; calculatorPanel.add(secondField, g);
        g.gridx = 1; g.gridy = 3; g.gridwidth = 2; g.fill = GridBagConstraints.HORIZONTAL;
        calculatorPanel.add(calculateButton, g);
        g.gridx = 0; g.gridy = 4; g.gridwidth = 3; g.fill = GridBagConstraints.HORIZONTAL;
        resultLabel.setFont(resultLabel.getFont().deriveFont(Font.BOLD, 18f));
        resultLabel.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
        calculatorPanel.add(resultLabel, g);
        root.add(calculatorPanel, BorderLayout.CENTER);

        historyArea.setEditable(false); historyArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane historyScroll = new JScrollPane(historyArea);
        historyScroll.setBorder(BorderFactory.createTitledBorder("This session's calculation history"));
        historyScroll.setPreferredSize(new java.awt.Dimension(600, 150));
        root.add(historyScroll, BorderLayout.SOUTH);
        setContentPane(root);

        connectButton.addActionListener(e -> connect());
        disconnectButton.addActionListener(e -> disconnect());
        calculateButton.addActionListener(e -> calculate());
        operationBox.addActionListener(e -> updateOperationFields());
        setConnectedUi(false);
    }

    private void addField(JPanel panel, GridBagConstraints c, int x, String label, JTextField field) {
        c.gridx = x; c.gridy = 0; c.gridwidth = 1; panel.add(new JLabel(label), c);
        c.gridx = x + 1; panel.add(field, c);
    }

    private void connect() {
        final String host = hostField.getText().trim();
        final int port;
        try {
            port = Integer.parseInt(portField.getText().trim());
            if (host.isEmpty() || port < 1 || port > 65535) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            showError("Enter a valid host and port (1-65535)."); return;
        }
        connectButton.setEnabled(false);
        connectionLabel.setText("● Connecting...");
        new SwingWorker<ClientConnection, Void>() {
            @Override protected ClientConnection doInBackground() throws Exception {
                ClientConnection candidate = new ClientConnection();
                candidate.connect(host, port);
                return candidate;
            }
            @Override protected void done() {
                try {
                    connection = get(); setConnectedUi(true);
                    connectionLabel.setText("● Connected to " + host + ":" + port);
                    addHistory("Connected to " + host + ":" + port);
                } catch (Exception e) {
                    setConnectedUi(false);
                    connectionLabel.setText("● Connection failed");
                    showError("Could not connect: " + rootMessage(e));
                }
            }
        }.execute();
    }

    private void calculate() {
        if (connection == null || !connection.isConnected()) { showError("Connect to the server first."); return; }
        final Operation operation = (Operation) operationBox.getSelectedItem();
        final double a, b;
        try {
            a = Double.parseDouble(firstField.getText().trim());
            b = operation.unary ? 0.0d : Double.parseDouble(secondField.getText().trim());
            if (Double.isNaN(a) || Double.isInfinite(a) || Double.isNaN(b) || Double.isInfinite(b)) throw new NumberFormatException();
        } catch (NumberFormatException e) { showError("Enter valid finite numeric values."); return; }

        calculateButton.setEnabled(false);
        resultLabel.setText("Calculating on server...");
        new SwingWorker<String, Void>() {
            @Override protected String doInBackground() throws Exception {
                return connection.calculate(operation.code, a, b);
            }
            @Override protected void done() {
                calculateButton.setEnabled(true);
                try {
                    String result = get();
                    resultLabel.setText("Result: " + result);
                    String expression = operation.unary ? "√(" + a + ")" : a + " " + operation.symbol + " " + b;
                    addHistory(expression + " = " + result);
                } catch (Exception e) {
                    resultLabel.setText("Calculation failed");
                    showError(rootMessage(e));
                    if (connection != null && !connection.isConnected()) setConnectedUi(false);
                }
            }
        }.execute();
    }

    private void updateOperationFields() {
        Operation operation = (Operation) operationBox.getSelectedItem();
        boolean unary = operation != null && operation.unary;
        secondField.setEnabled(!unary);
        if (unary) secondField.setText("Not required");
        else if ("Not required".equals(secondField.getText())) secondField.setText("2");
    }

    private void disconnect() {
        if (connection != null) connection.close();
        connection = null;
        setConnectedUi(false);
        connectionLabel.setText("● Disconnected");
        addHistory("Disconnected");
    }

    private void setConnectedUi(boolean connected) {
        connectButton.setEnabled(!connected);
        disconnectButton.setEnabled(connected);
        calculateButton.setEnabled(connected);
        hostField.setEnabled(!connected); portField.setEnabled(!connected);
    }

    private void addHistory(String text) {
        historyArea.append("[" + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")) + "] " + text + "\n");
        historyArea.setCaretPosition(historyArea.getDocument().getLength());
    }

    private void showError(String message) { JOptionPane.showMessageDialog(this, message, "Distributed Calculator", JOptionPane.ERROR_MESSAGE); }
    private String rootMessage(Exception e) {
        Throwable t = e;
        while (t.getCause() != null) t = t.getCause();
        return t.getMessage() == null ? t.toString() : t.getMessage();
    }

    private static final class Operation {
        final String code, label, symbol; final boolean unary;
        Operation(String code, String label, String symbol, boolean unary) { this.code = code; this.label = label; this.symbol = symbol; this.unary = unary; }
        @Override public String toString() { return label; }
        static final Operation[] values() {
            return new Operation[] {
                new Operation("ADD", "Addition (+)", "+", false),
                new Operation("SUBTRACT", "Subtraction (-)", "-", false),
                new Operation("MULTIPLY", "Multiplication (×)", "×", false),
                new Operation("DIVIDE", "Division (÷)", "÷", false),
                new Operation("POWER", "Power (a^b)", "^", false),
                new Operation("SQRT", "Square root (√a)", "√", true),
                new Operation("PERCENT", "Percentage (a × b / 100)", "%", false),
                new Operation("MODULO", "Modulo (a % b)", "mod", false)
            };
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ClientApp().setVisible(true));
    }
}
