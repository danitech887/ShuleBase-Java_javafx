package danitech.shulebase.model.core;

import java.time.LocalDateTime;

/**
 * Mirrors Django {@code core.models.Announcement} ({@code db_table = "announcements"}).
 */
public class Announcement {
    public static final String TABLE_NAME = "announcements";

    private long id;
    private long schoolId;
    private Long createdById;
    private String title;
    private String content;
    private String targetAudience = "All";
    private LocalDateTime createdAt;

    public Announcement() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getSchoolId() { return schoolId; }
    public void setSchoolId(long schoolId) { this.schoolId = schoolId; }

    public Long getCreatedById() { return createdById; }
    public void setCreatedById(Long createdById) { this.createdById = createdById; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getTargetAudience() { return targetAudience; }
    public void setTargetAudience(String targetAudience) { this.targetAudience = targetAudience; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
