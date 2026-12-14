package danitech.shulebase.model.teacher;

/**
 * Mirrors Django {@code teachers.models.TeachingTarget} ({@code db_table = "teaching_targets"}).
 */
public class TeachingTarget {
    public static final String TABLE_NAME = "teaching_targets";

    private long id;
    private long schoolId;
    private String teacherId; // FK column: teacher_id
    private String grade;
    private String stream;
    private String subject;
    private int totalTopics;
    private String term = "Term 1";
    private int year;

    public TeachingTarget() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getSchoolId() { return schoolId; }
    public void setSchoolId(long schoolId) { this.schoolId = schoolId; }

    public String getTeacherId() { return teacherId; }
    public void setTeacherId(String teacherId) { this.teacherId = teacherId; }

    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }

    public String getStream() { return stream; }
    public void setStream(String stream) { this.stream = stream; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public int getTotalTopics() { return totalTopics; }
    public void setTotalTopics(int totalTopics) { this.totalTopics = totalTopics; }

    public String getTerm() { return term; }
    public void setTerm(String term) { this.term = term; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
}
