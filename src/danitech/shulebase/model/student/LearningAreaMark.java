package danitech.shulebase.model.student;

import java.time.LocalDateTime;

/**
 * Mirrors Django {@code students.models.LearningAreaMark} ({@code db_table = "learning_area_marks"}).
 */
public class LearningAreaMark {
    public static final String TABLE_NAME = "learning_area_marks";

    private long id;
    private long schoolId;
    private String studentId;
    private long learningAreaId;
    private String grade;
    private String stream;
    private String term;
    private int year;
    private String examType; // Opener | Mid Term | End Term
    private double marks;
    private String remark;
    private Long recordedById;
    private LocalDateTime recordedAt;

    public LearningAreaMark() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getSchoolId() { return schoolId; }
    public void setSchoolId(long schoolId) { this.schoolId = schoolId; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public long getLearningAreaId() { return learningAreaId; }
    public void setLearningAreaId(long learningAreaId) { this.learningAreaId = learningAreaId; }

    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }

    public String getStream() { return stream; }
    public void setStream(String stream) { this.stream = stream; }

    public String getTerm() { return term; }
    public void setTerm(String term) { this.term = term; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public String getExamType() { return examType; }
    public void setExamType(String examType) { this.examType = examType; }

    public double getMarks() { return marks; }
    public void setMarks(double marks) { this.marks = marks; }

    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }

    public Long getRecordedById() { return recordedById; }
    public void setRecordedById(Long recordedById) { this.recordedById = recordedById; }

    public LocalDateTime getRecordedAt() { return recordedAt; }
    public void setRecordedAt(LocalDateTime recordedAt) { this.recordedAt = recordedAt; }
}
