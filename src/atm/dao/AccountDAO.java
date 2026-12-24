package atm.dao;
import java.math.BigDecimal;
import java.security.GeneralSecurityException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import atm.model.Transaction;
import atm.util.PinUtil;
public class AccountDAO {

    public int createAccount(Connection con,
                         String name,
                         String pin,
                         BigDecimal balance)
        throws SQLException, GeneralSecurityException {

    if (name == null || name.isBlank() || name.length() > 100) {
        throw new IllegalArgumentException("Invalid account holder name");
    }

    if (balance == null
            || balance.compareTo(BigDecimal.ZERO) < 0
            || balance.scale() > 2) {
        throw new IllegalArgumentException("Invalid balance");
    }

    String hashedPin = PinUtil.hashPin(pin);

    String sql = "INSERT INTO accounts "
               + "(holder_name, pin_hash, balance) "
               + "VALUES (?, ?, ?)";

    try (PreparedStatement ps = con.prepareStatement(
            sql, Statement.RETURN_GENERATED_KEYS)) {

        ps.setString(1, name.trim());
        ps.setString(2, hashedPin);
        ps.setBigDecimal(3, balance);

        int rows = ps.executeUpdate();

        if (rows == 1) {
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        throw new SQLException("Account creation failed");
    }
}
public String findReceiverName(Connection con,
                               int receiverAccount)
        throws SQLException {

    String sql = "SELECT holder_name FROM accounts "
               + "WHERE account_number = ?";

    try (PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, receiverAccount);

        try (ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getString("holder_name");
            }
        }
    }

