package atm.ui.dialogs;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.Connection;
import java.util.Arrays;
import java.util.concurrent.ExecutionException;
import javax.swing.*;

import atm.dao.AccountDAO;
import atm.database.DatabaseConnection;

public class ChangePinDialog extends JDialog {
    private static final Color BACKGROUND = new Color(15, 23, 42);
    private static final Color MUTED = new Color(182, 197, 218);
    private static final Color ERROR = new Color(253, 164, 175);

    private final int accountNumber;
    private final JPasswordField currentField = new JPasswordField();
    private final JPasswordField newField = new JPasswordField();
    private final JPasswordField confirmField = new JPasswordField();
    private final char mask = currentField.getEchoChar();
    private final JCheckBox showPins = new JCheckBox("Show PINs");
    private final JLabel status = new JLabel("After the change, sign in again with your new PIN.");
    private final JButton cancelButton = new JButton("Cancel");
    private final JButton saveButton = new JButton("Change PIN");

    private boolean busy = false;
    private boolean pinChanged = false;

    public ChangePinDialog(JFrame dashboard, int accountNumber) {
        super(dashboard, "Change PIN", true);
        this.accountNumber = accountNumber;

        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setBackground(BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 28, 26, 28));
        setContentPane(panel);

        JPanel header = new JPanel(new BorderLayout(0, 5));
        header.setOpaque(false);
        JLabel title = new JLabel("Change PIN");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("Account " + accountNumber + "   |   Use a new 4-digit PIN");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(MUTED);
        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.SOUTH);
        panel.add(header, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(3, 1, 0, 14));
        form.setOpaque(false);
        form.add(fieldRow("Current PIN", currentField));
        form.add(fieldRow("New PIN", newField));
        form.add(fieldRow("Confirm new PIN", confirmField));
        panel.add(form, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout(0, 14));
        footer.setOpaque(false);
        showPins.setOpaque(false);
        showPins.setForeground(Color.WHITE);
        showPins.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        showPins.addActionListener(e -> setPinsVisible(showPins.isSelected()));
        footer.add(showPins, BorderLayout.NORTH);

        status.setForeground(MUTED);
        status.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        footer.add(status, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new GridLayout(1, 2, 12, 0));
        buttons.setOpaque(false);
        styleButton(cancelButton, new Color(71, 85, 105));
        styleButton(saveButton, new Color(37, 99, 235));
        cancelButton.addActionListener(e -> cancel());
        saveButton.addActionListener(e -> submit());
        buttons.add(cancelButton);
        buttons.add(saveButton);
        footer.add(buttons, BorderLayout.SOUTH);
        panel.add(footer, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(saveButton);
        getRootPane().registerKeyboardAction(e -> cancel(),
                KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);

        // Cancel, Escape and the window's X button all follow the same rules.
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                cancel();
            }
        });
        pack();
        setResizable(false);
        setLocationRelativeTo(dashboard);
    }

    // The dashboard checks this after the modal dialog closes.
    public boolean wasPinChanged() {
        return pinChanged;
    }

    private JPanel fieldRow(String text, JPasswordField field) {
        JPanel row = new JPanel(new BorderLayout(0, 6));
        row.setOpaque(false);
        JLabel label = new JLabel(text);
        label.setLabelFor(field);
        label.setFont(new Font("Segoe UI", Font.BOLD, 15));
        label.setForeground(Color.WHITE);
        field.setPreferredSize(new Dimension(390, 42));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 19));
        field.setBackground(new Color(30, 41, 59));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(81, 100, 126)),
                BorderFactory.createEmptyBorder(4, 12, 4, 12)));
        row.add(label, BorderLayout.NORTH);
        row.add(field, BorderLayout.CENTER);
        return row;
    }

    private void styleButton(JButton button, Color color) {
        button.setPreferredSize(new Dimension(160, 44));
        button.setFont(new Font("Segoe UI", Font.BOLD, 16));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setBorderPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private void setPinsVisible(boolean visible) {
        char echo = visible ? (char) 0 : mask;
        currentField.setEchoChar(echo);
        newField.setEchoChar(echo);
        confirmField.setEchoChar(echo);
    }

    private void clearFields() {
        showPins.setSelected(false);
        setPinsVisible(false);
        currentField.setText("");
        newField.setText("");
        confirmField.setText("");
    }

    private void cancel() {
        if (busy) return;
        clearFields();
        dispose();
    }

    private void setBusy(boolean working) {
        busy = working;
        currentField.setEnabled(!working);
        newField.setEnabled(!working);
        confirmField.setEnabled(!working);
        showPins.setEnabled(!working);
        cancelButton.setEnabled(!working);
        saveButton.setEnabled(!working);
        saveButton.setText(working ? "Saving..." : "Change PIN");
    }

    // Checking characters preserves leading zeros in PINs such as 0123.
    private boolean isFourDigits(char[] pin) {
        if (pin.length != 4) return false;
        for (char digit : pin) {
            if (digit < '0' || digit > '9') return false;
        }
        return true;
    }

    private void showError(String message, JPasswordField field) {
        status.setForeground(ERROR);
        status.setText(message);
        field.requestFocusInWindow();
        field.selectAll();
    }

    private void submit() {
        if (busy) return;
        char[] current = currentField.getPassword();
        char[] next = newField.getPassword();
        char[] confirm = confirmField.getPassword();

        try {
            if (!isFourDigits(current)) {
                showError("Enter your 4-digit current PIN.", currentField);
            } else if (!isFourDigits(next)) {
                showError("Your new PIN must contain exactly 4 digits.", newField);
            } else if (Arrays.equals(current, next)) {
                showError("Choose a PIN different from your current PIN.", newField);
            } else if (!Arrays.equals(next, confirm)) {
                showError("The new PINs do not match.", confirmField);
            } else {
                // The worker owns its copies until the database call finishes.
                savePin(current.clone(), next.clone());
            }
        } finally {
            Arrays.fill(current, '\0');
            Arrays.fill(next, '\0');
            Arrays.fill(confirm, '\0');
        }
    }

    private void savePin(char[] current, char[] next) {
        clearFields();
        setBusy(true);
        status.setForeground(MUTED);
        status.setText("Checking your current PIN and saving the new one...");

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                try (Connection con = DatabaseConnection.getConnection()) {
                    // The existing DAO verifies the old PIN and hashes the new one.
                    return new AccountDAO().changePin(con, accountNumber,
                            new String(current), new String(next));
                } finally {
                    Arrays.fill(current, '\0');
                    Arrays.fill(next, '\0');
                }
            }

            @Override
            protected void done() {
                if (!isDisplayable()) return;
                setBusy(false);
                try {
                    if (get()) {
                        pinChanged = true;
                        dispose();
                    } else {
                        showError("PIN unchanged. Check your current PIN and try again.", currentField);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    showError("Update interrupted. Sign in again to check.", currentField);
                } catch (ExecutionException e) {
                    showError("Could not confirm the change. Sign in again to check.", currentField);
                }
            }
        };
        worker.execute();
    }
}
