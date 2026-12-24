package calculator.server;

import calculator.common.Protocol;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;

/** Swing administration panel for the calculation server. */
public class ServerApp extends JFrame implements CalculatorServer.Listener {
    private final JTextField portField = new JTextField(String.valueOf(Protocol.DEFAULT_PORT), 7);
    private final JLabel statusLabel = new JLabel("● Stopped");
    private final JLabel clientsLabel = new JLabel("Connected clients: 0");
    private final JTextArea logArea = new JTextArea();
    private JButton startButton;
    private JButton stopButton;
    private volatile CalculatorServer server;

    public ServerApp() {
        super("Distributed Calculator - Server Dashboard");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(760, 500);
        setLocationRelativeTo(null);
        buildUi();
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { stopServer(); dispose(); }
        });
        appendLog("Ready. Start the server to accept calculator clients.");
    }

    private void buildUi() {
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 12));
        top.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
        top.add(new JLabel("Port:")); top.add(portField);
        startButton = new JButton("Start Server");
        stopButton = new JButton("Stop Server"); stopButton.setEnabled(false);
        top.add(startButton); top.add(stopButton);
        top.add(statusLabel); top.add(clientsLabel);
        add(top, BorderLayout.NORTH);

        logArea.setEditable(false);
        logArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        logArea.setLineWrap(true);
        JScrollPane scroll = new JScrollPane(logArea);
        scroll.setBorder(BorderFactory.createTitledBorder("Server activity log"));
        add(scroll, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton clearButton = new JButton("Clear Log");
        clearButton.addActionListener(e -> logArea.setText("") );
        bottom.add(clearButton);
        add(bottom, BorderLayout.SOUTH);

        startButton.addActionListener(e -> startServer());
        stopButton.addActionListener(e -> stopServer());
    }

    private void startServer() {
        final int port;
        try {
            port = Integer.parseInt(portField.getText().trim());
            if (port < 1 || port > 65535) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            appendLog("Please enter a valid port number (1-65535)."); return;
        }
        startButton.setEnabled(false);
        portField.setEnabled(false);
        statusLabel.setText("● Starting...");
        stopButton.setEnabled(true);
        Thread thread = new Thread(() -> {
            CalculatorServer newServer = new CalculatorServer(port, this);
            server = newServer;
            try {
                newServer.start();
            } catch (IOException e) {
                appendLog("Could not start server: " + e.getMessage());
                SwingUtilities.invokeLater(() -> setStoppedUi());
            }
        }, "calculator-server");
        thread.setDaemon(true);
        thread.start();
    }

    private void stopServer() {
        CalculatorServer current = server;
        if (current != null) current.stop();
        setStoppedUi();
    }

    private void setStoppedUi() {
        startButton.setEnabled(true); stopButton.setEnabled(false); portField.setEnabled(true);
        statusLabel.setText("● Stopped");
    }

    private void appendLog(String message) {
        SwingUtilities.invokeLater(() -> {
            logArea.append("[" + java.time.LocalTime.now().withNano(0) + "] " + message + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    @Override public void onLog(String message) {
        appendLog(message);
        if (message.startsWith("Server started on port ")) {
            SwingUtilities.invokeLater(() -> statusLabel.setText("● Running"));
        }
    }
    @Override public void onClientCountChanged(int count) {
        SwingUtilities.invokeLater(() -> clientsLabel.setText("Connected clients: " + count));
    }
    @Override public void onServerStopped() { SwingUtilities.invokeLater(this::setStoppedUi); }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ServerApp().setVisible(true));
    }
}
