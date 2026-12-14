package danitech.shulebase.view.teacher;

import danitech.shulebase.util.AlertHelper;
import danitech.shulebase.util.FormHelper;
import danitech.shulebase.util.TableHelper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.LocalDate;
import java.util.Locale;
import java.util.function.Consumer;

public class ProfileTab {
    public record TeacherRow(
            int id,
            String registration_no,
            String firstName,
            String secondName,
            String surname,
            String gender,
            LocalDate date_of_registration,
            String phone,
            String email,
            String username,
            String password,
            String address
    ) {}

    private final SplitPane root;

    // Form Controls (Left)
    private final TextField registrationNoField;
    private final TextField firstNameField;
    private final TextField secondNameField;
    private final TextField surnameField;
    private final TextField usernameField;
    private final PasswordField passwordField;
    private final ComboBox<String> genderCombo;
    private final TextField phoneField;
    private final TextField emailField;
    private final TextArea addressField;
    private final DatePicker dorPicker;

    // Search, Filter & Table Controls (Right)
    private final TextField searchField;
    private final TableView<TeacherRow> teacherTable;
    private final ObservableList<TeacherRow> masterList = FXCollections.observableArrayList();
    private final FilteredList<TeacherRow> filteredList;

    private Integer editingTeacherId = null;

    private Consumer<TeacherRow> onSaveTeacher;
    private Consumer<TeacherRow> onDeleteTeacher;
    private Consumer<TeacherRow> onTeacherSelected;
    private Runnable onGenerateNextRegNo;

