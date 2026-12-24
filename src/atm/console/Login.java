package atm.console;
import java.io.Console;
import java.security.GeneralSecurityException;
import java.sql.*;

import atm.dao.AccountDAO;

public class Login {

    public static int loginAccount(Connection con,
                                   Console console)
            throws SQLException, GeneralSecurityException {

        AccountDAO dao = new AccountDAO();

        int attempts = 0;

        System.out.println("\n===== ACCOUNT LOGIN =====");

        while (attempts < 3) {

            try {
                String accountLine = console.readLine("Enter Account Number: ");
                if (accountLine == null) {
                    return -1;
                }
                int accountNumber = Integer.parseInt(accountLine.trim());

                char[] pinChars = console.readPassword("Enter PIN: ");
                if (pinChars == null) {
                    return -1;
                }
                String pin = new String(pinChars);

                if (dao.authenticate(con, accountNumber, pin)) {

                    System.out.println("Login successful!");

                    return accountNumber;
                }

                attempts++;

                System.out.println(
                    "Invalid account number or PIN"
                );

            } catch (NumberFormatException e) {

                attempts++;

                System.out.println("Invalid account number");
            }

            if (attempts < 3) {
                System.out.println(
                    "Attempts remaining: " + (3 - attempts)
                );
            }
        }

        System.out.println("Too many failed attempts.");
        return -1;
    }
}