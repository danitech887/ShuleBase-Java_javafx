package danitech.shulebase.model.teacher;

import java.time.LocalDate;

/**
 * Mirrors Django {@code teachers.models.TeacherInfo} ({@code db_table = "teacher_info"}).
 */
public class TeacherInfo {
    public static final String TABLE_NAME = "teacher_info";

    private String registrationNo; // PK
    private long schoolId;
    private String firstName;
    private String secondName = "";
    private String surname;
    private String gender;
    private LocalDate dateOfRegistration;
    private String phone;
    private String email;
    private String address = "";

    public TeacherInfo() {}

    public String getRegistrationNo() { return registrationNo; }
    public void setRegistrationNo(String registrationNo) { this.registrationNo = registrationNo; }

    public long getSchoolId() { return schoolId; }
    public void setSchoolId(long schoolId) { this.schoolId = schoolId; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getSecondName() { return secondName; }
    public void setSecondName(String secondName) { this.secondName = secondName; }

    public String getSurname() { return surname; }
    public void setSurname(String surname) { this.surname = surname; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public LocalDate getDateOfRegistration() { return dateOfRegistration; }
    public void setDateOfRegistration(LocalDate dateOfRegistration) { this.dateOfRegistration = dateOfRegistration; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getFullName() {
        StringBuilder sb = new StringBuilder();
        if (firstName != null && !firstName.isBlank()) sb.append(firstName.trim());
        if (secondName != null && !secondName.isBlank()) {
            if (!sb.isEmpty()) sb.append(' ');
            sb.append(secondName.trim());
        }
        if (surname != null && !surname.isBlank()) {
            if (!sb.isEmpty()) sb.append(' ');
            sb.append(surname.trim());
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return getFullName() + " (" + registrationNo + ")";
    }
}
