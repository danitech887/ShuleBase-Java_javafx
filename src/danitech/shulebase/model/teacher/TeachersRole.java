package danitech.shulebase.model.teacher;

/**
 * Mirrors Django {@code teachers.models.TeachersRole} ({@code db_table = "teacher_role"}).
 */
public class TeachersRole {
    public static final String TABLE_NAME = "teacher_role";

    private long id;
    private String registrationNo; // db_column="registration_no"
    private long schoolId;
    private String typeOfTeacher;
    private String grade;
    private String stream;
    private String subject;

    public TeachersRole() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getRegistrationNo() { return registrationNo; }
    public void setRegistrationNo(String registrationNo) { this.registrationNo = registrationNo; }

    public long getSchoolId() { return schoolId; }
    public void setSchoolId(long schoolId) { this.schoolId = schoolId; }

    public String getTypeOfTeacher() { return typeOfTeacher; }
    public void setTypeOfTeacher(String typeOfTeacher) { this.typeOfTeacher = typeOfTeacher; }

    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }

    public String getStream() { return stream; }
    public void setStream(String stream) { this.stream = stream; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
}