    return null;
}
public boolean changePin(Connection con,
                         int accountNumber,
                         String currentPin,
                         String newPin)
        throws SQLException, GeneralSecurityException {

    if (currentPin == null
            || newPin == null
            || !newPin.matches("[0-9]{4}")
            || currentPin.equals(newPin)) {
        return false;
    }

    String selectSQL = "SELECT pin_hash FROM accounts "
                     + "WHERE account_number = ?";

    String oldHash;

    try (PreparedStatement ps =
            con.prepareStatement(selectSQL)) {

        ps.setInt(1, accountNumber);

        try (ResultSet rs = ps.executeQuery()) {

            if (!rs.next()) {
                return false;
            }

            oldHash = rs.getString("pin_hash");
        }
    }

    // Verify the current PIN
    if (!PinUtil.verifyPin(currentPin, oldHash)) {
        return false;
    }

    // Generate a new PIN hash
    String newHash = PinUtil.hashPin(newPin);

    String updateSQL = "UPDATE accounts "
                     + "SET pin_hash = ? "
                     + "WHERE account_number = ? "
                     + "AND BINARY pin_hash = ?";

    try (PreparedStatement ps =
            con.prepareStatement(updateSQL)) {

        ps.setString(1, newHash);
        ps.setInt(2, accountNumber);
        ps.setString(3, oldHash);

        return ps.executeUpdate() == 1;
    }
}
public boolean authenticate(Connection con,
                            int accountNumber,
                            String pin)
        throws SQLException, GeneralSecurityException {

    String sql = "SELECT pin_hash FROM accounts "
               + "WHERE account_number = ?";

    try (PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, accountNumber);

        try (ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {

                String storedHash = rs.getString("pin_hash");

                return PinUtil.verifyPin(pin, storedHash);
            }
        }
    }

    return false;
}
public List<Transaction> getTransactionHistory(
        Connection con, int accountNumber)
        throws SQLException {

    List<Transaction> history = new ArrayList<>();

    String sql = "SELECT transaction_id, "
               + "transaction_type, amount, transaction_date "
               + "FROM transactions "
               + "WHERE account_number = ? "
               + "ORDER BY transaction_id DESC";

    try (PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, accountNumber);

        try (ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Timestamp ts = rs.getTimestamp("transaction_date");

                Transaction transaction = new Transaction(

                    rs.getInt("transaction_id"),

                    rs.getString("transaction_type"),

                    rs.getBigDecimal("amount"),

                    ts != null ? ts.toLocalDateTime() : null
                );

                history.add(transaction);
            }
        }
    }

    return history;
}
public boolean deposit(Connection con,
                       int accountNumber,
                       BigDecimal amount)
        throws SQLException {

    if (amount == null
            || amount.compareTo(BigDecimal.ZERO) <= 0
            || amount.scale() > 2) {
        return false;
    }

    String sql = "UPDATE accounts "
               + "SET balance = balance + ? "
               + "WHERE account_number = ?";

    con.setAutoCommit(false);

    try {

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setBigDecimal(1, amount);
            ps.setInt(2, accountNumber);

            int rows = ps.executeUpdate();

            if (rows != 1) {
                con.rollback();
                return false;
            }
        }

        // Record the transaction
        recordTransaction(
            con, accountNumber, "DEPOSIT", amount
        );

        con.commit();

        return true;

    } catch (SQLException | RuntimeException e) {

        rollbackQuietly(con, e);
        throw e;

    } finally {

        restoreAutoCommit(con);
    }
}
public boolean withdraw(Connection con,
                        int accountNumber,
                        BigDecimal amount)
        throws SQLException {

    if (amount == null
            || amount.compareTo(BigDecimal.ZERO) <= 0
            || amount.scale() > 2) {
        return false;
    }

    String sql = "UPDATE accounts "
               + "SET balance = balance - ? "
               + "WHERE account_number = ? "
               + "AND balance >= ?";

    con.setAutoCommit(false);

    try {

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setBigDecimal(1, amount);
            ps.setInt(2, accountNumber);
            ps.setBigDecimal(3, amount);

            int rows = ps.executeUpdate();

            if (rows != 1) {
                con.rollback();
                return false;
            }
        }

        // Record successful withdrawal
        recordTransaction(
            con, accountNumber, "WITHDRAW", amount
        );

        con.commit();

        return true;

    } catch (SQLException | RuntimeException e) {

        rollbackQuietly(con, e);
        throw e;

    } finally {

        restoreAutoCommit(con);
    }
}
public String transferMoney(Connection con,
                            int senderAccount,
                            int receiverAccount,
                            BigDecimal amount)
        throws SQLException {

    if (senderAccount == receiverAccount) {
        return "Cannot transfer money to your own account.";
    }

    if (amount == null
            || amount.compareTo(BigDecimal.ZERO) <= 0
            || amount.scale() > 2) {
        return "Invalid transfer amount.";
    }

    String debitSQL = "UPDATE accounts "
                    + "SET balance = balance - ? "
                    + "WHERE account_number = ? "
                    + "AND balance >= ?";

    String creditSQL = "UPDATE accounts "
                     + "SET balance = balance + ? "
                     + "WHERE account_number = ?";

    con.setAutoCommit(false);

    try {

        // Step 1: Deduct money from sender
        try (PreparedStatement ps =
                con.prepareStatement(debitSQL)) {

            ps.setBigDecimal(1, amount);
            ps.setInt(2, senderAccount);
            ps.setBigDecimal(3, amount);

            int rows = ps.executeUpdate();

            if (rows != 1) {
                con.rollback();
                return "Insufficient balance or sender unavailable.";
            }
        }

        // Step 2: Credit money to receiver
        try (PreparedStatement ps =
                con.prepareStatement(creditSQL)) {

            ps.setBigDecimal(1, amount);
            ps.setInt(2, receiverAccount);

            int rows = ps.executeUpdate();

            if (rows != 1) {
                con.rollback();
                return "Receiver account does not exist.";
            }
        }

        // Step 3: Record sender transaction
        recordTransaction(
            con, senderAccount, "TRANSFER_OUT", amount
        );

        // Step 4: Record receiver transaction
        recordTransaction(
            con, receiverAccount, "TRANSFER_IN", amount
        );

        // Save all changes
        con.commit();

        return "Money transferred successfully!";

    } catch (SQLException | RuntimeException e) {

        rollbackQuietly(con, e);
        throw e;

    } finally {

        restoreAutoCommit(con);
    }
}
public String getHolderName(Connection con, int accountNumber)
        throws SQLException {

    String sql = "SELECT holder_name FROM accounts "
               + "WHERE account_number = ?";

    try (PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, accountNumber);

        try (ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getString("holder_name");
            }
        }
    }

    throw new SQLException("Account not found");
}
public BigDecimal getBalance(Connection con, int accountNumber)
        throws SQLException {

    String sql = "SELECT balance FROM accounts "
               + "WHERE account_number = ?";

    try (PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, accountNumber);

        try (ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getBigDecimal("balance");
            }
        }
    }

    throw new SQLException("Account not found");
}
public void recordTransaction(Connection con,
                              int accountNumber,
                              String type,
                              BigDecimal amount)
        throws SQLException {

    String sql = "INSERT INTO transactions "
               + "(account_number, transaction_type, amount) "
               + "VALUES (?, ?, ?)";

    try (PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, accountNumber);
        ps.setString(2, type);
        ps.setBigDecimal(3, amount);

        ps.executeUpdate();
    }
}
    public void displayAccounts(Connection con)
            throws SQLException {

        String sql = "SELECT account_number, holder_name, balance FROM accounts";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            boolean found = false;

            while (rs.next()) {
                found = true;

                System.out.println("Account Number: "
                        + rs.getInt("account_number"));

                System.out.println("Holder Name: "
                        + rs.getString("holder_name"));

                System.out.println("Balance: "
                        + rs.getBigDecimal("balance"));

                System.out.println("-------------------");
            }

            if (!found) {
                System.out.println("No accounts found.");
            }
        }
    }

    private void rollbackQuietly(Connection con, Throwable original) {
        try {
            con.rollback();
        } catch (SQLException rbEx) {
            original.addSuppressed(rbEx);
        }
    }

    private void restoreAutoCommit(Connection con) {
        try {
            con.setAutoCommit(true);
        } catch (SQLException ignored) {
            // Connection may already be closed or broken.
        }
    }
}