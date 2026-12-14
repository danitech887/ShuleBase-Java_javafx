package danitech.shulebase.model.student;

/**
 * Mirrors Django {@code students.models.ReportCardComment} ({@code db_table = "report_card_comment"}).
 */
public class ReportCardComment {
    public static final String TABLE_NAME = "report_card_comment";

    private long id;
    private long schoolId;
    private String studentId;
    private String term;
    private int year;
    private String classTeacherComment;
    private String headteacherComment;

    public ReportCardComment() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getSchoolId() { return schoolId; }
    public void setSchoolId(long schoolId) { this.schoolId = schoolId; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getTerm() { return term; }
    public void setTerm(String term) { this.term = term; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public String getClassTeacherComment() { return classTeacherComment; }
    public void setClassTeacherComment(String classTeacherComment) { this.classTeacherComment = classTeacherComment; }

    public String getHeadteacherComment() { return headteacherComment; }
    public void setHeadteacherComment(String headteacherComment) { this.headteacherComment = headteacherComment; }
}
