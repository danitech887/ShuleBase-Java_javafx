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
import java.time.temporal.ChronoUnit;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class TeacherLeaveView {
    public record TeacherLeaveRow(
            int id,
            String staffId,
            String teacherName,
            String leaveType,
            LocalDate startDate,
            LocalDate endDate,
            long daysCount,
            String status,
            String notes
    ) {}

    private final SplitPane root;
    private final Label activeTeacherLabel;

    // Form Controls (Left)
    private final ComboBox<String> leaveTypeCombo;
    private final DatePicker startDatePicker;
    private final DatePicker endDatePicker;
    private final Label durationLabel;
    private final ComboBox<String> statusCombo;
    private final TextArea notesArea;

    // Filter & History Table Controls (Right)
    private final ComboBox<String> statusFilterCombo;
    private final TextField searchField;
    private final TableView<TeacherLeaveRow> leaveTable;
    private final ObservableList<TeacherLeaveRow> masterList = FXCollections.observableArrayList();
    private final FilteredList<TeacherLeaveRow> filteredList;

    private String currentStaffId = null;
    private String currentTeacherName = null;
    private Integer editingLeaveId = null;

    private Consumer<TeacherLeaveRow> onSaveLeave;
    private Consumer<TeacherLeaveRow> onDeleteLeave;
    private BiConsumer<TeacherLeaveRow, String> onStatusChanged;

    public TeacherLeaveView() {
        root = new SplitPane();
        root.setDividerPositions(0.35);
        root.setStyle("-fx-background-color: #f8fafc;");

        // ================= LEFT: STAFF LEAVE REQUEST & APPROVAL FORM =================
        VBox formCard = new VBox(11);
        formCard.setPadding(new Insets(16));
        formCard.setStyle("-fx-background-color: white;");

        Label formTitle = new Label("Staff Leave & Approval");
        formTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        activeTeacherLabel = new Label("No teacher selected — pick a teacher in Personal Details");
        activeTeacherLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #475569;");
        activeTeacherLabel.setWrapText(true);

        leaveTypeCombo = new ComboBox<>(FXCollections.observableArrayList(
                "Annual Leave",
                "Sick Leave",
                "Maternity / Paternity Leave",
                "Compassionate Leave",
                "Study / Exam Leave",
                "Official Duty"
        ));
        leaveTypeCombo.setPromptText("Select leave type");

        startDatePicker = new DatePicker(LocalDate.now());
        endDatePicker = new DatePicker(LocalDate.now());

        HBox dateRow = new HBox(10,
                FormHelper.labeledField("Start Date *", startDatePicker),
                FormHelper.labeledField("End Date *", endDatePicker)
        );
        HBox.setHgrow(dateRow.getChildren().get(0), Priority.ALWAYS);
        HBox.setHgrow(dateRow.getChildren().get(1), Priority.ALWAYS);

        durationLabel = new Label("Duration: 1 day");
        durationLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #1d4ed8;");

        startDatePicker.valueProperty().addListener((obs, o, n) -> updateDurationPreview());
        endDatePicker.valueProperty().addListener((obs, o, n) -> updateDurationPreview());

        statusCombo = new ComboBox<>(FXCollections.observableArrayList("Pending", "Approved", "Rejected", "Resumed"));
        statusCombo.setValue("Pending");

        notesArea = new TextArea();
        notesArea.setPromptText("Reason details or handover remarks...");
        notesArea.setPrefRowCount(3);
        notesArea.setWrapText(true);

        Button saveBtn = new Button("Save Leave");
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

        HBox formActions = new HBox(10, saveBtn, clearBtn);
        HBox.setHgrow(saveBtn, Priority.ALWAYS);
        HBox.setHgrow(clearBtn, Priority.ALWAYS);

        formCard.getChildren().addAll(
                formTitle,
                activeTeacherLabel,
                FormHelper.labeledField("Leave Type *", leaveTypeCombo),
                dateRow,
                durationLabel,
                FormHelper.labeledField("Approval Status *", statusCombo),
                FormHelper.labeledField("Notes", notesArea),
                formActions
        );

        ScrollPane formScroll = new ScrollPane(formCard);
        formScroll.setFitToWidth(true);
        formScroll.setStyle("-fx-background-color: white; -fx-border-color: #e2e8f0;");

        // ================= RIGHT: STAFF LEAVE HISTORY & QUICK APPROVAL =================
        VBox historyCard = new VBox(12);
        historyCard.setPadding(new Insets(16));
        historyCard.setStyle("-fx-background-color: white; -fx-border-color: #e2e8f0;");

        Label historyTitle = new Label("Teacher Leave History");
        historyTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        statusFilterCombo = new ComboBox<>(FXCollections.observableArrayList(
                "All Statuses", "Pending", "Approved", "Rejected", "Resumed"
        ));
        statusFilterCombo.setValue("All Statuses");
        statusFilterCombo.setPrefWidth(135);

        searchField = new TextField();
        searchField.setPromptText("Search staff ID, teacher, leave type, or relief teacher...");
        HBox.setHgrow(searchField, Priority.ALWAYS);

        Button approveBtn = new Button("Approve");
        approveBtn.setStyle(
                "-fx-background-color: #dcfce7; -fx-text-fill: #15803d; " +
                        "-fx-font-weight: bold; -fx-padding: 7 11; -fx-background-radius: 6; -fx-cursor: hand;"
        );
        approveBtn.setOnAction(e -> updateSelectedStatus("Approved"));

        Button rejectBtn = new Button("Reject");
        rejectBtn.setStyle(
                "-fx-background-color: #fef3c7; -fx-text-fill: #b45309; " +
                        "-fx-font-weight: bold; -fx-padding: 7 11; -fx-background-radius: 6; -fx-cursor: hand;"
        );
        rejectBtn.setOnAction(e -> updateSelectedStatus("Rejected"));

        Button deleteBtn = new Button("Delete");
        deleteBtn.setStyle(
                "-fx-background-color: #fee2e2; -fx-text-fill: #b91c1c; " +
                        "-fx-font-weight: bold; -fx-padding: 7 11; -fx-background-radius: 6; -fx-cursor: hand;"
        );
        deleteBtn.setOnAction(e -> handleDelete());

        HBox toolbar = new HBox(8, statusFilterCombo, searchField, approveBtn, rejectBtn, deleteBtn);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        leaveTable = new TableView<>();
        TableHelper.configureDefaults(leaveTable);
        VBox.setVgrow(leaveTable, Priority.ALWAYS);

        TableHelper.addColumn(leaveTable, "Staff ID", TeacherLeaveRow::staffId, 100);
        TableHelper.addColumn(leaveTable, "Teacher", TeacherLeaveRow::teacherName, 145);
        TableHelper.addColumn(leaveTable, "Leave Type", TeacherLeaveRow::leaveType, 140);
        TableHelper.addColumn(leaveTable, "Start Date", TeacherLeaveRow::startDate, 95);
        TableHelper.addColumn(leaveTable, "End Date", TeacherLeaveRow::endDate, 95);
        TableHelper.addColumn(leaveTable, "Days", TeacherLeaveRow::daysCount, 55);
        TableHelper.addColumn(leaveTable, "Status", TeacherLeaveRow::status, 85);
        TableHelper.addColumn(leaveTable, "Notes", TeacherLeaveRow::notes, 140);

        filteredList = new FilteredList<>(masterList, row -> true);
        leaveTable.setItems(filteredList);

        statusFilterCombo.valueProperty().addListener((obs, o, n) -> applyFilters());
        searchField.textProperty().addListener((obs, o, n) -> applyFilters());

        leaveTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, selected) -> {
            if (selected != null) {
                populateForm(selected);
            }
        });

        historyCard.getChildren().addAll(historyTitle, toolbar, leaveTable);
        root.getItems().addAll(formScroll, historyCard);
    }

    private void updateDurationPreview() {
        LocalDate start = startDatePicker.getValue();
        LocalDate end = endDatePicker.getValue();
        if (start == null || end == null) {
            durationLabel.setText("Duration: —");
            return;
        }
        if (end.isBefore(start)) {
            durationLabel.setText("Duration: Invalid (End before Start)");
            durationLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #b91c1c;");
            return;
        }
        long days = ChronoUnit.DAYS.between(start, end) + 1;
        durationLabel.setText("Duration: " + days + (days == 1 ? " day" : " days"));
        durationLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #1d4ed8;");
    }

    private void handleSave() {
        if (currentStaffId == null || currentStaffId.isBlank()) {
            AlertHelper.warn("No Teacher Selected", "Select a teacher in Personal Details before recording a leave entry.");
            return;
        }

        LocalDate start = startDatePicker.getValue();
        LocalDate end = endDatePicker.getValue();
        if (leaveTypeCombo.getValue() == null || start == null || end == null || statusCombo.getValue() == null) {
            AlertHelper.warn("Incomplete Form", "Select Leave Type, Start Date, End Date, and Approval Status.");
            return;
        }
        if (end.isBefore(start)) {
            AlertHelper.warn("Invalid Dates", "End date cannot be earlier than start date.");
            return;
        }

        long days = ChronoUnit.DAYS.between(start, end) + 1;
        TeacherLeaveRow row = new TeacherLeaveRow(
                editingLeaveId == null ? 0 : editingLeaveId,
                currentStaffId,
                currentTeacherName != null ? currentTeacherName : "",
                leaveTypeCombo.getValue(),
                start,
                end,
                days,
                statusCombo.getValue(),
                notesArea.getText().trim()
        );

        if (onSaveLeave != null) {
            onSaveLeave.accept(row);
        } else {
            if (editingLeaveId == null) {
                masterList.add(0, new TeacherLeaveRow(
                        masterList.size() + 1,
                        row.staffId(),
                        row.teacherName(),
                        row.leaveType(),
                        row.startDate(),
                        row.endDate(),
                        row.daysCount(),
                        row.status(),
                        row.notes()
                ));
            } else {
                for (int i = 0; i < masterList.size(); i++) {
                    if (masterList.get(i).id() == editingLeaveId) {
                        masterList.set(i, row);
                        break;
                    }
                }
            }
            resetForm();
        }
    }

    private void updateSelectedStatus(String newStatus) {
        TeacherLeaveRow selected = leaveTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.warn("No Selection", "Select a leave record in the table first.");
            return;
        }

        TeacherLeaveRow updated = new TeacherLeaveRow(
                selected.id(),
                selected.staffId(),
                selected.teacherName(),
                selected.leaveType(),
                selected.startDate(),
                selected.endDate(),
                selected.daysCount(),
                newStatus,
                selected.notes()
        );

        if (onStatusChanged != null) {
            onStatusChanged.accept(updated, newStatus);
        } else {
            int idx = masterList.indexOf(selected);
            if (idx >= 0) {
                masterList.set(idx, updated);
            }
            statusCombo.setValue(newStatus);
        }
    }

    private void handleDelete() {
        TeacherLeaveRow selected = leaveTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.warn("No Selection", "Select a leave record to delete.");
            return;
        }
        if (AlertHelper.confirm("Delete Leave Record", "Delete leave entry for " + selected.teacherName() + "?")) {
            if (onDeleteLeave != null) {
                onDeleteLeave.accept(selected);
            } else {
                masterList.remove(selected);
                resetForm();
            }
        }
    }

    private void populateForm(TeacherLeaveRow row) {
        editingLeaveId = row.id();
        leaveTypeCombo.setValue(row.leaveType());
        startDatePicker.setValue(row.startDate());
        endDatePicker.setValue(row.endDate());
        statusCombo.setValue(row.status());
        notesArea.setText(row.notes() != null ? row.notes() : "");
        updateDurationPreview();
    }

    public void resetForm() {
        editingLeaveId = null;
        leaveTypeCombo.setValue(null);
        startDatePicker.setValue(LocalDate.now());
        endDatePicker.setValue(LocalDate.now());
        statusCombo.setValue("Pending");
        notesArea.clear();
        updateDurationPreview();
        leaveTable.getSelectionModel().clearSelection();
    }

    private void applyFilters() {
        String statusFilter = statusFilterCombo.getValue();
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();

        filteredList.setPredicate(row -> {
            if (statusFilter != null && !"All Statuses".equals(statusFilter) && !statusFilter.equalsIgnoreCase(row.status())) {
                return false;
            }
            if (!query.isEmpty()) {
                return (row.staffId() != null && row.staffId().toLowerCase().contains(query))
                        || (row.teacherName() != null && row.teacherName().toLowerCase().contains(query))
                        || (row.leaveType() != null && row.leaveType().toLowerCase().contains(query))
                        || (row.notes() != null && row.notes().toLowerCase().contains(query));
            }
            return true;
        });
    }

    public void setTeacherContext(String staffId, String teacherName, String summaryBanner) {
        this.currentStaffId = staffId;
        this.currentTeacherName = teacherName;
        activeTeacherLabel.setText(summaryBanner);
    }

    public void setLeaveRecords(ObservableList<TeacherLeaveRow> records) {
        masterList.setAll(records);
        applyFilters();
    }

    public void setOnSaveLeave(Consumer<TeacherLeaveRow> onSaveLeave) {
        this.onSaveLeave = onSaveLeave;
    }

    public void setOnDeleteLeave(Consumer<TeacherLeaveRow> onDeleteLeave) {
        this.onDeleteLeave = onDeleteLeave;
    }

    public void setOnStatusChanged(BiConsumer<TeacherLeaveRow, String> onStatusChanged) {
        this.onStatusChanged = onStatusChanged;
    }

    public Node getRoot() {
        return root;
    }
}