    public ProfileTab() {
        root = new SplitPane();
        root.setDividerPositions(0.35);
        root.setStyle("-fx-background-color: #f8fafc;");

        // ================= LEFT: STAFF REGISTRATION FORM =================
        VBox formCard = new VBox(11);
        formCard.setPadding(new Insets(18));
        formCard.setStyle("-fx-background-color: white;");

        Label formTitle = new Label("Teacher Profile & Registration");
        formTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        Label formSubtitle = new Label("Register or update teaching staff personal and TSC details.");
        formSubtitle.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");
        formSubtitle.setWrapText(true);



        registrationNoField = new TextField();
        registrationNoField.setPromptText("e.g. STF-2026-004");
        Button nextRegistrationButton = new Button("Auto");
        nextRegistrationButton.setOnAction(event -> {
            if (onGenerateNextRegNo != null) onGenerateNextRegNo.run();
        });

        HBox registrationInput = new HBox(8, registrationNoField, nextRegistrationButton);
        HBox.setHgrow(registrationNoField, Priority.ALWAYS);
        VBox idRow = new VBox(4, new Label("Staff ID *"), registrationInput);

        firstNameField = new TextField();
        firstNameField.setPromptText("First name");

        secondNameField = new TextField();
        secondNameField.setPromptText("Second name (optional)");

        surnameField = new TextField();
        surnameField.setPromptText("Surname");

        genderCombo = new ComboBox<>(FXCollections.observableArrayList("Male", "Female"));
        genderCombo.setPromptText("Select gender");

        phoneField = new TextField();
        phoneField.setPromptText("e.g. 0712345678");

        HBox genderPhoneRow = new HBox(10,
                FormHelper.labeledField("Gender *", genderCombo),
                FormHelper.labeledField("Phone *", phoneField)
        );
        HBox.setHgrow(genderPhoneRow.getChildren().get(0), Priority.ALWAYS);
        HBox.setHgrow(genderPhoneRow.getChildren().get(1), Priority.ALWAYS);

        emailField = new TextField();
        emailField.setPromptText("e.g. teacher@shulebase.ac.ke");

        usernameField = new TextField();
        usernameField.setPromptText("Username");

        passwordField = new PasswordField();
        passwordField.setPromptText("Password");

        addressField = new TextArea();
        addressField.setPromptText("Address");

        dorPicker = new DatePicker(LocalDate.now());




        Button saveBtn = new Button("Save Teacher");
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

        formCard.getChildren().addAll(
                formTitle,
                formSubtitle,
                idRow,
                FormHelper.labeledField("First *", firstNameField),
                FormHelper.labeledField("Second", secondNameField),
                FormHelper.labeledField("Surname *",surnameField),
                genderPhoneRow,
                FormHelper.labeledField("Date of Registration",dorPicker),
                FormHelper.labeledField("Email Address", emailField),
                FormHelper.labeledField("Username *",usernameField),
                FormHelper.labeledField("Password",passwordField),
                FormHelper.labeledField("Address",addressField),
                buttonRow
        );

        ScrollPane formScroll = new ScrollPane(formCard);
        formScroll.setFitToWidth(true);
        formScroll.setStyle("-fx-background-color: white; -fx-border-color: #e2e8f0;");

        // ================= RIGHT: STAFF DIRECTORY TABLE =================
        VBox tableCard = new VBox(12);
        tableCard.setPadding(new Insets(18));
        tableCard.setStyle("-fx-background-color: white; -fx-border-color: #e2e8f0;");

        Label tableTitle = new Label("Teaching Staff Directory");
        tableTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");


        searchField = new TextField();
        searchField.setPromptText("Search by TSC no, staff ID, name, phone, or email...");
        HBox.setHgrow(searchField, Priority.ALWAYS);

        Button deleteBtn = new Button("Delete Selected");
        deleteBtn.setStyle(
                "-fx-background-color: #fee2e2; -fx-text-fill: #b91c1c; " +
                        "-fx-font-weight: bold; -fx-padding: 7 12; -fx-background-radius: 6; -fx-cursor: hand;"
        );
        deleteBtn.setOnAction(e -> handleDelete());

        HBox toolbar = new HBox(10, searchField, deleteBtn);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        teacherTable = new TableView<>();
        TableHelper.configureDefaults(teacherTable);
        VBox.setVgrow(teacherTable, Priority.ALWAYS);

        TableHelper.addColumn(teacherTable, "Staff ID", TeacherRow::registration_no, 105);
        TableHelper.addColumn(teacherTable, "Full Name", row ->
                (row.firstName() + " " + row.secondName() + " " + row.surname()).trim().replaceAll("\\s+", " "), 210);
        TableHelper.addColumn(teacherTable, "Gender", TeacherRow::gender, 75);
        TableHelper.addColumn(teacherTable, "Phone", TeacherRow::phone, 115);
        TableHelper.addColumn(teacherTable, "Email", TeacherRow::email, 160);

        filteredList = new FilteredList<>(masterList, row -> true);
        teacherTable.setItems(filteredList);

        searchField.textProperty().addListener((obs, o, n) -> applyFilters());

        teacherTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, selected) -> {
            if (selected != null) {
                populateForm(selected);
                if (onTeacherSelected != null) {
                    onTeacherSelected.accept(selected);
                }
            }
        });

        tableCard.getChildren().addAll(tableTitle, toolbar, teacherTable);
        root.getItems().addAll(formScroll, tableCard);
    }

    private void handleSave() {

        if (FormHelper.isBlank(registrationNoField)
                || FormHelper.isBlank(firstNameField) || FormHelper.isBlank(surnameField)
                || genderCombo.getValue() == null
                || FormHelper.isBlank(phoneField)) {
            AlertHelper.warn("Incomplete Form", "Fill in TSC No, Staff ID, Full Name, Gender, Phone.");
            return;
        }

        TeacherRow row = new TeacherRow(
                editingTeacherId == null ? 0 : editingTeacherId,
                registrationNoField.getText().trim(),
                firstNameField.getText().trim(),
                secondNameField.getText().trim(),
                surnameField.getText().trim(),
                genderCombo.getValue(),
                dorPicker.getValue(),
                phoneField.getText().trim(),
                emailField.getText().trim(),
                usernameField.getText().trim(),
                passwordField.getText().trim(),
                addressField.getText().trim()
        );

        if (onSaveTeacher != null) {
            onSaveTeacher.accept(row);
        } else {
            if (editingTeacherId == null) {
                masterList.add(new TeacherRow(
                        masterList.size() + 1,
                        row.registration_no(),
                        row.firstName(),
                        row.secondName(),
                        row.surname(),
                        row.gender(),
                        row.date_of_registration(),
                        row.phone(),
                        row.email(),
                        row.username(),
                        row.password(),
                        row.address()
                ));
            } else {
                for (int i = 0; i < masterList.size(); i++) {
                    if (masterList.get(i).id() == editingTeacherId) {
                        masterList.set(i, row);
                        break;
                    }
                }
            }
            resetForm();
        }
    }

    private void handleDelete() {
        TeacherRow selected = teacherTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.warn("No Selection", "Select a teacher from the directory first.");
            return;
        }
        if (AlertHelper.confirm("Delete Teacher", "Remove " + selected.firstName() + " (" + selected.registration_no() + ")?")) {
            if (onDeleteTeacher != null) {
                onDeleteTeacher.accept(selected);
            } else {
                masterList.remove(selected);
                resetForm();
            }
        }
    }

    private void populateForm(TeacherRow t) {
        editingTeacherId = t.id();
        registrationNoField.setEditable(false);
        registrationNoField.setText(t.registration_no());
        firstNameField.setText(t.firstName());
        secondNameField.setText(t.secondName());
        surnameField.setText(t.surname());
        genderCombo.setValue(t.gender());
        phoneField.setText(t.phone());
        emailField.setText(t.email() != null ? t.email() : "");
       addressField.setText(t.address());
    }

    public void resetForm() {
        editingTeacherId = null;
        registrationNoField.setEditable(true);
        FormHelper.clearFields(registrationNoField, firstNameField, secondNameField, surnameField,
                phoneField, emailField, usernameField, passwordField, addressField);
        genderCombo.setValue(null);
        dorPicker.setValue(LocalDate.now());

        teacherTable.getSelectionModel().clearSelection();
    }

    private void applyFilters() {
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();

        filteredList.setPredicate(row -> {

            if (!query.isEmpty()) {
                return
                        (row.registration_no() != null && row.registration_no().toLowerCase().contains(query))
                        || (row.firstName() != null && row.firstName().toLowerCase().contains(query))
                        || (row.secondName() != null && row.secondName().toLowerCase().contains(query))
                        || (row.surname() != null && row.surname().toLowerCase().contains(query))
                        || (row.phone() != null && row.phone().toLowerCase().contains(query))
                        || (row.email() != null && row.email().toLowerCase().contains(query));
            }
            return true;
        });
    }


    public void setTeachers(ObservableList<TeacherRow> teachers) {
        masterList.setAll(teachers);
        applyFilters();
    }

    public void setOnSaveTeacher(Consumer<TeacherRow> onSaveTeacher) {
        this.onSaveTeacher = onSaveTeacher;
    }

    public void setOnDeleteTeacher(Consumer<TeacherRow> onDeleteTeacher) {
        this.onDeleteTeacher = onDeleteTeacher;
    }

    public void setOnTeacherSelected(Consumer<TeacherRow> onTeacherSelected) {
        this.onTeacherSelected = onTeacherSelected;
    }

    public void setOnGenerateNextRegNo(Runnable onGenerateNextRegNo) {
        this.onGenerateNextRegNo = onGenerateNextRegNo;
    }

    public void setNextRegistrationNo(String registrationNo) {
        registrationNoField.setText(registrationNo);
    }

    public Node getRoot() {
        return root;
    }
}