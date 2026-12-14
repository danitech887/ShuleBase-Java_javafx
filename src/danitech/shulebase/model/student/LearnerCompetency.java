package danitech.shulebase.model.student;

import java.time.LocalDateTime;

/**
 * Mirrors Django {@code students.models.LearnerCompetency} ({@code db_table = "learner_competency"}).
 */
public class LearnerCompetency {
    public static final String TABLE_NAME = "learner_competency";

    private long id;
    private long schoolId;
    private String studentId;
    private String grade = "";
    private String stream = "";
    private String subject = "";
    private String term;
    private int year;
    private String competency;
    private int level; // 1..4
    private String comment;
    private Long recordedById;
    private LocalDateTime recordedAt;

    public LearnerCompetency() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getSchoolId() { return schoolId; }
    public void setSchoolId(long schoolId) { this.schoolId = schoolId; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }

    public String getStream() { return stream; }
    public void setStream(String stream) { this.stream = stream; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getTerm() { return term; }
    public void setTerm(String term) { this.term = term; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public String getCompetency() { return competency; }
    public void setCompetency(String competency) { this.competency = competency; }

    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = level; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public Long getRecordedById() { return recordedById; }
    public void setRecordedById(Long recordedById) { this.recordedById = recordedById; }

    public LocalDateTime getRecordedAt() { return recordedAt; }
    public void setRecordedAt(LocalDateTime recordedAt) { this.recordedAt = recordedAt; }
}
