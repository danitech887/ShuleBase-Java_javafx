package danitech.shulebase.model.student;

import java.time.LocalDate;

/**
 * Mirrors Django {@code students.models.StudentInfo} ({@code db_table = "student_info"}).
 */
public class StudentInfo {
    public static final String TABLE_NAME = "student_info";

    private String registrationNo; // PK
    private String assessmentNumber;
    private long schoolId;
    private String firstName;
    private String secondName = "";
    private String surname;
    private String gender;
    private LocalDate dateOfBirth;
    private LocalDate dateOfRegistration;
    private String parentName;
    private String grade;
    private String stream;
    private String phone;
    private String email;
    private String address;
    private Long parentPortalUserId;
    private String profileImage;
    private String classTeacher;

    public StudentInfo() {}

    public String getRegistrationNo() { return registrationNo; }
    public void setRegistrationNo(String registrationNo) { this.registrationNo = registrationNo; }

    public String getAssessmentNumber() { return assessmentNumber; }
    public void setAssessmentNumber(String assessmentNumber) { this.assessmentNumber = assessmentNumber; }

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

    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }

    public LocalDate getDateOfRegistration() { return dateOfRegistration; }
    public void setDateOfRegistration(LocalDate dateOfRegistration) { this.dateOfRegistration = dateOfRegistration; }

    public String getParentName() { return parentName; }
    public void setParentName(String parentName) { this.parentName = parentName; }

    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }

    public String getStream() { return stream; }
    public void setStream(String stream) { this.stream = stream; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public Long getParentPortalUserId() { return parentPortalUserId; }
    public void setParentPortalUserId(Long parentPortalUserId) { this.parentPortalUserId = parentPortalUserId; }

    public String getProfileImage() { return profileImage; }
    public void setProfileImage(String profileImage) { this.profileImage = profileImage; }

    public String getClassTeacher() { return classTeacher; }
    public void setClassTeacher(String classTeacher) { this.classTeacher = classTeacher; }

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
}
