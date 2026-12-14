package danitech.shulebase.model.teacher;

import java.time.LocalDate;

/**
 * Mirrors Django {@code teachers.models.TeacherLeave} ({@code db_table = "teacher_leave"}).
 */
public class TeacherLeave {
    public static final String TABLE_NAME = "teacher_leave";

    private long id;
    private long schoolId;
    private String teacherId; // FK -> teacher_info.registration_no (column: teacher_id)
    private String leaveType = "Annual";
    private String reason = "";
    private LocalDate startDate;
    private LocalDate endDate;
    private int duration;
    private String status = "Pending";
    private LocalDate appliedOn;
    private String adminNote = "";
    private String reviewedBy = "";
    private LocalDate reviewedOn;

    public TeacherLeave() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getSchoolId() { return schoolId; }
    public void setSchoolId(long schoolId) { this.schoolId = schoolId; }

    public String getTeacherId() { return teacherId; }
    public void setTeacherId(String teacherId) { this.teacherId = teacherId; }

    public String getLeaveType() { return leaveType; }
    public void setLeaveType(String leaveType) { this.leaveType = leaveType; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public int getDuration() { return duration; }
    public void setDuration(int duration) { this.duration = duration; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDate getAppliedOn() { return appliedOn; }
    public void setAppliedOn(LocalDate appliedOn) { this.appliedOn = appliedOn; }

    public String getAdminNote() { return adminNote; }
    public void setAdminNote(String adminNote) { this.adminNote = adminNote; }

    public String getReviewedBy() { return reviewedBy; }
    public void setReviewedBy(String reviewedBy) { this.reviewedBy = reviewedBy; }

    public LocalDate getReviewedOn() { return reviewedOn; }
    public void setReviewedOn(LocalDate reviewedOn) { this.reviewedOn = reviewedOn; }
}
