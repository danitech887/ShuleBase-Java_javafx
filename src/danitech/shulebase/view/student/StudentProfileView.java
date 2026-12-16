package danitech.shulebase.view.student;

import danitech.shulebase.util.AlertHelper;
import danitech.shulebase.util.FormHelper;
import danitech.shulebase.util.TableHelper;
import danitech.shulebase.controller.student.StudentProfileController;
import danitech.shulebase.dao.student.StudentInfoDao;




import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.function.Consumer;

/**
 * Student admission & directory view aligned with {@code StudentInfo} ({@code student_info}).
 */
public class StudentProfileView {
    public record StudentRow(
            String registrationNo,
            String assessmentNumber,
            String firstName,
            String secondName,
            String surname,
            String gender,
            LocalDate dateOfBirth,
            LocalDate dateOfRegistration,
            String parentName,
            String grade,
            String stream,
            String phone,
            String email,
            String address,
            String classTeacher,
            boolean isNew
    ) {
        public String fullName() {
            return (firstName + " " + (secondName == null || secondName.isBlank() ? "" : secondName + " ") + surname).trim();
        }
    }

    private final SplitPane root;

    private final TextField registrationNoField;
    private final TextField assessmentNumberField;
    private final TextField firstNameField;
    private final TextField secondNameField;
    private final TextField surnameField;
    private final ComboBox<String> genderCombo;
    private final DatePicker dobPicker;
    private final DatePicker dorPicker;
    private final ComboBox<String> gradeCombo;
    private final ComboBox<String> streamCombo;
    private final TextField parentNameField;
    private final TextField phoneField;
    private final TextField emailField;
    private final TextField addressField;
    private final TextField classTeacherField;

    private final Label directoryCountLabel;
    private final TextField searchField;
    private final ComboBox<String> gradeFilterCombo;
    private final ComboBox<String> streamFilterCombo;
    private final TableView<StudentRow> studentTable;
    private final ObservableList<StudentRow> masterList = FXCollections.observableArrayList();
    private final FilteredList<StudentRow> filteredList;

    private String editingRegNo = null;
    private Consumer<StudentRow> onSaveStudent;
    private Consumer<StudentRow> onDeleteStudent;
    private Consumer<StudentRow> onStudentSelected;
    private Runnable onGenerateNextRegNo;
    private Runnable onBackToDashboard;


    private final long schoolId = danitech.shulebase.session.Sessions.getSchoolId();
    private final String schoolName = danitech.shulebase.session.Sessions.getSchoolName();

    StudentInfoDao studentInfoDao = new StudentInfoDao();



