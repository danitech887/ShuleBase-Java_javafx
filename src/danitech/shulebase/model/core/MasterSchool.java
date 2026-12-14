package danitech.shulebase.model.core;

import java.time.LocalDateTime;

/**
 * Mirrors Django {@code core.models.MasterSchool} ({@code db_table = "school_info"}).
 */
public class MasterSchool {
    public static final String TABLE_NAME = "school_info";

    private long id;
    private String schoolName;
    private String poBox;
    private String address;
    private String contact;
    private String emailAddress;
    private String logoPath;
    private LocalDateTime createdAt;
    private String motto;
    private String vision;
    private String status = "Pending";

    public MasterSchool() {}

    public MasterSchool(long id, String schoolName, String poBox, String address, String contact,
                        String emailAddress, String logoPath, LocalDateTime createdAt,
                        String motto, String vision, String status) {
        this.id = id;
        this.schoolName = schoolName;
        this.poBox = poBox;
        this.address = address;
        this.contact = contact;
        this.emailAddress = emailAddress;
        this.logoPath = logoPath;
        this.createdAt = createdAt;
        this.motto = motto;
        this.vision = vision;
        this.status = status;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getSchoolName() { return schoolName; }
    public void setSchoolName(String schoolName) { this.schoolName = schoolName; }

    public String getPoBox() { return poBox; }
    public void setPoBox(String poBox) { this.poBox = poBox; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }

    public String getEmailAddress() { return emailAddress; }
    public void setEmailAddress(String emailAddress) { this.emailAddress = emailAddress; }

    public String getLogoPath() { return logoPath; }
    public void setLogoPath(String logoPath) { this.logoPath = logoPath; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getMotto() { return motto; }
    public void setMotto(String motto) { this.motto = motto; }

    public String getVision() { return vision; }
    public void setVision(String vision) { this.vision = vision; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return schoolName != null ? schoolName : ("School #" + id);
    }
}
