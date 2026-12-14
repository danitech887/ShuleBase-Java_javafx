package danitech.shulebase.model.core;

import java.time.LocalDateTime;

/**
 * Mirrors Django {@code core.models.Users} ({@code db_table = "users"}).
 */
public class Users {
    public static final String TABLE_NAME = "users";

    private long id;
    private String username;
    private String password;
    private long schoolId;
    private String schoolName;
    private String role;
    private String registrationNo = "";
    private String email;
    private LocalDateTime createdAt;
    private boolean isActive = true;
    private boolean isStaff = false;
    private boolean isSuperuser = false;
    private LocalDateTime lastLogin;

    public Users() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public long getSchoolId() { return schoolId; }
    public void setSchoolId(long schoolId) { this.schoolId = schoolId; }

    public String getSchoolName() { return schoolName; }
    public void setSchoolName(String schoolName) { this.schoolName = schoolName; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getRegistrationNo() { return registrationNo; }
    public void setRegistrationNo(String registrationNo) { this.registrationNo = registrationNo; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public boolean isStaff() { return isStaff; }
    public void setStaff(boolean staff) { isStaff = staff; }

    public boolean isSuperuser() { return isSuperuser; }
    public void setSuperuser(boolean superuser) { isSuperuser = superuser; }

    public LocalDateTime getLastLogin() { return lastLogin; }
    public void setLastLogin(LocalDateTime lastLogin) { this.lastLogin = lastLogin; }
}
