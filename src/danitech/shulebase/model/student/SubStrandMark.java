package danitech.shulebase.model.student;

import java.time.LocalDateTime;

/**
 * Mirrors Django {@code students.models.SubStrandMark} ({@code db_table = "sub_strand_marks"}).
 */
public class SubStrandMark {
    public static final String TABLE_NAME = "sub_strand_marks";

    private long id;
    private String studentId; // FK -> student_info.registration_no
    private long subStrandId;
    private String term;
    private int year;
    private double rawScore;
    private double score;
    private String remark = "Good";
    private int level = 1; // 1=BE, 2=AE, 3=ME, 4=EE
    private String assessementType = "SBA-Written"; // matches Django column spelling
    private Long recordedById;
    private LocalDateTime dateRecorded;

    public SubStrandMark() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public long getSubStrandId() { return subStrandId; }
    public void setSubStrandId(long subStrandId) { this.subStrandId = subStrandId; }

    public String getTerm() { return term; }
    public void setTerm(String term) { this.term = term; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public double getRawScore() { return rawScore; }
    public void setRawScore(double rawScore) { this.rawScore = rawScore; }

    public double getScore() { return score; }
    public void setScore(double score) { this.score = score; }

    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }

    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = level; }

    public String getAssessementType() { return assessementType; }
    public void setAssessementType(String assessementType) { this.assessementType = assessementType; }

    public Long getRecordedById() { return recordedById; }
    public void setRecordedById(Long recordedById) { this.recordedById = recordedById; }

    public LocalDateTime getDateRecorded() { return dateRecorded; }
    public void setDateRecorded(LocalDateTime dateRecorded) { this.dateRecorded = dateRecorded; }

    public static String levelToRubricCode(int level) {
        return switch (level) {
            case 4 -> "EE";
            case 3 -> "ME";
            case 2 -> "AE";
            default -> "BE";
        };
    }

    public static int rubricCodeToLevel(String code) {
        if (code == null) return 1;
        return switch (code.trim().toUpperCase()) {
            case "EE" -> 4;
            case "ME" -> 3;
            case "AE" -> 2;
            default -> 1;
        };
    }
}
