package danitech.shulebase.model.student;

import java.time.LocalDateTime;

/**
 * Mirrors Django {@code students.models.SubStrand} ({@code db_table = "sub_strand"}).
 */
public class SubStrand {
    public static final String TABLE_NAME = "sub_strand";

    private long id;
    private long strandId;
    private String name;
    private String description;
    private Long createdById;
    private LocalDateTime createdAt;

    public SubStrand() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getStrandId() { return strandId; }
    public void setStrandId(long strandId) { this.strandId = strandId; }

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
