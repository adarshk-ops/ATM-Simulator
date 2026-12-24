package atm.console;
import java.io.Console;
import java.math.BigDecimal;
import java.security.GeneralSecurityException;
import java.sql.*;

import atm.dao.AccountDAO;

public class Registration {

    public static void registerAccount(Connection con,
                                       Console console)
            throws SQLException, GeneralSecurityException {

        System.out.println("\n===== CREATE NEW ACCOUNT =====");

        String nameLine = console.readLine("Enter your name: ");
        if (nameLine == null) {
            return;
        }
        String name = nameLine.trim();

        if (name.isEmpty() || name.length() > 100) {
            System.out.println("Invalid name");
            return;
        }

        char[] pinChars = console.readPassword("Enter 4-digit PIN: ");
        if (pinChars == null) {
            return;
        }
        String pin = new String(pinChars);

        if (!pin.matches("[0-9]{4}")) {
            System.out.println("PIN must contain 4 digits");
            return;
        }

        char[] confirmChars = console.readPassword("Confirm PIN: ");
        if (confirmChars == null) {
            return;
        }
        String confirmPin = new String(confirmChars);

        if (!pin.equals(confirmPin)) {
            System.out.println("PINs do not match");
            return;
        }

        String inputLine = console.readLine(
            "Enter initial deposit: "
        );
        if (inputLine == null) {
            return;
        }
        String input = inputLine.trim();

        if (!input.matches("[0-9]{1,10}([.][0-9]{1,2})?")) {
            System.out.println("Invalid deposit amount");
            return;
        }

        BigDecimal balance = new BigDecimal(input);

        AccountDAO dao = new AccountDAO();

        con.setAutoCommit(false);

        try {
            int accountNumber = dao.createAccount(
                con, name, pin, balance
            );

            if (balance.compareTo(BigDecimal.ZERO) > 0) {
                dao.recordTransaction(
                    con,
                    accountNumber,
                    "DEPOSIT",
                    balance
                );
            }

            con.commit();

            System.out.println("\nAccount created successfully!");
            System.out.println("Account Number: " + accountNumber);
            System.out.println("Account Holder: " + name);
            System.out.println("Balance: " + balance);

        } catch (SQLException | GeneralSecurityException
                 | RuntimeException e) {

            con.rollback();
            System.out.println("Account creation failed.");
            throw e;

        } finally {
            con.setAutoCommit(true);
        }
    }
}