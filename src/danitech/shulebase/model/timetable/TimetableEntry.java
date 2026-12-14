package danitech.shulebase.model.timetable;

/**
 * Mirrors Django {@code timetable.models.TimetableEntry} ({@code db_table = "timetable_entries"}).
 */
public class TimetableEntry {
    public static final String TABLE_NAME = "timetable_entries";

    private long id;
    private long schoolId;
    private String term;
    private int year;
    private String grade;
    private String stream;
    private String dayOfWeek;
    private long slotId;
    private long learningAreaId;
    private String teacherId; // FK -> teacher_info.registration_no
    private boolean isPublished;

    // Joined display fields
    private String slotLabel;
    private String timeRange;
    private String learningAreaName;
    private String teacherName;

    public TimetableEntry() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getSchoolId() { return schoolId; }
    public void setSchoolId(long schoolId) { this.schoolId = schoolId; }

    public String getTerm() { return term; }
    public void setTerm(String term) { this.term = term; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }

    public String getStream() { return stream; }
    public void setStream(String stream) { this.stream = stream; }

    public String getDayOfWeek() { return dayOfWeek; }
    public void setDayOfWeek(String dayOfWeek) { this.dayOfWeek = dayOfWeek; }

    public long getSlotId() { return slotId; }
    public void setSlotId(long slotId) { this.slotId = slotId; }

    public long getLearningAreaId() { return learningAreaId; }
    public void setLearningAreaId(long learningAreaId) { this.learningAreaId = learningAreaId; }

    public String getTeacherId() { return teacherId; }
    public void setTeacherId(String teacherId) { this.teacherId = teacherId; }

    public boolean isPublished() { return isPublished; }
    public void setPublished(boolean published) { isPublished = published; }

    public String getSlotLabel() { return slotLabel; }
    public void setSlotLabel(String slotLabel) { this.slotLabel = slotLabel; }

    public String getTimeRange() { return timeRange; }
    public void setTimeRange(String timeRange) { this.timeRange = timeRange; }

    public String getLearningAreaName() { return learningAreaName; }
    public void setLearningAreaName(String learningAreaName) { this.learningAreaName = learningAreaName; }

    public String getTeacherName() { return teacherName; }
    public void setTeacherName(String teacherName) { this.teacherName = teacherName; }
}