    public StudentProfileView() {
        root = new SplitPane();
        root.setDividerPositions(0.35);
        root.setStyle("-fx-background-color: #f8fafc;");

        VBox formCard = new VBox(10);
        formCard.setPadding(new Insets(18));
        formCard.setStyle("-fx-background-color: white;");

        Button backBtn = new Button("<- Back to Student Dashboard");
        backBtn.setStyle(
                "-fx-background-color: #f1f5f9; -fx-text-fill: #0f172a; " +
                        "-fx-font-weight: bold; -fx-padding: 6 12; -fx-border-color: #cbd5e1; " +
                        "-fx-border-radius: 6; -fx-background-radius: 6; -fx-cursor: hand;"
        );
        backBtn.setOnAction(e -> {
            if (onBackToDashboard != null) onBackToDashboard.run();
        });

        Label formHeading = new Label("Student Admission & Details");
        formHeading.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        registrationNoField = new TextField();
        registrationNoField.setPromptText("e.g. STU-2026-001");
        Button nextRegBtn = new Button("Auto");
        nextRegBtn.setStyle(
                "-fx-background-color: #eff6ff; -fx-text-fill: #1d4ed8; " +
                        "-fx-font-weight: bold; -fx-padding: 6 10; -fx-background-radius: 6; -fx-cursor: hand;"
        );
        nextRegBtn.setOnAction(e -> {
            if (onGenerateNextRegNo != null) onGenerateNextRegNo.run();
        });
        HBox regRow = new HBox(8, registrationNoField, nextRegBtn);
        HBox.setHgrow(registrationNoField, Priority.ALWAYS);

        assessmentNumberField = new TextField();
        assessmentNumberField.setPromptText("NEMIS / UPI Assessment Code (Optional)");

        firstNameField = new TextField();
        firstNameField.setPromptText("First Name");
        secondNameField = new TextField();
        secondNameField.setPromptText("Second Name (Optional)");
        surnameField = new TextField();
        surnameField.setPromptText("Surname");

        genderCombo = new ComboBox<>(FXCollections.observableArrayList("Male", "Female"));
        genderCombo.setPromptText("Select gender");

        dobPicker = new DatePicker();
        dobPicker.setPromptText("Date of Birth");

        dorPicker = new DatePicker(LocalDate.now());
        dorPicker.setPromptText("Date of Registration");

        HBox datesRow = new HBox(10,
                FormHelper.labeledField("Date of Birth *", dobPicker),
                FormHelper.labeledField("Date Registered", dorPicker)
        );
        HBox.setHgrow(datesRow.getChildren().get(0), Priority.ALWAYS);
        HBox.setHgrow(datesRow.getChildren().get(1), Priority.ALWAYS);

        gradeCombo = new ComboBox<>(FXCollections.observableArrayList(
                "PP1", "PP2",
                "Grade 1", "Grade 2", "Grade 3",
                "Grade 4", "Grade 5", "Grade 6",
                "Grade 7", "Grade 8", "Grade 9"
        ));
        gradeCombo.setPromptText("Select grade");

        streamCombo = new ComboBox<>(FXCollections.observableArrayList("A", "B", "C"));
        streamCombo.setPromptText("Stream");

        HBox classRow = new HBox(10,
                FormHelper.labeledField("Grade *", gradeCombo),
                FormHelper.labeledField("Stream *", streamCombo)
        );
        HBox.setHgrow(classRow.getChildren().get(0), Priority.ALWAYS);
        HBox.setHgrow(classRow.getChildren().get(1), Priority.ALWAYS);

        parentNameField = new TextField();
        parentNameField.setPromptText("Parent / Guardian Full Name");

        phoneField = new TextField();
        phoneField.setPromptText("e.g. 254712345678");

        emailField = new TextField();
        emailField.setPromptText("parent@email.com (Optional)");

        addressField = new TextField();
        addressField.setPromptText("Home address / estate");

        classTeacherField = new TextField();
        classTeacherField.setPromptText("Class teacher staff no / name (Optional)");

        Button saveBtn = new Button("Save Student");
        saveBtn.setMaxWidth(Double.MAX_VALUE);
        saveBtn.setStyle(
                "-fx-background-color: #2563eb; -fx-text-fill: white; " +
                        "-fx-font-weight: bold; -fx-padding: 9 14; -fx-background-radius: 6; -fx-cursor: hand;"
        );
        saveBtn.setOnAction(e -> handleSave());

        Button clearBtn = new Button("Clear / New");
        clearBtn.setMaxWidth(Double.MAX_VALUE);
        clearBtn.setStyle(
                "-fx-background-color: #e2e8f0; -fx-text-fill: #1e293b; " +
                        "-fx-font-weight: bold; -fx-padding: 9 14; -fx-background-radius: 6; -fx-cursor: hand;"
        );
        clearBtn.setOnAction(e -> resetForm());

        HBox buttonRow = new HBox(10, saveBtn, clearBtn);
        HBox.setHgrow(saveBtn, Priority.ALWAYS);
        HBox.setHgrow(clearBtn, Priority.ALWAYS);

        Label regLbl = new Label("Registration Number *");
        regLbl.setStyle("-fx-font-weight: bold;");
        VBox regBox = new VBox(4, regLbl, regRow);

        formCard.getChildren().addAll(
                backBtn,
                formHeading,
                regBox,
                FormHelper.labeledField("Assessment No. (NEMIS/UPI)", assessmentNumberField),
                FormHelper.labeledField("First Name *", firstNameField),
                FormHelper.labeledField("Second Name", secondNameField),
                FormHelper.labeledField("Surname *", surnameField),
                FormHelper.labeledField("Gender *", genderCombo),
                datesRow,
                classRow,
                FormHelper.labeledField("Parent / Guardian Name *", parentNameField),
                FormHelper.labeledField("Phone *", phoneField),
                FormHelper.labeledField("Email", emailField),
                FormHelper.labeledField("Address *", addressField),
                FormHelper.labeledField("Class Teacher", classTeacherField),
                buttonRow
        );

        ScrollPane formScroll = new ScrollPane(formCard);
        formScroll.setFitToWidth(true);
        formScroll.setStyle("-fx-background-color: white; -fx-border-color: #e2e8f0;");

        // Right: Directory Table
        VBox tableCard = new VBox(12);
        tableCard.setPadding(new Insets(18));
        tableCard.setStyle("-fx-background-color: white; -fx-border-color: #e2e8f0;");

        HBox tableHeader = new HBox(12);
        tableHeader.setAlignment(Pos.CENTER_LEFT);

        Label tableHeading = new Label("Enrolled Students Directory (student_info)");
        tableHeading.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        HBox.setHgrow(tableHeading, Priority.ALWAYS);

        directoryCountLabel = new Label("0 learners");
        directoryCountLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #64748b;");

        tableHeader.getChildren().addAll(tableHeading, directoryCountLabel);

        searchField = new TextField();
        searchField.setPromptText("Search by reg no, assessment no, name, parent, or phone...");
        HBox.setHgrow(searchField, Priority.ALWAYS);

        gradeFilterCombo = new ComboBox<>();
        gradeFilterCombo.getItems().add("All Grades");
        gradeFilterCombo.getItems().addAll(gradeCombo.getItems());
        gradeFilterCombo.setValue("All Grades");
        gradeFilterCombo.setPrefWidth(130);

        streamFilterCombo = new ComboBox<>(FXCollections.observableArrayList("All Streams", "A", "B", "C"));
        streamFilterCombo.setValue("All Streams");
        streamFilterCombo.setPrefWidth(120);

        Button resetFiltersBtn = new Button("Reset");
        resetFiltersBtn.setStyle(
                "-fx-background-color: #f1f5f9; -fx-text-fill: #1e293b; " +
                        "-fx-font-weight: bold; -fx-padding: 7 10; -fx-background-radius: 6; -fx-cursor: hand;"
        );
        resetFiltersBtn.setOnAction(e -> resetFilters());

        Button deleteBtn = new Button("Delete Selected");
        deleteBtn.setStyle(
                "-fx-background-color: #fee2e2; -fx-text-fill: #b91c1c; " +
                        "-fx-font-weight: bold; -fx-padding: 7 12; -fx-background-radius: 6; -fx-cursor: hand;"
        );
        deleteBtn.setOnAction(e -> handleDelete());

        HBox toolBar = new HBox(8, searchField, gradeFilterCombo, streamFilterCombo, resetFiltersBtn, deleteBtn);
        toolBar.setAlignment(Pos.CENTER_LEFT);

        studentTable = new TableView<>();
        TableHelper.configureDefaults(studentTable);
        VBox.setVgrow(studentTable, Priority.ALWAYS);

        TableHelper.addColumn(studentTable, "Reg No", StudentRow::registrationNo, 110);
        TableHelper.addColumn(studentTable, "NEMIS / UPI", StudentRow::assessmentNumber, 100);
        TableHelper.addColumn(studentTable, "Full Name", StudentRow::fullName, 160);
        TableHelper.addColumn(studentTable, "Gender", StudentRow::gender, 70);
        TableHelper.addColumn(studentTable, "Grade", StudentRow::grade, 80);
        TableHelper.addColumn(studentTable, "Stream", StudentRow::stream, 65);
        TableHelper.addColumn(studentTable, "Phone", StudentRow::phone, 110);
        TableHelper.addColumn(studentTable, "Parent", StudentRow::parentName, 125);
        TableHelper.addColumn(studentTable, "Address", StudentRow::address, 110);

        filteredList = new FilteredList<>(masterList, row -> true);
        studentTable.setItems(filteredList);
        updateDirectoryCount();

        searchField.textProperty().addListener((obs, o, n) -> applyFilters());
        gradeFilterCombo.valueProperty().addListener((obs, o, n) -> applyFilters());
        streamFilterCombo.valueProperty().addListener((obs, o, n) -> applyFilters());

        studentTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, selected) -> {
            if (selected != null) {
                populateForm(selected);
                if (onStudentSelected != null) {
                    onStudentSelected.accept(selected);
                }
            }
        });

        tableCard.getChildren().addAll(tableHeader, toolBar, studentTable);
        root.getItems().addAll(formScroll, tableCard);
    }

    private void resetFilters() {
        searchField.clear();
        gradeFilterCombo.setValue("All Grades");
        streamFilterCombo.setValue("All Streams");
        applyFilters();
    }

    private void applyFilters() {
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        String gFilter = gradeFilterCombo.getValue();
        String sFilter = streamFilterCombo.getValue();

        filteredList.setPredicate(row -> {
            if (gFilter != null && !"All Grades".equals(gFilter) && !gFilter.equalsIgnoreCase(row.grade())) {
                return false;
            }
            if (sFilter != null && !"All Streams".equals(sFilter) && !sFilter.equalsIgnoreCase(row.stream())) {
                return false;
            }
            if (!query.isEmpty()) {
                return (row.registrationNo() != null && row.registrationNo().toLowerCase().contains(query))
                        || (row.assessmentNumber() != null && row.assessmentNumber().toLowerCase().contains(query))
                        || row.fullName().toLowerCase().contains(query)
                        || (row.phone() != null && row.phone().toLowerCase().contains(query))
                        || (row.parentName() != null && row.parentName().toLowerCase().contains(query));
            }
            return true;
        });
        updateDirectoryCount();
    }

    private void updateDirectoryCount() {
        int shown = filteredList.size();
        int total = masterList.size();
        if (shown == total) {
            directoryCountLabel.setText(total + (total == 1 ? " learner" : " learners"));
        } else {
            directoryCountLabel.setText(shown + " of " + total + " learners");
        }
    }

    private void handleSave() {
        if (FormHelper.isBlank(registrationNoField)
                || FormHelper.isBlank(firstNameField)
                || FormHelper.isBlank(surnameField)
                || FormHelper.isBlank(parentNameField)
                || FormHelper.isBlank(phoneField)
                || FormHelper.isBlank(addressField)
                || genderCombo.getValue() == null
                || dobPicker.getValue() == null
                || gradeCombo.getValue() == null
                || streamCombo.getValue() == null) {
            AlertHelper.warn("Incomplete Form", "Fill in Registration No, First Name, Surname, Gender, DOB, Grade, Stream, Parent Name, Phone, and Address.");
            return;
        }

        LocalDate dob = dobPicker.getValue();
        LocalDate dor = dorPicker.getValue() != null ? dorPicker.getValue() : LocalDate.now();
        if (dob.isAfter(LocalDate.now())) {
            AlertHelper.warn("Invalid Date of Birth", "Date of birth cannot be in the future.");
            return;
        }
        if (dob.isAfter(dor)) {
            AlertHelper.warn("Invalid Dates", "Date of birth cannot be after date of registration.");
            return;
        }

        String email = emailField.getText().trim();
        if (!email.isEmpty() && (!email.contains("@") || !email.contains("."))) {
            AlertHelper.warn("Invalid Email", "Enter a valid email address or leave email blank.");
            return;
        }

        boolean isNew = editingRegNo == null;
        String regNo = isNew ? registrationNoField.getText().trim() : editingRegNo;

        StudentRow row = new StudentRow(
                regNo,
                assessmentNumberField.getText().trim(),
                firstNameField.getText().trim(),
                secondNameField.getText().trim(),
                surnameField.getText().trim(),
                genderCombo.getValue(),
                dob,
                dor,
                parentNameField.getText().trim(),
                gradeCombo.getValue(),
                streamCombo.getValue(),
                phoneField.getText().trim(),
                email,
                addressField.getText().trim(),
                classTeacherField.getText().trim(),
                isNew
        );

        if (onSaveStudent != null) {
            onSaveStudent.accept(row);
        } else {
            if (isNew) {
                masterList.add(0, row);
            } else {
                for (int i = 0; i < masterList.size(); i++) {
                    if (masterList.get(i).registrationNo().equalsIgnoreCase(regNo)) {
                        masterList.set(i, row);
                        break;
                    }
                }
            }
            updateDirectoryCount();
            resetForm();
        }
    }

    private void handleDelete() {
        StudentRow selected = studentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.warn("No Selection", "Select a student from the table first.");
            return;
        }
        if (AlertHelper.confirm("Delete Student", "Remove " + selected.fullName() + " (" + selected.registrationNo() + ")?")) {
            if (onDeleteStudent != null) {
                onDeleteStudent.accept(selected);
            } else {
                masterList.remove(selected);
                updateDirectoryCount();
                resetForm();
            }
        }
    }

    private void populateForm(StudentRow s) {
        editingRegNo = s.registrationNo();
        registrationNoField.setText(s.registrationNo());
        registrationNoField.setDisable(true);
        assessmentNumberField.setText(s.assessmentNumber() != null ? s.assessmentNumber() : "");
        firstNameField.setText(s.firstName());
        secondNameField.setText(s.secondName() != null ? s.secondName() : "");
        surnameField.setText(s.surname());
        genderCombo.setValue(s.gender());
        dobPicker.setValue(s.dateOfBirth());
        dorPicker.setValue(s.dateOfRegistration());
        gradeCombo.setValue(s.grade());
        streamCombo.setValue(s.stream());
        parentNameField.setText(s.parentName() != null ? s.parentName() : "");
        phoneField.setText(s.phone());
        emailField.setText(s.email() != null ? s.email() : "");
        addressField.setText(s.address());
        classTeacherField.setText(s.classTeacher() != null ? s.classTeacher() : "");
    }

    public void resetForm() {
        editingRegNo = null;
        registrationNoField.setDisable(false);
        FormHelper.clearFields(
                registrationNoField, assessmentNumberField, firstNameField, secondNameField,
                surnameField, parentNameField, phoneField, emailField, addressField, classTeacherField
        );
        genderCombo.setValue(null);
        dobPicker.setValue(null);
        dorPicker.setValue(LocalDate.now());
        gradeCombo.setValue(null);
        streamCombo.setValue(null);
        studentTable.getSelectionModel().clearSelection();
    }

    public void setStudents(ObservableList<StudentRow> rows) {
        masterList.setAll(rows);
        applyFilters();
    }

    public void setNextRegistrationNo(String regNo) {
        if (editingRegNo == null && regNo != null) {
            registrationNoField.setText(regNo);
        }
    }

    public void setAvailableGradesAndStreams(ObservableList<String> grades, ObservableList<String> streams) {
        if (grades != null && !grades.isEmpty()) {
            gradeCombo.setItems(grades);
            gradeFilterCombo.getItems().setAll("All Grades");
            gradeFilterCombo.getItems().addAll(grades);
            gradeFilterCombo.setValue("All Grades");
        }
        if (streams != null && !streams.isEmpty()) {
            streamCombo.setItems(streams);
            streamFilterCombo.getItems().setAll("All Streams");
            streamFilterCombo.getItems().addAll(streams);
            streamFilterCombo.setValue("All Streams");
        }
    }

    public void setOnSaveStudent(Consumer<StudentRow> onSaveStudent) {
        this.onSaveStudent = onSaveStudent;
    }

    public void setOnDeleteStudent(Consumer<StudentRow> onDeleteStudent) {
        this.onDeleteStudent = onDeleteStudent;
    }

    public void setOnStudentSelected(Consumer<StudentRow> onStudentSelected) {
        this.onStudentSelected = onStudentSelected;
    }

    public void setOnGenerateNextRegNo(Runnable onGenerateNextRegNo) {
        this.onGenerateNextRegNo = onGenerateNextRegNo;
    }

    public void setOnBackToDashboard(Runnable onBackToDashboard) {
        this.onBackToDashboard = onBackToDashboard;
    }

    public Node getRoot() {
        return root;
    }
}