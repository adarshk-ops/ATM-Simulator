package atm.ui.dialogs;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import atm.dao.AccountDAO;
import atm.database.DatabaseConnection;
import atm.ui.DashboardFrame;

import java.awt.*;
import java.math.BigDecimal;
import java.sql.Connection;
import java.util.concurrent.ExecutionException;

public class TransferDialog extends JDialog {

    private final int senderAccount;
    private final DashboardFrame dashboard;

    private JTextField receiverField;
    private JTextField amountField;

    private JLabel receiverNameLabel;

    private JButton verifyButton;
    private JButton transferButton;
    private JButton cancelButton;

    private int verifiedAccount = -1;
    private String receiverName;

    // Theme colors
    private final Color backgroundColor =
            new Color(15, 23, 42);

    private final Color primaryColor =
            new Color(37, 99, 235);

    private final Color transferColor =
            new Color(109, 40, 217);

    private final Color successColor =
            new Color(74, 222, 128);

    public TransferDialog(DashboardFrame dashboard,
                          int senderAccount) {

        super(dashboard, "Transfer Money", true);

        this.dashboard = dashboard;
        this.senderAccount = senderAccount;

        // Dialog settings
        setSize(520, 470);
        setLocationRelativeTo(dashboard);
        setResizable(false);

        setDefaultCloseOperation(
            JDialog.DISPOSE_ON_CLOSE
        );

        // Main panel
        JPanel panel = new JPanel(
            new BorderLayout(0, 20)
        );

        panel.setBackground(backgroundColor);

        panel.setBorder(
            BorderFactory.createEmptyBorder(
                25, 30, 25, 30
            )
        );

        // Title
        JLabel title = new JLabel(
            "Transfer Money",
            SwingConstants.CENTER
        );

        title.setFont(
            new Font("Segoe UI", Font.BOLD, 26)
        );

        title.setForeground(Color.WHITE);

        panel.add(title, BorderLayout.NORTH);

        // Form panel
        JPanel form = new JPanel(
            new GridLayout(5, 1, 0, 10)
        );

        form.setOpaque(false);

        // Receiver label
        JLabel receiverLabel = createLabel(
            "Receiver Account Number"
        );

        // Receiver input panel
        JPanel receiverPanel = new JPanel(
            new BorderLayout(10, 0)
        );

        receiverPanel.setOpaque(false);

        receiverField = createTextField();

        verifyButton = createButton(
            "Verify",
            primaryColor
        );

        verifyButton.setPreferredSize(
            new Dimension(110, 45)
        );

        receiverPanel.add(
            receiverField,
            BorderLayout.CENTER
        );

        receiverPanel.add(
            verifyButton,
            BorderLayout.EAST
        );

        // Receiver name
        receiverNameLabel = createLabel(
            "Please verify the receiver account."
        );

        receiverNameLabel.setForeground(
            new Color(148, 163, 184)
        );

        // Amount input
        JLabel amountLabel = createLabel(
            "Transfer Amount (Rs.)"
        );

        amountField = createTextField();

        // Add form components
        form.add(receiverLabel);
        form.add(receiverPanel);
        form.add(receiverNameLabel);
        form.add(amountLabel);
        form.add(amountField);

        panel.add(form, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(
            new GridLayout(1, 2, 15, 0)
        );

        buttonPanel.setOpaque(false);

        transferButton = createButton(
            "Transfer",
            transferColor
        );

        cancelButton = createButton(
            "Cancel",
            new Color(71, 85, 105)
        );

        // Disable transfer until verification
        transferButton.setEnabled(false);

        // Verify button action
        verifyButton.addActionListener(e -> {

            verifyReceiver();
        });

        // Transfer button action
        transferButton.addActionListener(e -> {

            handleTransfer();
        });

        // Cancel button action
        cancelButton.addActionListener(e -> {

            dispose();
        });

        // Reset verification if account number changes
        receiverField.getDocument().addDocumentListener(
            new DocumentListener() {

                @Override
                public void insertUpdate(DocumentEvent e) {
                    resetVerification();
                }

                @Override
                public void removeUpdate(DocumentEvent e) {
                    resetVerification();
                }

                @Override
                public void changedUpdate(DocumentEvent e) {
                    resetVerification();
                }
            }
        );

        buttonPanel.add(transferButton);
        buttonPanel.add(cancelButton);

        panel.add(
            buttonPanel,
            BorderLayout.SOUTH
        );

        add(panel);
    }

    // Reusable label method
    private JLabel createLabel(String text) {

        JLabel label = new JLabel(text);

        label.setFont(
            new Font("Segoe UI", Font.BOLD, 16)
        );

        label.setForeground(
            new Color(203, 213, 225)
        );

        return label;
    }

    // Reusable input field
    private JTextField createTextField() {

        JTextField field = new JTextField();

        field.setFont(
            new Font("Segoe UI", Font.PLAIN, 18)
        );

        field.setBorder(
            BorderFactory.createEmptyBorder(
                5, 12, 5, 12
            )
        );

        return field;
    }

    // Reusable button method
    private JButton createButton(String text,
                                 Color color) {

        JButton button = new JButton(text);

        button.setFont(
            new Font("Segoe UI", Font.BOLD, 16)
        );

        button.setBackground(color);
        button.setForeground(Color.WHITE);

        button.setFocusPainted(false);
        button.setBorderPainted(false);

        button.setPreferredSize(
            new Dimension(150, 45)
        );

        button.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

    // Error message
    private void showError(String message) {

        JOptionPane.showMessageDialog(
            this,
            message,
            "Transfer Error",
            JOptionPane.ERROR_MESSAGE
        );
    }

    // Reset receiver verification
    private void resetVerification() {

        verifiedAccount = -1;
        receiverName = null;

        transferButton.setEnabled(false);

        receiverNameLabel.setText(
            "Please verify the receiver account."
        );

        receiverNameLabel.setForeground(
            new Color(148, 163, 184)
        );
    }

    // Enable or disable form
    private void setFormEnabled(boolean enabled) {

        receiverField.setEnabled(enabled);
        amountField.setEnabled(enabled);
        verifyButton.setEnabled(enabled);
        cancelButton.setEnabled(enabled);

        transferButton.setEnabled(
            enabled && verifiedAccount != -1
        );

        setDefaultCloseOperation(
            enabled
                ? JDialog.DISPOSE_ON_CLOSE
                : JDialog.DO_NOTHING_ON_CLOSE
        );
    }

    // Verify receiver account
    private void verifyReceiver() {

        String input = receiverField.getText().trim();

        resetVerification();

        if (input.isEmpty()) {

            showError("Enter receiver account number.");
            return;
        }

        int receiverAccount;

        try {

            receiverAccount = Integer.parseInt(input);

            if (receiverAccount <= 0) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {

            showError("Invalid account number.");
            return;
        }

        // Prevent self-transfer
        if (receiverAccount == senderAccount) {

            showError(
                "You cannot transfer money to your own account."
            );

            return;
        }

        setFormEnabled(false);

        verifyButton.setText("Checking...");

        SwingWorker<String, Void> worker =
            new SwingWorker<String, Void>() {

            @Override
            protected String doInBackground()
                    throws Exception {

                try (Connection con =
                        DatabaseConnection.getConnection()) {

                    AccountDAO dao = new AccountDAO();

                    return dao.findReceiverName(
                        con,
                        receiverAccount
                    );
                }
            }

            @Override
            protected void done() {

                verifyButton.setText("Verify");

                try {

                    String name = get();

                    if (name != null) {

                        verifiedAccount = receiverAccount;
                        receiverName = name;

                        receiverNameLabel.setText(
                            "Receiver: " + name
                        );

                        receiverNameLabel.setForeground(
                            successColor
                        );

                    } else {

                        receiverNameLabel.setText(
                            "Receiver account not found."
                        );

                        receiverNameLabel.setForeground(
                            new Color(248, 113, 113)
                        );
                    }

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                    showError("Verification interrupted.");

                } catch (ExecutionException e) {

                    showError(
                        "Unable to verify receiver account."
                    );

                    e.getCause().printStackTrace();

                } finally {

                    setFormEnabled(true);

                    if (verifiedAccount != -1) {
                        amountField.requestFocusInWindow();
                    }
                }
            }
        };

        worker.execute();
    }

    // Transfer money
    private void handleTransfer() {

        if (verifiedAccount == -1) {

            showError("Please verify the receiver first.");
            return;
        }

        String input = amountField.getText().trim();

        // Empty field validation
        if (input.isEmpty()) {

            showError("Enter transfer amount.");
            return;
        }

        // Amount validation
        if (!input.matches(
                "[0-9]{1,10}([.][0-9]{1,2})?")) {

            showError("Enter a valid transfer amount.");
            return;
        }

        BigDecimal amount = new BigDecimal(input)
                .setScale(2);

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {

            showError(
                "Amount must be greater than zero."
            );

            return;
        }

        // Store verified receiver for this transfer
        final int receiverAccount = verifiedAccount;
        final String confirmedName = receiverName;

        // Confirmation popup
        int confirm = JOptionPane.showConfirmDialog(

            this,

            "Receiver Name: " + confirmedName
            + "\nAccount Number: " + receiverAccount
            + "\nTransfer Amount: Rs. " + amount
            + "\n\nConfirm this transfer?",

            "Confirm Money Transfer",

            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        setFormEnabled(false);

        transferButton.setText("Processing...");

        // Database transfer operation
        SwingWorker<String, Void> worker =
            new SwingWorker<String, Void>() {

            @Override
            protected String doInBackground()
                    throws Exception {

                try (Connection con =
                        DatabaseConnection.getConnection()) {

                    AccountDAO dao = new AccountDAO();

                    return dao.transferMoney(
                        con,
                        senderAccount,
                        receiverAccount,
                        amount
                    );
                }
            }

            @Override
            protected void done() {

                transferButton.setText("Transfer");

                try {

                    String result = get();

                    if ("Money transferred successfully!"
                            .equals(result)) {

                        JOptionPane.showMessageDialog(

                            TransferDialog.this,

                            "Money transferred successfully!"
                            + "\n\nReceiver: " + confirmedName
                            + "\nAccount Number: "
                            + receiverAccount
                            + "\nAmount: Rs. " + amount,

                            "Transfer Successful",

                            JOptionPane.INFORMATION_MESSAGE
                        );

                        dashboard.refreshBalance();

                        dispose();

                    } else {

                        showError(result);

                        dashboard.refreshBalance();

                        setFormEnabled(true);
                    }

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                    dashboard.refreshBalance();

                    showError(
                        "Transfer interrupted.\n"
                        + "Check your balance and history "
                        + "before retrying."
                    );

                    dispose();

                } catch (ExecutionException e) {

                    dashboard.refreshBalance();

                    showError(
                        "Unable to confirm transfer.\n"
                        + "Check your balance and history "
                        + "before retrying."
                    );

                    e.getCause().printStackTrace();

                    dispose();
                }
            }
        };

        worker.execute();
    }
}