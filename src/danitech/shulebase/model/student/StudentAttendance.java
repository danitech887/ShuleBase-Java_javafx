package danitech.shulebase.model.student;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Mirrors Django {@code students.models.StudentAttendance} ({@code db_table = "student_attendance"}).
 */
public class StudentAttendance {
    public static final String TABLE_NAME = "student_attendance";

    private int id;
    private long schoolId;
    private String registrationNoId; // FK column: registration_no_id
    private LocalDate dateOfAttendance;
    private String term;
    private LocalTime time;
    private Integer year;
    private String status;

    public StudentAttendance() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public long getSchoolId() { return schoolId; }
    public void setSchoolId(long schoolId) { this.schoolId = schoolId; }

    public String getRegistrationNoId() { return registrationNoId; }
    public void setRegistrationNoId(String registrationNoId) { this.registrationNoId = registrationNoId; }

    public LocalDate getDateOfAttendance() { return dateOfAttendance; }
    public void setDateOfAttendance(LocalDate dateOfAttendance) { this.dateOfAttendance = dateOfAttendance; }

    public String getTerm() { return term; }
    public void setTerm(String term) { this.term = term; }

    public LocalTime getTime() { return time; }
    public void setTime(LocalTime time) { this.time = time; }

    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
