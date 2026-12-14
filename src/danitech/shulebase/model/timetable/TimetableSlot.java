package danitech.shulebase.model.timetable;

import java.time.LocalTime;

/**
 * Mirrors Django {@code timetable.models.TimetableSlot} ({@code db_table = "timetable_slots"}).
 */
public class TimetableSlot {
    public static final String TABLE_NAME = "timetable_slots";

    private long id;
    private long schoolId;
    private String grade;
    private String stream;
    private int slotNumber;
    private String label;
    private LocalTime startTime;
    private LocalTime endTime;
    private String slotType = "lesson"; // lesson | break | lunch | assembly | other
    private boolean isActive = true;

    public TimetableSlot() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getSchoolId() { return schoolId; }
    public void setSchoolId(long schoolId) { this.schoolId = schoolId; }

    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }

    public String getStream() { return stream; }
    public void setStream(String stream) { this.stream = stream; }

    public int getSlotNumber() { return slotNumber; }
    public void setSlotNumber(int slotNumber) { this.slotNumber = slotNumber; }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }

    public LocalTime getStartTime() { return startTime; }
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }

    public LocalTime getEndTime() { return endTime; }
    public void setEndTime(LocalTime endTime) { this.endTime = endTime; }

    public String getSlotType() { return slotType; }
    public void setSlotType(String slotType) { this.slotType = slotType; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    @Override
    public String toString() {
        return label + " (" + startTime + " - " + endTime + ")";
    }
}
