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

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class TeacherRoleView {
    public record TeacherRoleRow(
            int id,
            String staffId,
            String teacherName,
            String roleName,
            String gradeName,
            String streamName,
            String learningArea
    ) {}

    private static final List<String> STANDARD_ROLES = List.of(
            "Class Teacher",
            "HOD",
            "Subject Teacher",
            "Games Master"
    );

    private static final List<String> DEFAULT_LEARNING_AREAS = List.of(
            "All Learning Areas",
            "Mathematics",
            "English",
            "Kiswahili",
            "Integrated Science",
            "Social Studies",
            "Agriculture & Nutrition",
            "Pre-Technical Studies",
            "Creative Arts & Sports",
            "Religious Education (CRE)",
            "Life Skills Education"
    );

    private final SplitPane root;
    private final Label activeTeacherLabel;

    // Form Controls (Left)
    private final ComboBox<String> teacherCombo;
    private final ComboBox<String> roleCombo;
    private final ComboBox<String> gradeCombo;
    private final ComboBox<String> streamCombo;
    private final ComboBox<String> learningAreaCombo;

    // Filter & Table Controls (Right)
    private final ComboBox<String> roleFilterCombo;
    private final ComboBox<String> gradeFilterCombo;
    private final TextField searchField;
    private final TableView<TeacherRoleRow> roleTable;
    private final ObservableList<TeacherRoleRow> masterList = FXCollections.observableArrayList();
    private final FilteredList<TeacherRoleRow> filteredList;

    private String currentStaffId = null;
    private String currentTeacherName = null;
    private Integer editingAssignmentId = null;
    private Map<String, String> teacherIdsByOption = Map.of();

    private Consumer<TeacherRoleRow> onSaveAssignment;
    private Consumer<TeacherRoleRow> onDeleteAssignment;

    public TeacherRoleView() {
        root = new SplitPane();
        root.setDividerPositions(0.35);
        root.setStyle("-fx-background-color: #f8fafc;");

        // ================= LEFT: ROLE & CLASS/LEARNING AREA MAPPING FORM =================
        VBox formCard = new VBox(11);
        formCard.setPadding(new Insets(18));
        formCard.setStyle("-fx-background-color: white;");

        Label formTitle = new Label("Role & Teaching Assignment");
        formTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        activeTeacherLabel = new Label("No teacher selected — pick one from the dropdown or Personal Details");
        activeTeacherLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #475569;");
        activeTeacherLabel.setWrapText(true);

        teacherCombo = new ComboBox<>();
        teacherCombo.setEditable(true);
        teacherCombo.setPromptText("Select or type teacher name");
        teacherCombo.setOnAction(e -> syncTeacherFromCombo());

        roleCombo = new ComboBox<>(FXCollections.observableArrayList(STANDARD_ROLES));
        roleCombo.setEditable(true);
        roleCombo.setPromptText("Class Teacher, HOD, Subject Teacher, Games Master");

        gradeCombo = new ComboBox<>(FXCollections.observableArrayList(
                "PP1", "PP2",
                "Grade 1", "Grade 2", "Grade 3",
                "Grade 4", "Grade 5", "Grade 6",
                "Grade 7", "Grade 8", "Grade 9"
        ));
        gradeCombo.setPromptText("Select grade");

        streamCombo = new ComboBox<>(FXCollections.observableArrayList("A", "B", "C"));
        streamCombo.setPromptText("Select stream");

        HBox classRow = new HBox(10,
                FormHelper.labeledField("Grade *", gradeCombo),
                FormHelper.labeledField("Stream *", streamCombo)
        );
        HBox.setHgrow(classRow.getChildren().get(0), Priority.ALWAYS);
        HBox.setHgrow(classRow.getChildren().get(1), Priority.ALWAYS);

        learningAreaCombo = new ComboBox<>(FXCollections.observableArrayList(DEFAULT_LEARNING_AREAS));
        learningAreaCombo.setEditable(true);
        learningAreaCombo.setPromptText("Select or type CBC learning area");

        Button saveBtn = new Button("Save Assignment");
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
                activeTeacherLabel,
                FormHelper.labeledField("Teacher *", teacherCombo),
                FormHelper.labeledField("Role *", roleCombo),
                classRow,
                FormHelper.labeledField("CBC Learning Area *", learningAreaCombo),
                buttonRow
        );

        ScrollPane formScroll = new ScrollPane(formCard);
        formScroll.setFitToWidth(true);
        formScroll.setStyle("-fx-background-color: white; -fx-border-color: #e2e8f0;");

        // ================= RIGHT: ASSIGNMENTS TABLE =================
        VBox tableCard = new VBox(12);
        tableCard.setPadding(new Insets(18));
        tableCard.setStyle("-fx-background-color: white; -fx-border-color: #e2e8f0;");

        Label tableTitle = new Label("Assigned Roles, Classes & Learning Areas");
        tableTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        roleFilterCombo = new ComboBox<>();
        roleFilterCombo.getItems().add("All Roles");
        roleFilterCombo.getItems().addAll(STANDARD_ROLES);
        roleFilterCombo.setValue("All Roles");
        roleFilterCombo.setPrefWidth(145);

        gradeFilterCombo = new ComboBox<>();
        gradeFilterCombo.getItems().add("All Grades");
        gradeFilterCombo.getItems().addAll(gradeCombo.getItems());
        gradeFilterCombo.setValue("All Grades");
        gradeFilterCombo.setPrefWidth(125);

        searchField = new TextField();
        searchField.setPromptText("Search teacher, role, learning area, or stream...");
        HBox.setHgrow(searchField, Priority.ALWAYS);

        Button deleteBtn = new Button("Remove Assignment");
        deleteBtn.setStyle(
                "-fx-background-color: #fee2e2; -fx-text-fill: #b91c1c; " +
                        "-fx-font-weight: bold; -fx-padding: 7 12; -fx-background-radius: 6; -fx-cursor: hand;"
        );
        deleteBtn.setOnAction(e -> handleDelete());

        HBox toolbar = new HBox(10, roleFilterCombo, gradeFilterCombo, searchField, deleteBtn);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        roleTable = new TableView<>();
        TableHelper.configureDefaults(roleTable);
        VBox.setVgrow(roleTable, Priority.ALWAYS);

        TableHelper.addColumn(roleTable, "Teacher", TeacherRoleRow::teacherName, 155);
        TableHelper.addColumn(roleTable, "Role", TeacherRoleRow::roleName, 130);
        TableHelper.addColumn(roleTable, "Class", r -> r.gradeName() + " " + r.streamName(), 95);
        TableHelper.addColumn(roleTable, "Learning Area", TeacherRoleRow::learningArea, 155);

        filteredList = new FilteredList<>(masterList, row -> true);
        roleTable.setItems(filteredList);

        roleFilterCombo.valueProperty().addListener((obs, o, n) -> applyFilters());
        gradeFilterCombo.valueProperty().addListener((obs, o, n) -> applyFilters());
        searchField.textProperty().addListener((obs, o, n) -> applyFilters());

        roleTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, selected) -> {
            if (selected != null) {
                populateForm(selected);
            }
        });

        tableCard.getChildren().addAll(tableTitle, toolbar, roleTable);
        root.getItems().addAll(formScroll, tableCard);
    }

    private void syncTeacherFromCombo() {
        String selected = readComboText(teacherCombo);
        if (!selected.isEmpty()) {
            this.currentTeacherName = selected;
            this.currentStaffId = teacherIdsByOption.get(selected);
        }
    }

    private void handleSave() {
        String teacherName = readComboText(teacherCombo);
        String roleName = readComboText(roleCombo);
        String areaName = readComboText(learningAreaCombo);

        if (teacherName.isEmpty()
                || roleName.isEmpty()
                || gradeCombo.getValue() == null
                || streamCombo.getValue() == null
                || areaName.isEmpty()) {
            AlertHelper.warn("Incomplete Assignment", "Fill in Teacher, Role, Grade, Stream, and CBC Learning Area.");
            return;
        }

        String grade = gradeCombo.getValue();
        String stream = streamCombo.getValue();
        int ignoreId = editingAssignmentId == null ? -1 : editingAssignmentId;

        // Prevent duplicate role+grade+stream+learningArea assignment for the same teacher
        boolean duplicate = masterList.stream().anyMatch(r ->
                r.id() != ignoreId
                        && r.teacherName().equalsIgnoreCase(teacherName)
                        && r.roleName().equalsIgnoreCase(roleName)
                        && r.gradeName().equalsIgnoreCase(grade)
                        && r.streamName().equalsIgnoreCase(stream)
                        && r.learningArea().equalsIgnoreCase(areaName)
        );
        if (duplicate) {
            AlertHelper.warn("Duplicate Assignment", teacherName + " already has " + roleName + " (" + areaName + ") for " + grade + " " + stream + ".");
            return;
        }

        // Warn if a different teacher is already assigned as Class Teacher for the exact same Grade + Stream
        if ("Class Teacher".equalsIgnoreCase(roleName)) {
            boolean classTeacherExists = masterList.stream().anyMatch(r ->
                    r.id() != ignoreId
                            && "Class Teacher".equalsIgnoreCase(r.roleName())
                            && r.gradeName().equalsIgnoreCase(grade)
                            && r.streamName().equalsIgnoreCase(stream)
                            && !r.teacherName().equalsIgnoreCase(teacherName)
            );
            if (classTeacherExists && !AlertHelper.confirm(
                    "Class Teacher Already Assigned",
                    grade + " " + stream + " already has a Class Teacher. Assign " + teacherName + " as well?"
            )) {
                return;
            }
        }

        String staffId = teacherIdsByOption.get(teacherName);
        if (staffId == null && teacherName.equals(currentTeacherName)) {
            staffId = currentStaffId;
        }
        if (staffId == null || staffId.isBlank()) {
            AlertHelper.warn("Teacher roles", "Choose a teacher from the school directory.");
            return;
        }

        TeacherRoleRow row = new TeacherRoleRow(
                editingAssignmentId == null ? 0 : editingAssignmentId,
                staffId,
                teacherName,
                roleName,
                grade,
                stream,
                areaName
        );

        if (onSaveAssignment != null) {
            onSaveAssignment.accept(row);
        } else {
            if (editingAssignmentId == null) {
                masterList.add(new TeacherRoleRow(
                        masterList.size() + 1,
                        row.staffId(),
                        row.teacherName(),
                        row.roleName(),
                        row.gradeName(),
                        row.streamName(),
                        row.learningArea()
                ));
            } else {
                for (int i = 0; i < masterList.size(); i++) {
                    if (masterList.get(i).id() == editingAssignmentId) {
                        masterList.set(i, row);
                        break;
                    }
                }
            }
            resetForm();
        }
    }

    private void handleDelete() {
        TeacherRoleRow selected = roleTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.warn("No Selection", "Select an assignment row to remove.");
            return;
        }
        if (AlertHelper.confirm("Remove Assignment", "Remove " + selected.roleName() + " for " + selected.teacherName() + "?")) {
            if (onDeleteAssignment != null) {
                onDeleteAssignment.accept(selected);
            } else {
                masterList.remove(selected);
                resetForm();
            }
        }
    }

    private void populateForm(TeacherRoleRow row) {
        editingAssignmentId = row.id();
        String option = teacherIdsByOption.entrySet().stream()
                .filter(entry -> entry.getValue().equals(row.staffId()))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(row.teacherName());
        teacherCombo.setValue(option);
        teacherCombo.getEditor().setText(option);
        currentStaffId = row.staffId();
        currentTeacherName = option;
        roleCombo.setValue(row.roleName());
        roleCombo.getEditor().setText(row.roleName());
        gradeCombo.setValue(row.gradeName());
        streamCombo.setValue(row.streamName());
        learningAreaCombo.setValue(row.learningArea());
        learningAreaCombo.getEditor().setText(row.learningArea());
    }

    public void resetForm() {
        editingAssignmentId = null;
        roleCombo.setValue(null);
        roleCombo.getEditor().clear();
        gradeCombo.setValue(null);
        streamCombo.setValue(null);
        learningAreaCombo.setValue(null);
        learningAreaCombo.getEditor().clear();
        roleTable.getSelectionModel().clearSelection();
    }

    private void applyFilters() {
        String roleFilter = roleFilterCombo.getValue();
        String gradeFilter = gradeFilterCombo.getValue();
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();

        filteredList.setPredicate(row -> {
            if (roleFilter != null && !"All Roles".equals(roleFilter) && !roleFilter.equalsIgnoreCase(row.roleName())) {
                return false;
            }
            if (gradeFilter != null && !"All Grades".equals(gradeFilter) && !gradeFilter.equalsIgnoreCase(row.gradeName())) {
                return false;
            }
            if (!query.isEmpty()) {
                return (row.teacherName() != null && row.teacherName().toLowerCase().contains(query))
                        || (row.roleName() != null && row.roleName().toLowerCase().contains(query))
                        || (row.gradeName() != null && row.gradeName().toLowerCase().contains(query))
                        || (row.streamName() != null && row.streamName().toLowerCase().contains(query))
                        || (row.learningArea() != null && row.learningArea().toLowerCase().contains(query));
            }
            return true;
        });
    }

    private String readComboText(ComboBox<String> combo) {
        if (combo.isEditable() && combo.getEditor().getText() != null && !combo.getEditor().getText().isBlank()) {
            return combo.getEditor().getText().trim();
        }
        return combo.getValue() != null ? combo.getValue().trim() : "";
    }

    public void setTeacherContext(String staffId, String teacherName, String summaryBanner) {
        activeTeacherLabel.setText(summaryBanner);
        if (teacherName != null && !teacherName.isBlank()) {
            teacherCombo.setValue(teacherName);
            teacherCombo.getEditor().setText(teacherName);
        }
        this.currentStaffId = staffId;
        this.currentTeacherName = teacherName;
    }

    public void setAvailableTeachers(Map<String, String> teachers) {
        teacherIdsByOption = teachers != null ? Map.copyOf(teachers) : Map.of();
        teacherCombo.setItems(FXCollections.observableArrayList(teacherIdsByOption.keySet()));
    }

    public void setAvailableGradesAndStreams(ObservableList<String> grades, ObservableList<String> streams) {
        gradeCombo.setItems(grades);
        streamCombo.setItems(streams);
        gradeFilterCombo.getItems().setAll("All Grades");
        gradeFilterCombo.getItems().addAll(grades);
        gradeFilterCombo.setValue("All Grades");
    }

    public void setAvailableLearningAreas(ObservableList<String> areas) {
        learningAreaCombo.setItems(areas);
    }

    public void setAssignments(ObservableList<TeacherRoleRow> rows) {
        masterList.setAll(rows);
        applyFilters();
    }

    public void setOnSaveAssignment(Consumer<TeacherRoleRow> onSaveAssignment) {
        this.onSaveAssignment = onSaveAssignment;
    }

    public void setOnDeleteAssignment(Consumer<TeacherRoleRow> onDeleteAssignment) {
        this.onDeleteAssignment = onDeleteAssignment;
    }

    public Node getRoot() {
        return root;
    }
}