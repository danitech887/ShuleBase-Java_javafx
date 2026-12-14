package danitech.shulebase.model.student;

import java.math.BigDecimal;

/**
 * Mirrors Django {@code students.models.FeeActivity} ({@code db_table = "fee_activities"}).
 */
public class FeeActivity {
    public static final String TABLE_NAME = "fee_activities";

    private long id;
    private long schoolId;
    private String grade;
    private String activityName;
    private BigDecimal amount = BigDecimal.ZERO;

    public FeeActivity() {}

    public FeeActivity(long id, long schoolId, String grade, String activityName, BigDecimal amount) {
        this.id = id;
        this.schoolId = schoolId;
        this.grade = grade;
        this.activityName = activityName;
        this.amount = amount != null ? amount : BigDecimal.ZERO;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getSchoolId() { return schoolId; }
    public void setSchoolId(long schoolId) { this.schoolId = schoolId; }

    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }

    public String getActivityName() { return activityName; }
    public void setActivityName(String activityName) { this.activityName = activityName; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
}
