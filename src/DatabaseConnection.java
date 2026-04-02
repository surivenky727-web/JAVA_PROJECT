import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

@SuppressWarnings({"all"})
public class DatabaseConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/outpass_db"
                    + "?useSSL=false"
                    + "&serverTimezone=UTC"
                    + "&allowPublicKeyRetrieval=true";
    private static final String USER = "root";          // change if needed
    private static final String PASSWORD = "Surendra@7"; // change if needed

    public static Connection getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            String msg = "MySQL JDBC driver not found. Ensure the connector JAR is on the classpath.";
            System.err.println(msg);
            javax.swing.SwingUtilities.invokeLater(() ->
                    javax.swing.JOptionPane.showMessageDialog(null, msg, "Database Error", javax.swing.JOptionPane.ERROR_MESSAGE));
        } catch (SQLException e) {
            String msg = "Unable to connect to database: " + e.getMessage();
            System.err.println(msg);
            javax.swing.SwingUtilities.invokeLater(() ->
                    javax.swing.JOptionPane.showMessageDialog(null, msg, "Database Error", javax.swing.JOptionPane.ERROR_MESSAGE));
        }
        return null;
    }

    public static Connection getConnectionOrThrow() throws SQLException {
        Connection conn = getConnection();
        if (conn == null) {
            throw new SQLException("Unable to connect to database");
        }
        return conn;
    }

    // manual connection test
    public static void main(String[] args) {
        Connection conn = getConnection();
        if (conn == null) {
            System.out.println("Failed to obtain connection (null)");
        } else {
            try {
                System.out.println(conn.isClosed() ? "Connection closed" : "Connection is open: " + conn);
                conn.close();
            } catch (SQLException e) {
                System.out.println("Error checking connection: " + e.getMessage());
            }
        }
    }
}