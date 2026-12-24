package atm.ui.dialogs;
import javax.swing.*;

import atm.dao.AccountDAO;
import atm.database.DatabaseConnection;
import atm.ui.DashboardFrame;

import java.awt.*;
import java.math.BigDecimal;
import java.sql.Connection;
import java.util.concurrent.ExecutionException;

public class DepositDialog extends JDialog {

    private final int accountNumber;
    private final DashboardFrame dashboard;

    private JTextField amountField;
    private JButton depositButton;
    private JButton cancelButton;

    public DepositDialog(DashboardFrame dashboard,
                         int accountNumber) {

        super(dashboard, "Deposit Money", true);

        this.dashboard = dashboard;
        this.accountNumber = accountNumber;

        // Dialog settings
        setSize(450, 310);
        setLocationRelativeTo(dashboard);
        setResizable(false);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        // Main panel
        JPanel panel = new JPanel(
            new BorderLayout(0, 20)
        );

        panel.setBackground(new Color(15, 23, 42));

        panel.setBorder(
            BorderFactory.createEmptyBorder(25, 30, 25, 30)
        );

        // Title
        JLabel title = new JLabel(
            "Deposit Money",
            SwingConstants.CENTER
        );

        title.setFont(
            new Font("Segoe UI", Font.BOLD, 26)
        );

        title.setForeground(Color.WHITE);

        panel.add(title, BorderLayout.NORTH);

        // Input panel
        JPanel inputPanel = new JPanel(
            new GridLayout(2, 1, 0, 8)
        );

        inputPanel.setOpaque(false);

        JLabel amountLabel = new JLabel(
            "Enter Amount (Rs.)"
        );

        amountLabel.setFont(
            new Font("Segoe UI", Font.BOLD, 16)
        );

        amountLabel.setForeground(
            new Color(203, 213, 225)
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

        panel.add(inputPanel, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(
            new GridLayout(1, 2, 15, 0)
        );

        buttonPanel.setOpaque(false);

        depositButton = createButton(
            "Deposit",
            new Color(5, 120, 87)
        );

        cancelButton = createButton(
            "Cancel",
            new Color(71, 85, 105)
        );

        // Button actions
        depositButton.addActionListener(e -> {
            handleDeposit();
        });

        cancelButton.addActionListener(e -> {
            dispose();
        });

        buttonPanel.add(depositButton);
        buttonPanel.add(cancelButton);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        add(panel);

        // Press Enter to deposit
        getRootPane().setDefaultButton(depositButton);
    }

    // Reusable button styling
    private JButton createButton(String text, Color color) {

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

    // Error popup
    private void showError(String message) {

        JOptionPane.showMessageDialog(
            this,
            message,
            "Deposit Error",
            JOptionPane.ERROR_MESSAGE
        );
    }

    // Deposit operation
    private void handleDeposit() {

        String input = amountField.getText().trim();

        // Empty field validation
        if (input.isEmpty()) {

            showError("Please enter an amount.");
            return;
        }

        // Amount format validation
        if (!input.matches(
                "[0-9]{1,10}([.][0-9]{1,2})?")) {

            showError("Please enter a valid amount.");
            return;
        }

        BigDecimal amount = new BigDecimal(input)
                .setScale(2);

        // Positive amount validation
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {

            showError("Amount must be greater than zero.");
            return;
        }

        // Confirmation popup
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to deposit Rs. "
            + amount + "?",
            "Confirm Deposit",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        // Disable controls during deposit
        depositButton.setEnabled(false);
        depositButton.setText("Processing...");

        cancelButton.setEnabled(false);
        amountField.setEnabled(false);

        setDefaultCloseOperation(
            JDialog.DO_NOTHING_ON_CLOSE
        );

        // Background database operation
        SwingWorker<Boolean, Void> worker =
            new SwingWorker<Boolean, Void>() {

            @Override
            protected Boolean doInBackground()
                    throws Exception {

                try (Connection con =
                        DatabaseConnection.getConnection()) {

                    AccountDAO dao = new AccountDAO();

                    return dao.deposit(
                        con,
                        accountNumber,
                        amount
                    );
                }
            }

            @Override
            protected void done() {

                depositButton.setEnabled(true);
                depositButton.setText("Deposit");

                cancelButton.setEnabled(true);
                amountField.setEnabled(true);

                setDefaultCloseOperation(
                    JDialog.DISPOSE_ON_CLOSE
                );

                try {

                    boolean success = get();

                    if (success) {

                        JOptionPane.showMessageDialog(
                            DepositDialog.this,

                            "Amount deposited successfully!"
                            + "\n\nDeposited Amount: Rs. "
                            + amount,

                            "Deposit Successful",
                            JOptionPane.INFORMATION_MESSAGE
                        );

                        // Refresh dashboard balance
                        dashboard.refreshBalance();

                        // Close deposit popup
                        dispose();

                    } else {

                        showError("Deposit failed.");
                    }

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                    showError(
                        "Deposit interrupted. Check your balance."
                    );

                } catch (ExecutionException e) {

                    showError(
                        "Unable to confirm deposit.\n"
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