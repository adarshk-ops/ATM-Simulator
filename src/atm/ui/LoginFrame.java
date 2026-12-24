package atm.ui;
import java.awt.*;
import java.sql.Connection;
import java.util.concurrent.ExecutionException;
import javax.swing.*;

import atm.dao.AccountDAO;
import atm.database.DatabaseConnection;

public class LoginFrame extends JFrame {

    private JTextField accountField;
    private JPasswordField pinField;
    private JCheckBox showPin;
    private JButton loginButton;
    private JButton backButton;

    private int attempts = 0;

    private static final int MAX_ATTEMPTS = 3;

    public LoginFrame() {

        // Window settings
        setTitle("ATM Simulator - Login");
        setSize(850, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        
        // Main panel
        JPanel panel = new JPanel();

        panel.setBackground(new Color(15, 23, 42));
        panel.setLayout(new GridBagLayout());

        // Form panel
        JPanel form = new JPanel();

        form.setOpaque(false);
        form.setLayout(new GridLayout(8, 1, 0, 10));
        form.setPreferredSize(new Dimension(350, 400));

        // Title
        JLabel title = new JLabel(
            "Account Login",
            SwingConstants.CENTER
        );

        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(Color.WHITE);

        // Account number label
        JLabel accountLabel = createLabel("Account Number");

        // Account number input
        accountField = new JTextField();

        accountField.setFont(
            new Font("Segoe UI", Font.PLAIN, 18)
        );

        accountField.setBorder(
            BorderFactory.createEmptyBorder(5, 12, 5, 12)
        );

        // PIN label
        JLabel pinLabel = createLabel("Enter PIN");

        // PIN input
        pinField = new JPasswordField();

        pinField.setFont(
            new Font("Segoe UI", Font.PLAIN, 18)
        );

        pinField.setBorder(
            BorderFactory.createEmptyBorder(5, 12, 5, 12)
        );

        // Show PIN checkbox
        showPin = new JCheckBox("Show PIN");

        showPin.setOpaque(false);
        showPin.setForeground(Color.WHITE);
        showPin.setFont(
            new Font("Segoe UI", Font.PLAIN, 14)
        );

        char defaultEchoChar = pinField.getEchoChar();

        showPin.addActionListener(e -> {

            if (showPin.isSelected()) {
                pinField.setEchoChar((char) 0);
            } else {
                pinField.setEchoChar(defaultEchoChar);
            }
        });

        // Login button
        loginButton = createButton(
            "Login",
            new Color(37, 99, 235)
        );

        // Back button
        backButton = createButton(
            "Back",
            new Color(71, 85, 105)
        );

        // Login action
        loginButton.addActionListener(e -> {
            handleLogin();
        });

        // Back action
        backButton.addActionListener(e -> {
            new WelcomeFrame().setVisible(true);
            dispose();
        });

        // Add components
        form.add(title);
        form.add(accountLabel);
        form.add(accountField);
        form.add(pinLabel);
        form.add(pinField);
        form.add(showPin);
        form.add(loginButton);
        form.add(backButton);

        panel.add(form);

        add(panel);

        // Press Enter to submit
        getRootPane().setDefaultButton(loginButton);
    }

    // Reusable label method
    private JLabel createLabel(String text) {

        JLabel label = new JLabel(text);

        label.setFont(
            new Font("Segoe UI", Font.BOLD, 16)
        );

        label.setForeground(Color.WHITE);

        return label;
    }

    // Reusable button method
    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setFont(
            new Font("Segoe UI", Font.BOLD, 17)
        );

        button.setBackground(color);
        button.setForeground(Color.WHITE);

        button.setFocusPainted(false);
        button.setBorderPainted(false);

        button.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

  private void handleLogin() {

    String accountText = accountField.getText().trim();

    String pin = new String(pinField.getPassword());

    // Empty field validation
    if (accountText.isEmpty() || pin.isEmpty()) {

        JOptionPane.showMessageDialog(
            this,
            "Please fill in all fields.",
            "Input Error",
            JOptionPane.ERROR_MESSAGE
        );

        return;
    }

    // Account number validation
    int accountNumber;

    try {

        accountNumber = Integer.parseInt(accountText);

        if (accountNumber <= 0) {
            throw new NumberFormatException();
        }

    } catch (NumberFormatException e) {

        JOptionPane.showMessageDialog(
            this,
            "Enter a valid account number.",
            "Invalid Account Number",
            JOptionPane.ERROR_MESSAGE
        );

        return;
    }

    // PIN validation
    if (!pin.matches("[0-9]{4}")) {

        JOptionPane.showMessageDialog(
            this,
            "PIN must contain exactly 4 digits.",
            "Invalid PIN",
            JOptionPane.ERROR_MESSAGE
        );

        return;
    }

    // Disable controls during authentication
    loginButton.setEnabled(false);
    loginButton.setText("Logging in...");
    backButton.setEnabled(false);
    accountField.setEnabled(false);
    pinField.setEnabled(false);
    showPin.setEnabled(false);

    // Perform database operations in background
    SwingWorker<String, Void> worker =
        new SwingWorker<String, Void>() {

        @Override
        protected String doInBackground() throws Exception {

            try (Connection con =
                    DatabaseConnection.getConnection()) {

                AccountDAO dao = new AccountDAO();

                boolean authenticated = dao.authenticate(
                    con,
                    accountNumber,
                    pin
                );

                if (authenticated) {

                    return dao.getHolderName(
                        con,
                        accountNumber
                    );
                }

                return null;
            }
        }

        @Override
        protected void done() {

            // Restore controls
            loginButton.setEnabled(true);
            loginButton.setText("Login");
            backButton.setEnabled(true);
            accountField.setEnabled(true);
            pinField.setEnabled(true);
            showPin.setEnabled(true);

            pinField.setText("");

            try {

                String holderName = get();

                if (holderName != null) {

    attempts = 0;

    // Open personalized dashboard
    new DashboardFrame(
        accountNumber,
        holderName
    ).setVisible(true);

    // Close login screen
    LoginFrame.this.dispose();

} else {

                    attempts++;

                    int remaining = MAX_ATTEMPTS - attempts;

                    if (remaining > 0) {

                        JOptionPane.showMessageDialog(
                            LoginFrame.this,
                            "Invalid account number or PIN."
                            + "\nAttempts remaining: "
                            + remaining,
                            "Login Failed",
                            JOptionPane.ERROR_MESSAGE
                        );

                        pinField.requestFocusInWindow();

                    } else {

                        JOptionPane.showMessageDialog(
                            LoginFrame.this,
                            "Too many incorrect attempts."
                            + "\nReturning to welcome screen.",
                            "Login Failed",
                            JOptionPane.ERROR_MESSAGE
                        );

                        new WelcomeFrame().setVisible(true);

                        dispose();
                    }
                }

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();

                JOptionPane.showMessageDialog(
                    LoginFrame.this,
                    "Login interrupted.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
                );

            } catch (ExecutionException e) {

                JOptionPane.showMessageDialog(
                    LoginFrame.this,
                    "Unable to complete login.\n"
                    + "Check your database configuration.",
                    "Connection Error",
                    JOptionPane.ERROR_MESSAGE
                );

                e.getCause().printStackTrace();
            }
        }
    };

    worker.execute();
}
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}