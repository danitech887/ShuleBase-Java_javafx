package danitech.shulebase.model.student;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Mirrors Django {@code students.models.LeaveManagement} ({@code db_table = "student_leave"}).
 */
public class LeaveManagement {
    public static final String TABLE_NAME = "student_leave";

    private long id;
    private String studentId; // FK -> student_info.registration_no
    private long schoolId;
    private String target;
    private String reason;
    private String otherReason;
    private String term;
    private String status;
    private long phone;
    private LocalDate dateOfLeave;
    private LocalDate returnDate;
    private Integer year;
    private LocalTime time;

    public LeaveManagement() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public long getSchoolId() { return schoolId; }
    public void setSchoolId(long schoolId) { this.schoolId = schoolId; }

    public String getTarget() { return target; }
    public void setTarget(String target) { this.target = target; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getOtherReason() { return otherReason; }
    public void setOtherReason(String otherReason) { this.otherReason = otherReason; }

    public String getTerm() { return term; }
    public void setTerm(String term) { this.term = term; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public long getPhone() { return phone; }
    public void setPhone(long phone) { this.phone = phone; }

    public LocalDate getDateOfLeave() { return dateOfLeave; }
    public void setDateOfLeave(LocalDate dateOfLeave) { this.dateOfLeave = dateOfLeave; }

    public LocalDate getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }

    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }

    public LocalTime getTime() { return time; }
    public void setTime(LocalTime time) { this.time = time; }
}
