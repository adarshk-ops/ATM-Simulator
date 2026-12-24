package atm.ui;
import javax.swing.*;

import atm.dao.AccountDAO;
import atm.database.DatabaseConnection;
import atm.ui.dialogs.ChangePinDialog;
import atm.ui.dialogs.DepositDialog;
import atm.ui.dialogs.TransactionHistoryDialog;
import atm.ui.dialogs.TransferDialog;
import atm.ui.dialogs.WithdrawDialog;

import java.awt.*;
import java.math.BigDecimal;
import java.sql.Connection;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.concurrent.ExecutionException;

public class DashboardFrame extends JFrame {

    private final int accountNumber;
    private final String holderName;

    private JLabel balanceLabel;

    private JButton refreshButton;
    private JButton hideBalanceButton;

    private BigDecimal currentBalance;

    private boolean balanceVisible = true;

    // Theme colors
    private final Color backgroundColor =
            new Color(15, 23, 42);

    private final Color cardColor =
            new Color(30, 41, 59);

    private final Color primaryColor =
            new Color(37, 99, 235);

    private final Color textColor = Color.WHITE;

    private final Color secondaryText =
            new Color(148, 163, 184);

    public DashboardFrame(int accountNumber,
                          String holderName) {

        this.accountNumber = accountNumber;
        this.holderName = holderName;

        // Window settings
        setTitle("ATM Simulator - Dashboard");
        setSize(1000, 680);
        setMinimumSize(new Dimension(850, 620));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Main panel
        JPanel mainPanel = new JPanel(
            new BorderLayout(0, 25)
        );

        mainPanel.setBackground(backgroundColor);

        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(30, 40, 30, 40)
        );

        // Header
        mainPanel.add(
            createHeader(),
            BorderLayout.NORTH
        );

        // Dashboard content
        JPanel contentPanel = new JPanel(
            new BorderLayout(0, 25)
        );

        contentPanel.setOpaque(false);

        contentPanel.add(
            createCustomerPanel(),
            BorderLayout.NORTH
        );

        contentPanel.add(
            createBalanceCard(),
            BorderLayout.CENTER
        );

        contentPanel.add(
            createActionsPanel(),
            BorderLayout.SOUTH
        );

        mainPanel.add(
            contentPanel,
            BorderLayout.CENTER
        );

        // Footer
        JLabel footer = new JLabel(
            "ATM Simulator  |  Digital Banking",
            SwingConstants.CENTER
        );

        footer.setForeground(secondaryText);

        footer.setFont(
            new Font("Segoe UI", Font.PLAIN, 13)
        );

        mainPanel.add(
            footer,
            BorderLayout.SOUTH
        );

        add(mainPanel);

