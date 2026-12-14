package danitech.shulebase.model.teacher;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Mirrors Django {@code teachers.models.TeachingProgress} ({@code db_table = "teaching_progress"}).
 */
public class TeachingProgress {
    public static final String TABLE_NAME = "teaching_progress";

    private long id;
    private String registrationNo; // db_column="registration_no"
    private long schoolId;
    private String grade;
    private String stream;
    private String subject;
    private String term = "Term 1";
    private int year;
    private String topic;
    private String subTopic;
    private String status = "Ongoing";
    private LocalDateTime dateOfTeaching;
    private LocalDate dateFinished;

    public TeachingProgress() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getRegistrationNo() { return registrationNo; }
    public void setRegistrationNo(String registrationNo) { this.registrationNo = registrationNo; }

    public long getSchoolId() { return schoolId; }
    public void setSchoolId(long schoolId) { this.schoolId = schoolId; }

    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }

    public String getStream() { return stream; }
    public void setStream(String stream) { this.stream = stream; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getTerm() { return term; }
    public void setTerm(String term) { this.term = term; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }

    public String getSubTopic() { return subTopic; }
    public void setSubTopic(String subTopic) { this.subTopic = subTopic; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getDateOfTeaching() { return dateOfTeaching; }
    public void setDateOfTeaching(LocalDateTime dateOfTeaching) { this.dateOfTeaching = dateOfTeaching; }

    public LocalDate getDateFinished() { return dateFinished; }
    public void setDateFinished(LocalDate dateFinished) { this.dateFinished = dateFinished; }
}
