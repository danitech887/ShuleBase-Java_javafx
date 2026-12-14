package danitech.shulebase.model.student;

/**
 * Mirrors Django {@code students.models.GradeStreamConfig} ({@code db_table = "grade_stream_config"}).
 */
public class GradeStreamConfig {
    public static final String TABLE_NAME = "grade_stream_config";

    private long id;
    private long schoolId;
    private String grade;
    private String stream;

    public GradeStreamConfig() {}

    public GradeStreamConfig(long id, long schoolId, String grade, String stream) {
        this.id = id;
        this.schoolId = schoolId;
        this.grade = grade;
        this.stream = stream;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getSchoolId() { return schoolId; }
    public void setSchoolId(long schoolId) { this.schoolId = schoolId; }

    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }

    public String getStream() { return stream; }
    public void setStream(String stream) { this.stream = stream; }
}
