package atm.database;
import java.io.Console;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import atm.dao.AccountDAO;

public class DatabaseConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/atm_project";

    private static final String USER = "atm_user";

    public static Connection getConnection()
        throws SQLException {

    String password = System.getenv("ATM_DB_PASSWORD");

    if (password == null || password.isBlank()) {
        throw new SQLException(
            "Database password is not configured."
        );
    }

    return getConnection(password);
}
    public static void main(String[] args) {

        Console console = System.console();

        if (console == null) {
            System.out.println("Run this program from the terminal.");
            return;
        }

        String password = new String(
                console.readPassword("Enter MySQL password: ")
        );

        try (Connection con = getConnection(password)) {

    System.out.println("Database connected successfully!");

    AccountDAO dao = new AccountDAO();

    dao.displayAccounts(con);

} catch (SQLException e) {
    System.out.println(e.getMessage());
}
    }

    public static Connection getConnection(String password)
        throws SQLException {

    return DriverManager.getConnection(URL, USER, password);
}
}