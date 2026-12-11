import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    // Change these to match your MySQL setup
    private static final String URL = "jdbc:mysql://localhost:3306/hostel_hub";
    private static final String USER = "root";
    private static final String PASSWORD = "your_password";

    public static Connection getConnection() throws SQLException {
        // Environment variables (if set) override the values above
        String url = System.getenv().getOrDefault("HOSTEL_DB_URL", URL);
        String user = System.getenv().getOrDefault("HOSTEL_DB_USER", USER);
        String pass = System.getenv().getOrDefault("HOSTEL_DB_PASSWORD", PASSWORD);
        return DriverManager.getConnection(url, user, pass);
    }
}
