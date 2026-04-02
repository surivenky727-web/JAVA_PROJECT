
import java.sql.*;
import java.util.*;

public class OutpassDAO {

    // kept for legacy use, but dates handled as strings
    public static boolean apply(int studentId,String reason,String start,String end){
        // convert to LocalDate before delegating
        try {
            return applyOutpass(studentId, reason,
                    java.time.LocalDate.parse(start),
                    java.time.LocalDate.parse(end));
        } catch (java.time.format.DateTimeParseException | SQLException e) {
            System.err.println("OutpassDAO.apply error: " + e.getMessage());
            return false;
        }
    }

    // returns all requests (admin use)
    public static List<OutpassRequest> getAllRequests(){

        List<OutpassRequest> list = new ArrayList<>();

        String sql="SELECT * FROM outpass_requests";

        try (Connection con = DatabaseConnection.getConnectionOrThrow();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while(rs.next()){
                java.sql.Date startDate = rs.getDate("start_date");
                java.sql.Date endDate = rs.getDate("end_date");

                list.add(new OutpassRequest(
                        rs.getInt("request_id"),
                        rs.getInt("student_id"),
                        rs.getString("reason"),
                        startDate == null ? null : startDate.toLocalDate(),
                        endDate == null ? null : endDate.toLocalDate(),
                        rs.getString("status")
                ));
            }
        } catch (SQLException e) {
            System.err.println("OutpassDAO.getAllRequests error: " + e.getMessage());
        }

        return list;
    }

    // student-specific insert using LocalDate
    public static boolean applyOutpass(int studentId, String reason, java.time.LocalDate start, java.time.LocalDate end) throws SQLException {
        String sql = "INSERT INTO outpass_requests(student_id,reason,start_date,end_date,status) VALUES(?,?,?,?, 'Pending')";
        try (Connection con = DatabaseConnection.getConnectionOrThrow();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            ps.setString(2, reason);
            ps.setDate(3, java.sql.Date.valueOf(start));
            ps.setDate(4, java.sql.Date.valueOf(end));

            return ps.executeUpdate() > 0;
        }
    }

    // fetch only requests belonging to one student
    public static List<OutpassRequest> getRequestsByStudent(int studentId) throws SQLException {
        List<OutpassRequest> list = new ArrayList<>();
        String sql = "SELECT * FROM outpass_requests WHERE student_id=?";
        try (Connection con = DatabaseConnection.getConnectionOrThrow();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    java.sql.Date startDate = rs.getDate("start_date");
                    java.sql.Date endDate = rs.getDate("end_date");

                    list.add(new OutpassRequest(
                            rs.getInt("request_id"),
                            rs.getInt("student_id"),
                            rs.getString("reason"),
                            startDate == null ? null : startDate.toLocalDate(),
                            endDate == null ? null : endDate.toLocalDate(),
                            rs.getString("status")
                    ));
                }
            }
        }
        return list;
    }

    public static void updateStatus(int id,String status){

        String sql="UPDATE outpass_requests SET status=? WHERE request_id=?";

        try (Connection con = DatabaseConnection.getConnectionOrThrow();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1,status);
            ps.setInt(2,id);

            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("OutpassDAO.updateStatus error: " + e.getMessage());
        }
    }
}