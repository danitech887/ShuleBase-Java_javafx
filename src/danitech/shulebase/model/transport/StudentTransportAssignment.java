package danitech.shulebase.model.transport;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Mirrors Django {@code transport.models.StudentTransportAssignment} ({@code db_table = "transport_student_assignment"}).
 */
public class StudentTransportAssignment {
    public static final String TABLE_NAME = "transport_student_assignment";

    private long id;
    private long schoolId;
    private String studentId; // FK -> student_info.registration_no
    private long routeId;
    private long stopId;
    private String tripType; // two_way | morning_only | evening_only
    private String term;
    private int academicYear;
    private BigDecimal agreedFee = BigDecimal.ZERO;
    private boolean isActive = true;
    private LocalDate assignedDate;

    // Display helpers
    private String studentName;
    private String routeName;
    private String stopName;

    public StudentTransportAssignment() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getSchoolId() { return schoolId; }
    public void setSchoolId(long schoolId) { this.schoolId = schoolId; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public long getRouteId() { return routeId; }
    public void setRouteId(long routeId) { this.routeId = routeId; }

    public long getStopId() { return stopId; }
    public void setStopId(long stopId) { this.stopId = stopId; }

    public String getTripType() { return tripType; }
    public void setTripType(String tripType) { this.tripType = tripType; }

    public String getTerm() { return term; }
    public void setTerm(String term) { this.term = term; }

    public int getAcademicYear() { return academicYear; }
    public void setAcademicYear(int academicYear) { this.academicYear = academicYear; }

    public BigDecimal getAgreedFee() { return agreedFee; }
    public void setAgreedFee(BigDecimal agreedFee) { this.agreedFee = agreedFee; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public LocalDate getAssignedDate() { return assignedDate; }
    public void setAssignedDate(LocalDate assignedDate) { this.assignedDate = assignedDate; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getRouteName() { return routeName; }
    public void setRouteName(String routeName) { this.routeName = routeName; }

    public String getStopName() { return stopName; }
    public void setStopName(String stopName) { this.stopName = stopName; }
}
