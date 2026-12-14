package danitech.shulebase.model.student;

import java.time.LocalDateTime;

/**
 * Mirrors Django {@code students.models.Strand} ({@code db_table = "strand"}).
 */
public class Strand {
    public static final String TABLE_NAME = "strand";

    private long id;
    private long schoolId;
    private String grade = "";
    private String stream = "";
    private String subject = "";
    private String name;
    private String description;
    private Long createdById;
    private LocalDateTime createdAt;

    public Strand() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getSchoolId() { return schoolId; }
    public void setSchoolId(long schoolId) { this.schoolId = schoolId; }

    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }

    public String getStream() { return stream; }
    public void setStream(String stream) { this.stream = stream; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Long getCreatedById() { return createdById; }
    public void setCreatedById(Long createdById) { this.createdById = createdById; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return name;
    }
}