        // Fetch balance from MySQL
        refreshBalance();
    }

    // Header section
    private JPanel createHeader() {

        JPanel header = new JPanel(
            new BorderLayout()
        );

        header.setOpaque(false);

        JLabel title = new JLabel("ATM SIMULATOR");

        title.setFont(
            new Font("Segoe UI", Font.BOLD, 24)
        );

        title.setForeground(textColor);

        JButton logoutButton = createButton(
            "Logout",
            new Color(185, 28, 28)
        );

        logoutButton.setPreferredSize(
            new Dimension(120, 42)
        );

        logoutButton.addActionListener(e -> {
            logout();
        });

        header.add(title, BorderLayout.WEST);
        header.add(logoutButton, BorderLayout.EAST);

        return header;
    }

    // Customer information
    private JPanel createCustomerPanel() {

        JPanel customerPanel = new JPanel(
            new GridLayout(2, 1, 0, 5)
        );

        customerPanel.setOpaque(false);

        JLabel welcomeLabel = new JLabel(
            "Welcome, " + holderName
        );

        welcomeLabel.setFont(
            new Font("Segoe UI", Font.BOLD, 30)
        );

        welcomeLabel.setForeground(textColor);

        JLabel accountLabel = new JLabel(
            "Account Number: " + accountNumber
        );

        accountLabel.setFont(
            new Font("Segoe UI", Font.PLAIN, 17)
        );

        accountLabel.setForeground(secondaryText);

        customerPanel.add(welcomeLabel);
        customerPanel.add(accountLabel);

        return customerPanel;
    }

    // Balance card
    private JPanel createBalanceCard() {

        JPanel balanceCard = new JPanel(
            new BorderLayout(10, 10)
        );

        balanceCard.setBackground(primaryColor);

        balanceCard.setBorder(
            BorderFactory.createEmptyBorder(
                25, 30, 25, 30
            )
        );

        JPanel balanceInfo = new JPanel(
            new GridLayout(2, 1)
        );

        balanceInfo.setOpaque(false);

        JLabel balanceTitle = new JLabel(
            "Available Balance"
        );

        balanceTitle.setFont(
            new Font("Segoe UI", Font.PLAIN, 18)
        );

        balanceTitle.setForeground(
            new Color(219, 234, 254)
        );

        balanceLabel = new JLabel("Loading...");

        balanceLabel.setFont(
            new Font("Segoe UI", Font.BOLD, 38)
        );

        balanceLabel.setForeground(Color.WHITE);

        balanceInfo.add(balanceTitle);
        balanceInfo.add(balanceLabel);

        balanceCard.add(
            balanceInfo,
            BorderLayout.CENTER
        );

        // Refresh button
        refreshButton = createButton(
            "Refresh",
            new Color(29, 78, 216)
        );

        refreshButton.setPreferredSize(
            new Dimension(120, 42)
        );

        refreshButton.addActionListener(e -> {
            refreshBalance();
        });

        JPanel refreshPanel = new JPanel(
            new GridBagLayout()
        );

        refreshPanel.setOpaque(false);

        refreshPanel.add(refreshButton);

        balanceCard.add(
            refreshPanel,
            BorderLayout.EAST
        );

        return balanceCard;
    }

    // Quick actions
    private JPanel createActionsPanel() {

        JPanel actionsPanel = new JPanel(
            new BorderLayout(0, 15)
        );

        actionsPanel.setOpaque(false);

        JLabel actionsTitle = new JLabel(
            "Quick Actions"
        );

        actionsTitle.setFont(
            new Font("Segoe UI", Font.BOLD, 21)
        );

        actionsTitle.setForeground(textColor);

        actionsPanel.add(
            actionsTitle,
            BorderLayout.NORTH
        );

        JPanel buttonPanel = new JPanel(
            new GridLayout(2, 3, 15, 15)
        );

        buttonPanel.setOpaque(false);

        JButton depositButton = createButton(
            "Deposit Money",
            new Color(5, 120, 87)
        );

        JButton withdrawButton = createButton(
            "Withdraw Money",
            new Color(194, 65, 12)
        );

        JButton transferButton = createButton(
            "Transfer Money",
            new Color(109, 40, 217)
        );

        JButton historyButton = createButton(
            "Transaction History",
            cardColor
        );

        JButton changePinButton = createButton(
            "Change PIN",
            cardColor
        );

        hideBalanceButton = createButton(
            "Hide Balance",
            cardColor
        );

        // Button actions
        depositButton.addActionListener(e -> {

    DepositDialog dialog = new DepositDialog(
        DashboardFrame.this,
        accountNumber
    );

    dialog.setVisible(true);
});

        withdrawButton.addActionListener(e -> {

    WithdrawDialog dialog = new WithdrawDialog(
        DashboardFrame.this,
        accountNumber
    );

    dialog.setVisible(true);
});

        transferButton.addActionListener(e -> {

    TransferDialog dialog = new TransferDialog(
        DashboardFrame.this,
        accountNumber
    );

    dialog.setVisible(true);
});

        historyButton.addActionListener(e -> {

    TransactionHistoryDialog dialog =
        new TransactionHistoryDialog(
            DashboardFrame.this,
            accountNumber
        );

    dialog.setVisible(true);
});

        changePinButton.addActionListener(e -> {

    ChangePinDialog dialog = new ChangePinDialog(
        DashboardFrame.this,
        accountNumber
    );

    dialog.setVisible(true);

    if (dialog.wasPinChanged()) {

        JOptionPane.showMessageDialog(
            DashboardFrame.this,

            "PIN changed successfully!\n"
            + "Please login using your new PIN.",

            "PIN Changed",

            JOptionPane.INFORMATION_MESSAGE
        );

        DashboardFrame.this.dispose();

        new LoginFrame().setVisible(true);
    }
});

        hideBalanceButton.addActionListener(e -> {
            toggleBalance();
        });

        // Add buttons to grid
        buttonPanel.add(depositButton);
        buttonPanel.add(withdrawButton);
        buttonPanel.add(transferButton);
        buttonPanel.add(historyButton);
        buttonPanel.add(changePinButton);
        buttonPanel.add(hideBalanceButton);

        actionsPanel.add(
            buttonPanel,
            BorderLayout.CENTER
        );

        return actionsPanel;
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
            new Dimension(200, 75)
        );

        button.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );

        // Hover effect
        button.addMouseListener(
            new java.awt.event.MouseAdapter() {

                @Override
                public void mouseEntered(
                        java.awt.event.MouseEvent e) {

                    if (button.isEnabled()) {
                        button.setBackground(color.brighter());
                    }
                }

                @Override
                public void mouseExited(
                        java.awt.event.MouseEvent e) {

                    button.setBackground(color);
                }
            }
        );

        return button;
    }

    // Fetch latest balance from MySQL
    public void refreshBalance() {

        refreshButton.setEnabled(false);
        refreshButton.setText("Loading...");

        SwingWorker<BigDecimal, Void> worker =
            new SwingWorker<BigDecimal, Void>() {

            @Override
            protected BigDecimal doInBackground()
                    throws Exception {

                try (Connection con =
                        DatabaseConnection.getConnection()) {

                    AccountDAO dao = new AccountDAO();

                    return dao.getBalance(
                        con,
                        accountNumber
                    );
                }
            }

            @Override
            protected void done() {

                if (!isDisplayable()) {
                    return;
                }

                refreshButton.setEnabled(true);
                refreshButton.setText("Refresh");

                try {

                    currentBalance = get();

                    updateBalanceDisplay();

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                    currentBalance = null;
                    balanceLabel.setText("Unavailable");

                } catch (ExecutionException e) {

                    currentBalance = null;

                    balanceLabel.setText("Unavailable");

                    JOptionPane.showMessageDialog(
                        DashboardFrame.this,
                        "Unable to retrieve balance.",
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE
                    );

                    e.getCause().printStackTrace();
                }
            }
        };

        worker.execute();
    }

    // Format and display balance
    private void updateBalanceDisplay() {

        if (!balanceVisible) {

            balanceLabel.setText("Rs. ******");

        } else if (currentBalance != null) {

            NumberFormat formatter =
                NumberFormat.getNumberInstance(
                    Locale.forLanguageTag("en-IN")
                );

            formatter.setMinimumFractionDigits(2);
            formatter.setMaximumFractionDigits(2);

            balanceLabel.setText(
                "Rs. " + formatter.format(currentBalance)
            );

        } else {

            balanceLabel.setText("Unavailable");
        }
    }

    // Show or hide balance
    private void toggleBalance() {

        balanceVisible = !balanceVisible;

        if (balanceVisible) {

            hideBalanceButton.setText("Hide Balance");

        } else {

            hideBalanceButton.setText("Show Balance");
        }

        updateBalanceDisplay();
    }

    // Temporary popup
    private void showComingSoon(String feature) {

        JOptionPane.showMessageDialog(
            this,
            feature + " will be implemented soon.",
            "Coming Soon",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    // Logout confirmation
    private void logout() {

        int choice = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to logout?",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {

            new WelcomeFrame().setVisible(true);

            dispose();
        }
    }
}