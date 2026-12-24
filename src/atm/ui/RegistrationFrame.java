package atm.ui;
import javax.swing.*;

import atm.dao.AccountDAO;
import atm.database.DatabaseConnection;

import java.awt.*;
import java.math.BigDecimal;
import java.sql.Connection;
import java.util.concurrent.ExecutionException;

public class RegistrationFrame extends JFrame {

    private JTextField nameField;
    private JTextField depositField;

    private JPasswordField pinField;
    private JPasswordField confirmPinField;

    private JCheckBox showPin;

    private JButton registerButton;
    private JButton backButton;

    public RegistrationFrame() {

        // Window settings
        setTitle("ATM Simulator - Registration");
        setSize(850, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Main panel
        JPanel panel = new JPanel();

        panel.setBackground(new Color(15, 23, 42));
        panel.setLayout(new GridBagLayout());

        // Registration form
        JPanel form = new JPanel();

        form.setOpaque(false);
        form.setLayout(new GridLayout(12, 1, 0, 8));
        form.setPreferredSize(new Dimension(380, 570));

        // Title
        JLabel title = new JLabel(
            "Create New Account",
            SwingConstants.CENTER
        );

        title.setFont(
            new Font("Segoe UI", Font.BOLD, 28)
        );

        title.setForeground(Color.WHITE);

        // Account holder name
        JLabel nameLabel = createLabel(
            "Account Holder Name"
        );

        nameField = createTextField();

        // PIN
        JLabel pinLabel = createLabel(
            "Enter 4-digit PIN"
        );

        pinField = createPasswordField();

        // Confirm PIN
        JLabel confirmLabel = createLabel(
            "Confirm PIN"
        );

        confirmPinField = createPasswordField();

        // Initial deposit
        JLabel depositLabel = createLabel(
            "Initial Deposit (Rs.)"
        );

        depositField = createTextField();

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
                confirmPinField.setEchoChar((char) 0);

            } else {

                pinField.setEchoChar(defaultEchoChar);
                confirmPinField.setEchoChar(defaultEchoChar);
            }
        });

        // Buttons
        registerButton = createButton(
            "Create Account",
            new Color(5, 120, 87)
        );

        backButton = createButton(
            "Back",
            new Color(71, 85, 105)
        );

        // Registration action
        registerButton.addActionListener(e -> {
            handleRegistration();
        });

        // Back action
        backButton.addActionListener(e -> {

            new WelcomeFrame().setVisible(true);
            dispose();
        });

        // Add components
        form.add(title);

        form.add(nameLabel);
        form.add(nameField);

        form.add(pinLabel);
        form.add(pinField);

        form.add(confirmLabel);
        form.add(confirmPinField);

        form.add(depositLabel);
        form.add(depositField);

        form.add(showPin);
        form.add(registerButton);
        form.add(backButton);

        panel.add(form);

        add(panel);

        getRootPane().setDefaultButton(registerButton);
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

    // Reusable text field method
    private JTextField createTextField() {

        JTextField field = new JTextField();

        field.setFont(
            new Font("Segoe UI", Font.PLAIN, 17)
        );

        field.setBorder(
            BorderFactory.createEmptyBorder(5, 12, 5, 12)
        );

        return field;
    }

    // Reusable password field method
    private JPasswordField createPasswordField() {

        JPasswordField field = new JPasswordField();

        field.setFont(
            new Font("Segoe UI", Font.PLAIN, 17)
        );

        field.setBorder(
            BorderFactory.createEmptyBorder(5, 12, 5, 12)
        );

        return field;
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

    // Reusable error popup
    private void showError(String message) {

        JOptionPane.showMessageDialog(
            this,
            message,
            "Registration Error",
            JOptionPane.ERROR_MESSAGE
        );
    }

    // Enable or disable form controls
    private void setFormEnabled(boolean enabled) {

        nameField.setEnabled(enabled);
        pinField.setEnabled(enabled);
        confirmPinField.setEnabled(enabled);
        depositField.setEnabled(enabled);
        showPin.setEnabled(enabled);
        registerButton.setEnabled(enabled);
        backButton.setEnabled(enabled);
    }

    // Registration logic
    private void handleRegistration() {

        String name = nameField.getText().trim();

        String pin = new String(
            pinField.getPassword()
        );

        String confirmPin = new String(
            confirmPinField.getPassword()
        );

        String depositInput = depositField.getText().trim();

        // Empty field validation
        if (name.isEmpty()
                || pin.isEmpty()
                || confirmPin.isEmpty()
                || depositInput.isEmpty()) {

            showError("Please fill in all fields.");
            return;
        }

        // Name validation
        if (name.length() > 100) {

            showError("Name cannot exceed 100 characters.");
            return;
        }

        // PIN validation
        if (!pin.matches("[0-9]{4}")) {

            showError("PIN must contain exactly 4 digits.");
            return;
        }

        // Confirm PIN validation
        if (!pin.equals(confirmPin)) {

            showError("PINs do not match.");
            return;
        }

        // Deposit validation
        if (!depositInput.matches(
                "[0-9]{1,10}([.][0-9]{1,2})?")) {

            showError("Enter a valid deposit amount.");
            return;
        }

        BigDecimal balance = new BigDecimal(
            depositInput
        ).setScale(2);

        // Confirmation popup
        int choice = JOptionPane.showConfirmDialog(
            this,
            "Account Holder: " + name
            + "\nInitial Deposit: Rs. " + balance
            + "\n\nCreate this account?",
            "Confirm Registration",
            JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        // Disable controls during registration
        setFormEnabled(false);

        registerButton.setText("Creating Account...");

        // Background database operation
        SwingWorker<Integer, Void> worker =
            new SwingWorker<Integer, Void>() {

            @Override
            protected Integer doInBackground()
                    throws Exception {

                try (Connection con =
                        DatabaseConnection.getConnection()) {

                    AccountDAO dao = new AccountDAO();

                    con.setAutoCommit(false);

                    try {

                        // Create account
                        int accountNumber = dao.createAccount(
                            con,
                            name,
                            pin,
                            balance
                        );

                        // Record initial deposit
                        if (balance.compareTo(
                                BigDecimal.ZERO) > 0) {

                            dao.recordTransaction(
                                con,
                                accountNumber,
                                "DEPOSIT",
                                balance
                            );
                        }

                        con.commit();

                        return accountNumber;

                    } catch (Exception e) {

                        con.rollback();
                        throw e;
                    }
                }
            }

            @Override
            protected void done() {

                setFormEnabled(true);

                registerButton.setText("Create Account");

                pinField.setText("");
                confirmPinField.setText("");

                try {

                    int accountNumber = get();

                    JOptionPane.showMessageDialog(
                        RegistrationFrame.this,

                        "Account Created Successfully!\n\n"
                        + "Account Holder: " + name
                        + "\nAccount Number: " + accountNumber
                        + "\nInitial Balance: Rs. " + balance
                        + "\n\nPlease remember your account number.",

                        "Registration Successful",
                        JOptionPane.INFORMATION_MESSAGE
                    );

                    // Open login screen
                    new LoginFrame().setVisible(true);

                    dispose();

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                    showError("Registration interrupted.");

                } catch (ExecutionException e) {

                    showError(
                        "Unable to confirm account creation.\n"
                        + "Check your database before retrying."
                    );

                    e.getCause().printStackTrace();
                }
            }
        };

        worker.execute();
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            new RegistrationFrame().setVisible(true);
        });
    }
}