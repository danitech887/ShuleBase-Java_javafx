package danitech.shulebase.model.timetable;

/**
 * Mirrors Django {@code timetable.models.LearnigAreaLessonConfig} ({@code db_table = "learning_area_lesson_configs"}).
 */
public class LearnigAreaLessonConfig {
    public static final String TABLE_NAME = "learning_area_lesson_configs";

    private long id;
    private long schoolId;
    private long learningAreaId;
    private int lessonsPerWeek;
    private boolean allowDoubleLesson;

    // Joined display helpers
    private String learningAreaName;
    private String gradeLevel;
    private String category;

    public LearnigAreaLessonConfig() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getSchoolId() { return schoolId; }
    public void setSchoolId(long schoolId) { this.schoolId = schoolId; }

    public long getLearningAreaId() { return learningAreaId; }
    public void setLearningAreaId(long learningAreaId) { this.learningAreaId = learningAreaId; }

    public int getLessonsPerWeek() { return lessonsPerWeek; }
    public void setLessonsPerWeek(int lessonsPerWeek) { this.lessonsPerWeek = lessonsPerWeek; }

    public boolean isAllowDoubleLesson() { return allowDoubleLesson; }
    public void setAllowDoubleLesson(boolean allowDoubleLesson) { this.allowDoubleLesson = allowDoubleLesson; }

    public String getLearningAreaName() { return learningAreaName; }
    public void setLearningAreaName(String learningAreaName) { this.learningAreaName = learningAreaName; }

    public String getGradeLevel() { return gradeLevel; }
    public void setGradeLevel(String gradeLevel) { this.gradeLevel = gradeLevel; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
}
