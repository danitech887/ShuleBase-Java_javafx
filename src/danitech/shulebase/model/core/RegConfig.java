package danitech.shulebase.model.core;

/**
 * Mirrors Django {@code core.models.RegConfig} ({@code db_table = "reg_config"}).
 */
public class RegConfig {
    public static final String TABLE_NAME = "reg_config";

    private long id;
    private long schoolId;
    private String targetType; // "student" | "teacher"
    private String regFormat;

    public RegConfig() {}

    public RegConfig(long id, long schoolId, String targetType, String regFormat) {
        this.id = id;
        this.schoolId = schoolId;
        this.targetType = targetType;
        this.regFormat = regFormat;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getSchoolId() { return schoolId; }
    public void setSchoolId(long schoolId) { this.schoolId = schoolId; }

    public String getTargetType() { return targetType; }
    public void setTargetType(String targetType) { this.targetType = targetType; }

    public String getRegFormat() { return regFormat; }
    public void setRegFormat(String regFormat) { this.regFormat = regFormat; }
}
