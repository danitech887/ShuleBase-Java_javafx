package danitech.shulebase.model.student;

import java.math.BigDecimal;

/**
 * Mirrors Django {@code students.models.GradeFeeConfig} ({@code db_table = "grade_fee_config"}).
 */
public class GradeFeeConfig {
    public static final String TABLE_NAME = "grade_fee_config";

    private long id;
    private long schoolId;
    private String grade;
    private BigDecimal expectedFee = BigDecimal.ZERO;
    private String term = "Term 1";

    public GradeFeeConfig() {}

    public GradeFeeConfig(long id, long schoolId, String grade, BigDecimal expectedFee, String term) {
        this.id = id;
        this.schoolId = schoolId;
        this.grade = grade;
        this.expectedFee = expectedFee != null ? expectedFee : BigDecimal.ZERO;
        this.term = term != null ? term : "Term 1";
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getSchoolId() { return schoolId; }
    public void setSchoolId(long schoolId) { this.schoolId = schoolId; }

    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }

    public BigDecimal getExpectedFee() { return expectedFee; }
    public void setExpectedFee(BigDecimal expectedFee) { this.expectedFee = expectedFee; }

    public String getTerm() { return term; }
    public void setTerm(String term) { this.term = term; }
}
