package danitech.shulebase.model.core;

/**
 * Mirrors Django {@code core.models.LearningArea} ({@code db_table = "learning_areas"}).
 */
public class LearningArea {
    public static final String TABLE_NAME = "learning_areas";

    private long id;
    private String name;
    private String gradeLevel;
    private long schoolId;
    private String category;

    public LearningArea() {}

    public LearningArea(long id, String name, String gradeLevel, long schoolId, String category) {
        this.id = id;
        this.name = name;
        this.gradeLevel = gradeLevel;
        this.schoolId = schoolId;
        this.category = category;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getGradeLevel() { return gradeLevel; }
    public void setGradeLevel(String gradeLevel) { this.gradeLevel = gradeLevel; }

    public long getSchoolId() { return schoolId; }
    public void setSchoolId(long schoolId) { this.schoolId = schoolId; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    @Override
    public String toString() {
        return name + " (" + gradeLevel + ")";
    }
}
