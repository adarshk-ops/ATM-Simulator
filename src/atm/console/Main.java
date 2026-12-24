package atm.console;
import java.io.Console;
import java.security.GeneralSecurityException;
import java.sql.Connection;
import java.sql.SQLException;

import atm.database.DatabaseConnection;

public class Main {

    public static void main(String[] args) {

        Console console = System.console();

        if (console == null) {
            System.out.println("Please run the program from the terminal.");
            return;
        }

        // MySQL database password
        String password = new String(
            console.readPassword("Enter MySQL password: ")
        );

        // Establish database connection
        try (Connection con = DatabaseConnection.getConnection(password)) {

            System.out.println("Database connected successfully!");

            // Main menu
            while (true) {

                System.out.println("\n================================");
                System.out.println("         ATM SIMULATOR");
                System.out.println("================================");
                System.out.println("1. Create New Account");
                System.out.println("2. Login");
                System.out.println("3. Exit");
                System.out.println("================================");

                String choice = console.readLine("Enter your choice: ");

                if (choice == null) {
                    return;
                }

                switch (choice.trim()) {

                    // Account registration
                    case "1":
                        Registration.registerAccount(con, console);
                        break;

                    // Account login
                    case "2":
                        int accountNumber = Login.loginAccount(
                            con, console
                        );

                        // Open dashboard after successful login
                        if (accountNumber != -1) {
                            Dashboard.showDashboard(
                                con, console, accountNumber
                            );
                        }

                        break;

                    // Exit application
                    case "3":
                        System.out.println(
                            "Thank you for using ATM!"
                        );
                        System.out.println("Have a nice day!");
                        return;

                    // Invalid menu choice
                    default:
                        System.out.println(
                            "Invalid choice. Please try again."
                        );
                }
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());

        } catch (GeneralSecurityException e) {
            System.out.println("Security error: " + e.getMessage());
        }
    }
}