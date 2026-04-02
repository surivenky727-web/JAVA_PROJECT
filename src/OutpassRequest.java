import java.time.LocalDate;

public class OutpassRequest {
    private final int requestId;
    private final int studentId;
    private final String reason;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private String status;
    private String studentName; // optional, set by DAO when joined

    public OutpassRequest(int requestId, int studentId, String reason,
                          LocalDate startDate, LocalDate endDate, String status) {
        this.requestId = requestId;
        this.studentId = studentId;
        this.reason = reason;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = status;
    }

    // getters and setters
    public int getRequestId() { return requestId; }
    public int getStudentId() { return studentId; }
    public String getReason() { return reason; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
}