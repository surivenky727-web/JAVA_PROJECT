import java.sql.*;

public class StudentDAO {

    public static int authenticate(String email, String password) throws SQLException {
        String sql = "SELECT student_id FROM students WHERE email=? AND password=?";
        try (Connection conn = DatabaseConnection.getConnectionOrThrow();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, email);
            pst.setString(2, password);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("student_id");
                }
            }
        }
        return -1;
    }

    public static int registerStudent(String name, String email, String password) throws SQLException {
        // check existing
        String checkSql = "SELECT student_id FROM students WHERE email=?";
        try (Connection conn = DatabaseConnection.getConnectionOrThrow();
             PreparedStatement ch = conn.prepareStatement(checkSql)) {

            ch.setString(1, email);
            try (ResultSet rs = ch.executeQuery()) {
                if (rs.next()) {
                    return -1; // email already exists
                }
            }
        }

        String insertSql = "INSERT INTO students(name,email,password) VALUES(?,?,?)";
        try (Connection conn = DatabaseConnection.getConnectionOrThrow();
             PreparedStatement pst = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {

            pst.setString(1, name);
            pst.setString(2, email);
            pst.setString(3, password);
            int affected = pst.executeUpdate();
            if (affected == 0) {
                return -1;
            }
            try (ResultSet keys = pst.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return -1;
    }
    
    // helper to fetch name by id
    public static String getStudentName(int studentId) throws SQLException {
        String sql = "SELECT name FROM students WHERE student_id=?";
        try (Connection conn = DatabaseConnection.getConnectionOrThrow();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, studentId);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("name");
                }
            }
        }
        return null;
    }
}
