package danitech.shulebase.model.transport;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Mirrors Django {@code transport.models.TransportBoardingLog} ({@code db_table = "transport_borading_logs"}).
 */
public class TransportBoardingLog {
    public static final String TABLE_NAME = "transport_borading_logs";

    private long id;
    private long schoolId;
    private LocalDate date;
    private String session; // morning | evening
    private long routeId;
    private String studentId;
    private String status; // boarded | dropped | absent | on_leave
    private Long loggedById;
    private LocalDateTime loggedAt;
    private String remarks = "";

    private String routeName;
    private String studentName;

    public TransportBoardingLog() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getSchoolId() { return schoolId; }
    public void setSchoolId(long schoolId) { this.schoolId = schoolId; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public String getSession() { return session; }
    public void setSession(String session) { this.session = session; }

    public long getRouteId() { return routeId; }
    public void setRouteId(long routeId) { this.routeId = routeId; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Long getLoggedById() { return loggedById; }
    public void setLoggedById(Long loggedById) { this.loggedById = loggedById; }

    public LocalDateTime getLoggedAt() { return loggedAt; }
    public void setLoggedAt(LocalDateTime loggedAt) { this.loggedAt = loggedAt; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public String getRouteName() { return routeName; }
    public void setRouteName(String routeName) { this.routeName = routeName; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
}
