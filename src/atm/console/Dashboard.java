package atm.console;
import java.io.Console;
import java.math.BigDecimal;
import java.sql.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

import atm.dao.AccountDAO;
import atm.model.Transaction;

import java.security.GeneralSecurityException;

public class Dashboard {

    public static void showDashboard(Connection con,
                                     Console console,
                                     int accountNumber)
            throws SQLException,GeneralSecurityException{

        AccountDAO dao = new AccountDAO();

        String holderName = dao.getHolderName(
            con, accountNumber
        );

        while (true) {

            System.out.println("\n================================");
            System.out.println("       WELCOME, "
                    + holderName.toUpperCase());
            System.out.println("       Account No: "
                    + accountNumber);
            System.out.println("================================");

            System.out.println("1. Check Balance");
            System.out.println("2. Deposit Money");
            System.out.println("3. Withdraw Money");
            System.out.println("4. Transfer Money");
            System.out.println("5. Transaction History");
            System.out.println("6. Change PIN");
            System.out.println("7. Logout");

            String choice = console.readLine(
                "Enter your choice: "
            );

            if (choice == null) {
                return;
            }

            switch (choice.trim()) {

                case "1":
                    BigDecimal balance = dao.getBalance(
                        con, accountNumber
                    );

                    System.out.println(
                        "\nAvailable Balance: Rs. " + balance
                    );
                    break;

                case "2":

    System.out.println("\n===== DEPOSIT MONEY =====");

    String depositLine = console.readLine(
        "Enter deposit amount: "
    );

    if (depositLine == null) {
        return;
    }

    String depositInput = depositLine.trim();

    if (!depositInput.matches("[0-9]{1,10}([.][0-9]{1,2})?")) {
        System.out.println("Invalid amount!");
        break;
    }

    BigDecimal depositAmount = new BigDecimal(depositInput);

    if (depositAmount.compareTo(BigDecimal.ZERO) <= 0) {
        System.out.println("Amount must be greater than zero.");
        break;
    }

    boolean deposited = dao.deposit(
        con, accountNumber, depositAmount
    );

    if (deposited) {

        System.out.println("Amount deposited successfully!");

        BigDecimal updatedBalance = dao.getBalance(
            con, accountNumber
        );

        System.out.println(
            "Updated Balance: Rs. " + updatedBalance
        );

    } else {
        System.out.println("Deposit failed.");
    }

    break;

                case "3":

    System.out.println("\n===== WITHDRAW MONEY =====");

    String withdrawLine = console.readLine(
        "Enter withdrawal amount: "
    );

    if (withdrawLine == null) {
        return;
    }

    String withdrawInput = withdrawLine.trim();

    if (!withdrawInput.matches("[0-9]{1,10}([.][0-9]{1,2})?")) {
        System.out.println("Invalid amount!");
        break;
    }

    BigDecimal withdrawAmount = new BigDecimal(withdrawInput);

    if (withdrawAmount.compareTo(BigDecimal.ZERO) <= 0) {
        System.out.println("Amount must be greater than zero.");
        break;
    }

    boolean withdrawn = dao.withdraw(
        con, accountNumber, withdrawAmount
    );

    if (withdrawn) {

        System.out.println("Amount withdrawn successfully!");

        BigDecimal remainingBalance = dao.getBalance(
            con, accountNumber
        );

        System.out.println(
            "Remaining Balance: Rs. " + remainingBalance
        );

    } else {

        System.out.println(
            "Withdrawal failed. Insufficient balance or account unavailable."
        );
    }

    break;

                case "4":

    System.out.println("\n===== MONEY TRANSFER =====");

    try {

        String receiverLine = console.readLine(
            "Enter receiver account number: "
        );

        if (receiverLine == null) {
            return;
        }

        int receiverAccount = Integer.parseInt(
            receiverLine.trim()
        );

        if (receiverAccount <= 0) {
            System.out.println("Invalid account number.");
            break;
        }

        if (receiverAccount == accountNumber) {
            System.out.println(
                "Cannot transfer to your own account."
            );
            break;
        }

        String transferLine = console.readLine(
            "Enter transfer amount: "
        );

        if (transferLine == null) {
            return;
        }

        String transferInput = transferLine.trim();

        if (!transferInput.matches(
                "[0-9]{1,10}([.][0-9]{1,2})?")) {

            System.out.println("Invalid amount.");
            break;
        }

        BigDecimal transferAmount =
            new BigDecimal(transferInput);

        if (transferAmount.compareTo(BigDecimal.ZERO) <= 0) {

            System.out.println(
                "Amount must be greater than zero."
            );
            break;
        }

        System.out.println("\n===== CONFIRM TRANSFER =====");

        System.out.println(
            "Receiver Account: " + receiverAccount
        );

        System.out.println(
            "Amount: Rs. " + transferAmount
        );

        String confirm = console.readLine(
            "Confirm transfer (yes/no): "
        );

        if (confirm == null || !"yes".equalsIgnoreCase(confirm.trim())) {
            System.out.println("Transfer cancelled.");
            break;
        }

        String result = dao.transferMoney(
            con,
            accountNumber,
            receiverAccount,
            transferAmount
        );

        System.out.println(result);

        BigDecimal currentBalance = dao.getBalance(
            con, accountNumber
        );

        System.out.println(
            "Available Balance: Rs. " + currentBalance
        );

    } catch (NumberFormatException e) {

        System.out.println("Invalid account number.");
    }

    break;

                case "5": {

    System.out.println(
        "\n================ TRANSACTION HISTORY ================="
    );

    System.out.println("Account Number: " + accountNumber);

    List<Transaction> history =
        dao.getTransactionHistory(con, accountNumber);

    if (history.isEmpty()) {

        System.out.println("No transactions found.");

    } else {

        DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

        System.out.printf(
            "%-6s %-16s %14s   %-16s%n",
            "ID", "Type", "Amount (Rs.)", "Date & Time"
        );

        System.out.println("-".repeat(58));

        for (Transaction transaction : history) {

            String formattedDate = transaction.getTransactionDate() != null
                ? transaction.getTransactionDate().format(formatter)
                : "N/A";

            System.out.printf(
                "%-6d %-16s %14.2f   %-16s%n",
                transaction.getTransactionId(),
                transaction.getTransactionType(),
                transaction.getAmount(),
                formattedDate
            );
        }

        System.out.println("-".repeat(58));
    }

    System.out.println(
        "Available Balance: Rs. "
        + dao.getBalance(con, accountNumber)
    );

    System.out.println("=".repeat(58));

    console.readLine("Press Enter to return to dashboard...");

    break;
}
                case "6": {

    System.out.println("\n========= CHANGE PIN =========");

    // Accept current PIN
    char[] currentChars = console.readPassword("Enter current PIN: ");
    if (currentChars == null) {
        return;
    }
    String currentPin = new String(currentChars);

    if (!currentPin.matches("[0-9]{4}")) {
        System.out.println("Invalid PIN format.");
        break;
    }

    // Accept new PIN
    char[] newChars = console.readPassword("Enter new PIN: ");
    if (newChars == null) {
        return;
    }
    String newPin = new String(newChars);

    if (!newPin.matches("[0-9]{4}")) {
        System.out.println(
            "New PIN must contain exactly 4 digits."
        );
        break;
    }

    // Prevent reuse of current PIN
    if (currentPin.equals(newPin)) {
        System.out.println(
            "New PIN must be different from current PIN."
        );
        break;
    }

    // Confirm new PIN
    char[] confirmChars = console.readPassword("Confirm new PIN: ");
    if (confirmChars == null) {
        return;
    }
    String confirmPin = new String(confirmChars);

    if (!newPin.equals(confirmPin)) {
        System.out.println("New PINs do not match.");
        break;
    }

    // Update PIN in MySQL
    boolean changed = dao.changePin(
        con,
        accountNumber,
        currentPin,
        newPin
    );

    if (changed) {

        System.out.println("PIN changed successfully!");
        System.out.println("Please login again using your new PIN.");

        return;

    } else {

        System.out.println(
            "PIN change failed. Check your current PIN."
        );
    }

    break;
}
                case "7":
                    System.out.println("Logged out successfully!");
                    return;

                default:
                    System.out.println("Invalid choice");
            }
        }
    }
}