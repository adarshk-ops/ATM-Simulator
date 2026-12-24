package atm.ui.dialogs;
import javax.swing.*;

import atm.dao.AccountDAO;
import atm.database.DatabaseConnection;
import atm.ui.DashboardFrame;

import java.awt.*;
import java.math.BigDecimal;
import java.sql.Connection;
import java.util.concurrent.ExecutionException;

public class WithdrawDialog extends JDialog {

    private final int accountNumber;
    private final DashboardFrame dashboard;

    private JTextField amountField;

    private JButton withdrawButton;
    private JButton cancelButton;

    private JPanel quickPanel;

    // Theme colors
    private final Color backgroundColor =
            new Color(15, 23, 42);

    private final Color quickButtonColor =
            new Color(37, 99, 235);

    private final Color withdrawColor =
            new Color(194, 65, 12);

    public WithdrawDialog(DashboardFrame dashboard,
                          int accountNumber) {

        super(dashboard, "Withdraw Money", true);

        this.dashboard = dashboard;
        this.accountNumber = accountNumber;

        // Dialog settings
        setSize(480, 470);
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
            "Withdraw Money",
            SwingConstants.CENTER
        );

        title.setFont(
            new Font("Segoe UI", Font.BOLD, 26)
        );

        title.setForeground(Color.WHITE);

        panel.add(title, BorderLayout.NORTH);

        // Center panel
        JPanel centerPanel = new JPanel(
            new GridLayout(2, 1, 0, 15)
        );

        centerPanel.setOpaque(false);

        // Quick withdrawal section
        JPanel quickSection = new JPanel(
            new BorderLayout(0, 12)
        );

        quickSection.setOpaque(false);

        JLabel quickLabel = createLabel(
            "Quick Withdrawal"
        );

        quickSection.add(
            quickLabel,
            BorderLayout.NORTH
        );

        // Quick amount buttons
        quickPanel = new JPanel(
            new GridLayout(2, 2, 12, 12)
        );

        quickPanel.setOpaque(false);

        int[] amounts = {500, 1000, 2000, 5000};

        for (int amount : amounts) {

            JButton button = createButton(
                "Rs. " + amount,
                quickButtonColor
            );

            button.addActionListener(e -> {

                amountField.setText(
                    String.valueOf(amount)
                );
            });

            quickPanel.add(button);
        }

        quickSection.add(
            quickPanel,
            BorderLayout.CENTER
        );

        centerPanel.add(quickSection);

        // Custom amount section
        JPanel inputPanel = new JPanel(
            new GridLayout(2, 1, 0, 8)
        );

        inputPanel.setOpaque(false);

        JLabel amountLabel = createLabel(
            "Enter Custom Amount (Rs.)"
        );

        amountField = new JTextField();

        amountField.setFont(
            new Font("Segoe UI", Font.PLAIN, 20)
        );

        amountField.setBorder(
            BorderFactory.createEmptyBorder(
                5, 12, 5, 12
            )
        );

        inputPanel.add(amountLabel);
        inputPanel.add(amountField);

        centerPanel.add(inputPanel);

        panel.add(
            centerPanel,
            BorderLayout.CENTER
        );

        // Bottom button panel
        JPanel buttonPanel = new JPanel(
            new GridLayout(1, 2, 15, 0)
        );

        buttonPanel.setOpaque(false);

        withdrawButton = createButton(
            "Withdraw",
            withdrawColor
        );

        cancelButton = createButton(
            "Cancel",
            new Color(71, 85, 105)
        );

        // Button actions
        withdrawButton.addActionListener(e -> {

            handleWithdraw();
        });

        cancelButton.addActionListener(e -> {

            dispose();
        });

        buttonPanel.add(withdrawButton);
        buttonPanel.add(cancelButton);

        panel.add(
            buttonPanel,
            BorderLayout.SOUTH
        );

        add(panel);

        getRootPane().setDefaultButton(
            withdrawButton
        );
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

    // Display error popup
    private void showError(String message) {

        JOptionPane.showMessageDialog(
            this,
            message,
            "Withdrawal Error",
            JOptionPane.ERROR_MESSAGE
        );
    }

    // Enable or disable controls
    private void setFormEnabled(boolean enabled) {

        amountField.setEnabled(enabled);
        withdrawButton.setEnabled(enabled);
        cancelButton.setEnabled(enabled);

        for (Component component :
                quickPanel.getComponents()) {

            component.setEnabled(enabled);
        }

        setDefaultCloseOperation(
            enabled
                ? JDialog.DISPOSE_ON_CLOSE
                : JDialog.DO_NOTHING_ON_CLOSE
        );
    }

    // Withdrawal operation
    private void handleWithdraw() {

        String input = amountField.getText().trim();

        // Empty field validation
        if (input.isEmpty()) {

            showError("Please enter an amount.");
            return;
        }

        // Amount format validation
        if (!input.matches(
                "[0-9]{1,10}([.][0-9]{1,2})?")) {

            showError("Enter a valid withdrawal amount.");
            return;
        }

        BigDecimal amount = new BigDecimal(input)
                .setScale(2);

        // Positive amount validation
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {

            showError(
                "Amount must be greater than zero."
            );

            return;
        }

        // Confirmation popup
        int confirm = JOptionPane.showConfirmDialog(

            this,

            "Are you sure you want to withdraw Rs. "
            + amount + "?",

            "Confirm Withdrawal",

            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        // Disable controls
        setFormEnabled(false);

        withdrawButton.setText("Processing...");

        // Background database operation
        SwingWorker<Boolean, Void> worker =
            new SwingWorker<Boolean, Void>() {

            @Override
            protected Boolean doInBackground()
                    throws Exception {

                try (Connection con =
                        DatabaseConnection.getConnection()) {

                    AccountDAO dao = new AccountDAO();

                    return dao.withdraw(
                        con,
                        accountNumber,
                        amount
                    );
                }
            }

            @Override
            protected void done() {

                setFormEnabled(true);

                withdrawButton.setText("Withdraw");

                try {

                    boolean success = get();

                    if (success) {

                        JOptionPane.showMessageDialog(

                            WithdrawDialog.this,

                            "Withdrawal successful!"
                            + "\n\nWithdrawn Amount: Rs. "
                            + amount,

                            "Withdrawal Successful",

                            JOptionPane.INFORMATION_MESSAGE
                        );

                        // Update dashboard balance
                        dashboard.refreshBalance();

                        // Close popup
                        dispose();

                    } else {

                        showError(
                            "Insufficient balance or "
                            + "account unavailable."
                        );

                        dashboard.refreshBalance();

                        amountField.requestFocusInWindow();
                    }

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                    showError(
                        "Withdrawal interrupted.\n"
                        + "Check your balance before retrying."
                    );

                    dashboard.refreshBalance();

                } catch (ExecutionException e) {

                    showError(
                        "Unable to confirm withdrawal.\n"
                        + "Check your balance before retrying."
                    );

                    dashboard.refreshBalance();

                    e.getCause().printStackTrace();
                }
            }
        };

        worker.execute();
    }
}