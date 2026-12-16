package danitech.shulebase.controller.student;

import danitech.shulebase.dao.student.StudentInfoDao;
import danitech.shulebase.model.student.StudentInfo;
import danitech.shulebase.session.Sessions;
import danitech.shulebase.util.AlertHelper;
import danitech.shulebase.view.student.StudentProfileView;
import danitech.shulebase.view.student.StudentProfileView.StudentRow;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Consumer;

public class StudentProfileController {
    private final StudentProfileView view;
    private final StudentInfoDao studentInfoDao;

    private Consumer<StudentRow> onStudentSelected;
    private Runnable onDataChanged;

    public StudentProfileController(StudentProfileView view) {
        this(view, new StudentInfoDao());
    }

    public StudentProfileController(StudentProfileView view, StudentInfoDao studentInfoDao) {
        this.view = view;
        this.studentInfoDao = studentInfoDao;

        bindEvents();
        loadStudents();
        generateNextRegistrationNo();
    }

    private void bindEvents() {
        view.setOnSaveStudent(this::handleSave);
        view.setOnDeleteStudent(this::handleDelete);
        view.setOnGenerateNextRegNo(this::generateNextRegistrationNo);
        view.setOnStudentSelected(row -> {
            if (onStudentSelected != null) {
                onStudentSelected.accept(row);
            }
        });
    }

    public void loadStudents() {
        long schoolId = Sessions.getSchoolId();
        try {
            List<StudentInfo> records = studentInfoDao.findBySchool(schoolId);
            ObservableList<StudentRow> rows = FXCollections.observableArrayList();
            for (StudentInfo s : records) {
                rows.add(toRow(s));
            }
            view.setStudents(rows);
        } catch (SQLException ex) {
            AlertHelper.error("Database Error", "Failed to load students: " + ex.getMessage());
        }
    }

    private void handleSave(StudentRow row) {
        long schoolId = Sessions.getSchoolId();
        String schoolName = Sessions.getSchoolName();

        try {
            StudentInfo model = toModel(row, schoolId);
            if (row.isNew()) {
                if (studentInfoDao.exists(schoolId, model.getRegistrationNo())) {
                    AlertHelper.warn(
                            "Duplicate Registration",
                            "Registration number " + model.getRegistrationNo() + " already exists."
                    );
                    return;
                }
                studentInfoDao.create(model, schoolName);
                AlertHelper.info("Saved", "Student " + row.fullName() + " registered.");
            } else {
                studentInfoDao.update(model, schoolName);
                AlertHelper.info("Updated", "Student " + row.fullName() + " updated.");
            }

            loadStudents();
            view.resetForm();
            generateNextRegistrationNo();
            if (onDataChanged != null) {
                onDataChanged.run();
            }
        } catch (SQLException ex) {
            AlertHelper.error("Save Failed", "Could not save student record: " + ex.getMessage());
        }
    }

    private void handleDelete(StudentRow row) {
        long schoolId = Sessions.getSchoolId();
        try {
            studentInfoDao.delete(schoolId, row.registrationNo());
            AlertHelper.info("Deleted", "Removed student " + row.fullName() + ".");
            loadStudents();
            view.resetForm();
            generateNextRegistrationNo();
            if (onDataChanged != null) {
                onDataChanged.run();
            }
        } catch (SQLException ex) {
            AlertHelper.error("Delete Failed", "Could not delete student: " + ex.getMessage());
        }
    }

    public void generateNextRegistrationNo() {
        long schoolId = Sessions.getSchoolId();
        int year = LocalDate.now().getYear();
        String prefix = "STU-" + year + "-";
        int maxSeq = 0;

        try {
            for (StudentInfo s : studentInfoDao.findBySchool(schoolId)) {
                String reg = s.getRegistrationNo();
                if (reg != null && reg.startsWith(prefix)) {
                    String suffix = reg.substring(prefix.length()).trim();
                    try {
                        int num = Integer.parseInt(suffix);
                        if (num > maxSeq) {
                            maxSeq = num;
                        }
                    } catch (NumberFormatException ignored) {
                        // Ignore non-numeric suffixes
                    }
                }
            }
        } catch (SQLException ex) {
            AlertHelper.error("Database Error", "Could not compute next registration number: " + ex.getMessage());
        }

        view.setNextRegistrationNo(String.format("%s%03d", prefix, maxSeq + 1));
    }

    private StudentInfo toModel(StudentRow row, long schoolId) {
        StudentInfo s = new StudentInfo();
        s.setRegistrationNo(row.registrationNo());
        s.setAssessmentNumber(blankToNull(row.assessmentNumber()));
        s.setSchoolId(schoolId);
        s.setFirstName(row.firstName());
        s.setSecondName(row.secondName() != null ? row.secondName() : "");
        s.setSurname(row.surname());
        s.setGender(row.gender());
        s.setDateOfBirth(row.dateOfBirth());
        s.setDateOfRegistration(row.dateOfRegistration() != null ? row.dateOfRegistration() : LocalDate.now());
        s.setParentName(row.parentName());
        s.setGrade(row.grade());
        s.setStream(row.stream());
        s.setPhone(row.phone());
        s.setEmail(blankToNull(row.email()));
        s.setAddress(row.address());
        s.setClassTeacher(blankToNull(row.classTeacher()));
        return s;
    }

    private StudentRow toRow(StudentInfo s) {
        return new StudentRow(
                s.getRegistrationNo(),
                s.getAssessmentNumber(),
                s.getFirstName(),
                s.getSecondName(),
                s.getSurname(),
                s.getGender(),
                s.getDateOfBirth(),
                s.getDateOfRegistration(),
                s.getParentName(),
                s.getGrade(),
                s.getStream(),
                s.getPhone(),
                s.getEmail(),
                s.getAddress(),
                s.getClassTeacher(),
                false
        );
    }

    private String blankToNull(String val) {
        return val == null || val.trim().isEmpty() ? null : val.trim();
    }

    public void setOnStudentSelected(Consumer<StudentRow> onStudentSelected) {
        this.onStudentSelected = onStudentSelected;
    }

    public void setOnDataChanged(Runnable onDataChanged) {
        this.onDataChanged = onDataChanged;
    }
}