package atm.ui.dialogs;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.Connection;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import atm.dao.AccountDAO;
import atm.database.DatabaseConnection;
import atm.model.Transaction;

public class TransactionHistoryDialog extends JDialog {
    private static final Color BACKGROUND = new Color(15, 23, 42);
    private static final Color SURFACE = new Color(30, 41, 59);
    private static final Color MUTED = new Color(176, 192, 213);
    private static final Color GREEN = new Color(74, 222, 128);
    private static final Color RED = new Color(253, 164, 175);
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM uuuu, HH:mm:ss", Locale.ENGLISH);

    private final int accountNumber;
    private final JComboBox<String> filter = new JComboBox<>(new String[]{
            "All types", "Deposit", "Withdrawal", "Transfer in", "Transfer out"
    });
    private final JButton refresh = new JButton("Refresh");
    private final JLabel status = new JLabel("Loading transactions...");
    private final JLabel message = new JLabel("Loading transactions...", SwingConstants.CENTER);
    private final CardLayout cards = new CardLayout();
    private final JPanel body = new JPanel(cards);

    // Store dates and amounts in their original types so sorting works correctly.
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Date and time", "Type", "Amount (Rs.)"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int column) {
            return switch (column) {
                case 0 -> Integer.class;
                case 1 -> LocalDateTime.class;
                case 3 -> BigDecimal.class;
                default -> String.class;
            };
        }
    };

    private final JTable table = new JTable(model);
    private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);

    public TransactionHistoryDialog(JFrame dashboard, int accountNumber) {
        super(dashboard, "Transaction History", true);
        this.accountNumber = accountNumber;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setBackground(BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 26, 20, 26));
        setContentPane(panel);

        JPanel heading = new JPanel(new GridLayout(2, 1));
        heading.setOpaque(false);
        JLabel title = new JLabel("Transaction history");
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));
        title.setForeground(Color.WHITE);
        JLabel account = new JLabel("Account number: " + accountNumber);
        account.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        account.setForeground(MUTED);
        heading.add(title);
        heading.add(account);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 14));
        controls.setOpaque(false);
        filter.setPreferredSize(new Dimension(145, 36));
        filter.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        filter.getAccessibleContext().setAccessibleName("Filter by transaction type");
        filter.addActionListener(e -> applyFilter());
        controls.add(filter);
        styleButton(refresh, new Color(37, 99, 235));
        refresh.addActionListener(e -> loadHistory());
        controls.add(refresh);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(heading, BorderLayout.WEST);
        header.add(controls, BorderLayout.EAST);
        panel.add(header, BorderLayout.NORTH);

        configureTable();
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(SURFACE);
        message.setForeground(MUTED);
        message.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        body.setBackground(SURFACE);
        body.add(message, "message");
        body.add(scroll, "table");
        panel.add(body, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        status.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        status.setForeground(MUTED);
        footer.add(status, BorderLayout.WEST);
        JButton close = new JButton("Close");
        styleButton(close, new Color(71, 85, 105));
        close.addActionListener(e -> dispose());
        footer.add(close, BorderLayout.EAST);
        panel.add(footer, BorderLayout.SOUTH);

        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        setMinimumSize(new Dimension(690, 360));
        setSize(850, 510);
        setLocationRelativeTo(dashboard);
        loadHistory();
    }

    private void styleButton(JButton button, Color color) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 15));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(108, 36));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private void configureTable() {
        table.setRowSorter(sorter);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        table.setForeground(Color.WHITE);
        table.setBackground(SURFACE);
        table.setRowHeight(40);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(51, 65, 85));
        table.setSelectionBackground(new Color(34, 65, 105));
        table.setSelectionForeground(Color.WHITE);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));
        table.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean selected, boolean focused, int row, int column) {
                super.getTableCellRendererComponent(t, value, selected, focused, row, column);
                setBackground(new Color(47, 63, 86));
                setForeground(new Color(222, 233, 248));
                setFont(new Font("Segoe UI", Font.BOLD, 14));
                setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
                setHorizontalAlignment(column == 3 ? RIGHT : LEFT);
                var keys = sorter.getSortKeys();
                if (!keys.isEmpty() && keys.get(0).getColumn() == column) {
                    boolean ascending = keys.get(0).getSortOrder() == SortOrder.ASCENDING;
                    setText(value + (ascending ? "  \u2191" : "  \u2193"));
                }
                return this;
            }
        });
        int[] widths = {90, 270, 180, 200};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        // Only the displayed text changes. The database values stay intact.
        DefaultTableCellRenderer cells = new DefaultTableCellRenderer() {
            private final NumberFormat money = NumberFormat.getNumberInstance(Locale.forLanguageTag("en-IN"));

            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean selected, boolean focused, int row, int column) {
                super.getTableCellRendererComponent(t, value, selected, focused, row, column);
                setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
                setHorizontalAlignment(column == 3 ? RIGHT : LEFT);
                setForeground(Color.WHITE);

                if (column == 1 && value != null) {
                    setText(DATE_FORMAT.format((LocalDateTime) value));
                } else if (column == 3) {
                    // Use the visible row so the color follows the transaction after sorting.
                    String type = (String) t.getValueAt(row, 2);
                    boolean credit = type.equals("Deposit") || type.equals("Transfer in");
                    boolean debit = type.equals("Withdrawal") || type.equals("Transfer out");
                    String sign = credit ? "+ " : debit ? "- " : "";
                    setForeground(credit ? GREEN : debit ? RED : Color.WHITE);
                    money.setMinimumFractionDigits(2);
                    money.setMaximumFractionDigits(2);
                    setText(sign + money.format(value));
                }
                return this;
            }
        };
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(cells);
        }
    }

    private String displayType(String type) {
        return switch (type) {
            case "DEPOSIT" -> "Deposit";
            case "WITHDRAW" -> "Withdrawal";
            case "TRANSFER_IN" -> "Transfer in";
            case "TRANSFER_OUT" -> "Transfer out";
            default -> type;
        };
    }

    // Filtering uses the rows already loaded for this account. No new query is needed.
    private void applyFilter() {
        String type = (String) filter.getSelectedItem();
        if (filter.getSelectedIndex() == 0) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("^" + Pattern.quote(type) + "$", 2));
        }
        int visible = table.getRowCount();
        int total = model.getRowCount();
        status.setText("Showing " + visible + " of " + total
                + (total == 1 ? " transaction" : " transactions"));
        if (visible == 0) {
            message.setText(total == 0 ? "No transactions yet." : "No transactions match this filter.");
            cards.show(body, "message");
        } else {
            cards.show(body, "table");
        }
    }

    private void loadHistory() {
        refresh.setEnabled(false);
        filter.setEnabled(false);
        status.setText("Fetching account history...");
        message.setText("Loading transactions...");
        cards.show(body, "message");

        SwingWorker<List<Transaction>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Transaction> doInBackground() throws Exception {
                try (Connection con = DatabaseConnection.getConnection()) {
                    return new AccountDAO().getTransactionHistory(con, accountNumber);
                }
            }

            @Override
            protected void done() {
                if (!isDisplayable()) return;
                refresh.setEnabled(true);
                try {
                    List<Transaction> transactions = get();
                    model.setRowCount(0);
                    for (Transaction tx : transactions) {
                        model.addRow(new Object[]{
                            tx.getTransactionId(), tx.getTransactionDate(),
                            displayType(tx.getTransactionType()), tx.getAmount()
                        });
                    }
                    filter.setEnabled(true);
                    applyFilter();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    showLoadError();
                } catch (ExecutionException e) {
                    showLoadError();
                }
            }
        };
        worker.execute();
    }

    private void showLoadError() {
        message.setText("Could not load history. Check your connection and click Refresh.");
        status.setText("History unavailable");
        cards.show(body, "message");
    }
}
