package danitech.shulebase.model.teacher;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Mirrors Django {@code teachers.models.TeacherAttendance} ({@code db_table = "teacher_attendance"}).
 */
public class TeacherAttendance {
    public static final String TABLE_NAME = "teacher_attendance";

    private long id;
    private String registrationNo; // db_column="registration_no"
    private long schoolId;
    private LocalDate dateOfAttendance;
    private String term;
    private Integer year;
    private String status;
    private LocalTime timeIn;

    public TeacherAttendance() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getRegistrationNo() { return registrationNo; }
    public void setRegistrationNo(String registrationNo) { this.registrationNo = registrationNo; }

    public long getSchoolId() { return schoolId; }
    public void setSchoolId(long schoolId) { this.schoolId = schoolId; }

    public LocalDate getDateOfAttendance() { return dateOfAttendance; }
    public void setDateOfAttendance(LocalDate dateOfAttendance) { this.dateOfAttendance = dateOfAttendance; }

    public String getTerm() { return term; }
    public void setTerm(String term) { this.term = term; }

    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalTime getTimeIn() { return timeIn; }
    public void setTimeIn(LocalTime timeIn) { this.timeIn = timeIn; }
}
