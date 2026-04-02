import java.sql.*;

public class AdminDAO {

    /**
     * Simple authentication for an admin user.  If the credentials match a hard-coded
     * pair ("admin"/"admin") we return a positive id.  In a real application this
     * would look up a database table.
     */
    public static int authenticate(String username, String password) throws SQLException {
        // stubbed implementation
        if ("admin".equals(username) && "admin".equals(password)) {
            return 1; // pretend admin id
        }
        return -1;
    }
}
