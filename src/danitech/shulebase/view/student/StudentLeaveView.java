package danitech.shulebase.view.student;

import danitech.shulebase.util.AlertHelper;
import danitech.shulebase.util.DateHelper;
import danitech.shulebase.util.FormHelper;
import danitech.shulebase.util.TableHelper;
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
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Student leave view aligned with {@code LeaveManagement} ({@code student_leave}).
 */
public class StudentLeaveView {
    public record LeaveRow(
            long id,
            String studentId,
            String studentName,
            String target,
            String reason,
            String otherReason,
            String term,
            int year,
            long phone,
            LocalDate dateOfLeave,
            LocalDate returnDate,
            String status
    ) {}

    private final SplitPane root;
    private final Label activeStudentLabel;

    private final ComboBox<String> targetCombo;
    private final ComboBox<String> reasonCombo;
    private final TextField otherReasonField;
    private final ComboBox<String> termCombo;
    private final ComboBox<Integer> yearCombo;
    private final TextField phoneField;
    private final DatePicker dateOfLeavePicker;
    private final DatePicker returnDatePicker;
    private final ComboBox<String> statusCombo;

    private final ComboBox<String> statusFilterCombo;
    private final TextField searchField;
    private final TableView<LeaveRow> leaveTable;
    private final ObservableList<LeaveRow> masterList = FXCollections.observableArrayList();
    private final FilteredList<LeaveRow> filteredList;

    private String currentStudentId = null;
    private String currentStudentName = null;
    private Long editingLeaveId = null;

    private Consumer<LeaveRow> onSaveLeave;
    private Consumer<LeaveRow> onDeleteLeave;
    private BiConsumer<LeaveRow, String> onStatusChanged;

    public StudentLeaveView() {
        root = new SplitPane();
        root.setDividerPositions(0.35);
        root.setStyle("-fx-background-color: #f8fafc;");

        VBox formCard = new VBox(10);
        formCard.setPadding(new Insets(16));
        formCard.setStyle("-fx-background-color: white;");

        Label formTitle = new Label("Student Leave & Exit (student_leave)");
        formTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        activeStudentLabel = new Label("No student selected — pick a learner in Personal Details");
        activeStudentLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #475569;");
        activeStudentLabel.setWrapText(true);

        targetCombo = new ComboBox<>(FXCollections.observableArrayList("Individual", "Class", "School"));
        targetCombo.setValue("Individual");

        reasonCombo = new ComboBox<>(FXCollections.observableArrayList("School Fees", "Medical", "Family", "Other"));
        reasonCombo.setValue("School Fees");

        otherReasonField = new TextField();
        otherReasonField.setPromptText("Specify if reason is Other");

        termCombo = new ComboBox<>(FXCollections.observableArrayList("Term 1", "Term 2", "Term 3"));
        termCombo.setValue(DateHelper.inferCurrentTerm());

        int yr = DateHelper.currentYear();
        yearCombo = new ComboBox<>(FXCollections.observableArrayList(yr - 1, yr, yr + 1));
        yearCombo.setValue(yr);

        HBox termYearRow = new HBox(10, FormHelper.labeledField("Term *", termCombo), FormHelper.labeledField("Year *", yearCombo));
        HBox.setHgrow(termYearRow.getChildren().get(0), Priority.ALWAYS);
        HBox.setHgrow(termYearRow.getChildren().get(1), Priority.ALWAYS);

        phoneField = new TextField();
        phoneField.setPromptText("Guardian phone (digits, e.g. 254712345678)");

        dateOfLeavePicker = new DatePicker(LocalDate.now());
        returnDatePicker = new DatePicker(LocalDate.now());

        HBox dateRow = new HBox(10,
                FormHelper.labeledField("Date of Leave *", dateOfLeavePicker),
                FormHelper.labeledField("Return Date", returnDatePicker)
        );
        HBox.setHgrow(dateRow.getChildren().get(0), Priority.ALWAYS);
        HBox.setHgrow(dateRow.getChildren().get(1), Priority.ALWAYS);

        statusCombo = new ComboBox<>(FXCollections.observableArrayList("Pending", "Approved", "Rejected", "Returned"));
        statusCombo.setValue("Pending");

        Button saveBtn = new Button("Save Leave");
        saveBtn.setMaxWidth(Double.MAX_VALUE);
        saveBtn.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 9 14; -fx-background-radius: 6; -fx-cursor: hand;");
        saveBtn.setOnAction(e -> handleSave());

        Button clearBtn = new Button("Clear / New");
        clearBtn.setMaxWidth(Double.MAX_VALUE);
        clearBtn.setStyle("-fx-background-color: #e2e8f0; -fx-text-fill: #1e293b; -fx-font-weight: bold; -fx-padding: 9 14; -fx-background-radius: 6; -fx-cursor: hand;");
        clearBtn.setOnAction(e -> resetForm());

        HBox formActions = new HBox(10, saveBtn, clearBtn);
        HBox.setHgrow(saveBtn, Priority.ALWAYS);
        HBox.setHgrow(clearBtn, Priority.ALWAYS);

        formCard.getChildren().addAll(
                formTitle,
                activeStudentLabel,
                FormHelper.labeledField("Target", targetCombo),
                FormHelper.labeledField("Reason *", reasonCombo),
                FormHelper.labeledField("Other Reason", otherReasonField),
                termYearRow,
                FormHelper.labeledField("Guardian Phone *", phoneField),
                dateRow,
                FormHelper.labeledField("Status *", statusCombo),
                formActions
        );

        ScrollPane formScroll = new ScrollPane(formCard);
        formScroll.setFitToWidth(true);
        formScroll.setStyle("-fx-background-color: white; -fx-border-color: #e2e8f0;");

        // Right: Table
        VBox historyCard = new VBox(12);
        historyCard.setPadding(new Insets(16));
        historyCard.setStyle("-fx-background-color: white; -fx-border-color: #e2e8f0;");

        Label historyTitle = new Label("Student Leave History");
        historyTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        statusFilterCombo = new ComboBox<>(FXCollections.observableArrayList("All Statuses", "Pending", "Approved", "Rejected", "Returned"));
        statusFilterCombo.setValue("All Statuses");
        statusFilterCombo.setPrefWidth(130);

        searchField = new TextField();
        searchField.setPromptText("Search reg no, student, reason, or term...");
        HBox.setHgrow(searchField, Priority.ALWAYS);

        Button approveBtn = new Button("Approve");
        approveBtn.setStyle("-fx-background-color: #dcfce7; -fx-text-fill: #15803d; -fx-font-weight: bold; -fx-padding: 7 11; -fx-background-radius: 6; -fx-cursor: hand;");
        approveBtn.setOnAction(e -> updateSelectedStatus("Approved"));

        Button rejectBtn = new Button("Reject");
        rejectBtn.setStyle("-fx-background-color: #fef3c7; -fx-text-fill: #b45309; -fx-font-weight: bold; -fx-padding: 7 11; -fx-background-radius: 6; -fx-cursor: hand;");
        rejectBtn.setOnAction(e -> updateSelectedStatus("Rejected"));

        Button deleteBtn = new Button("Delete");
        deleteBtn.setStyle("-fx-background-color: #fee2e2; -fx-text-fill: #b91c1c; -fx-font-weight: bold; -fx-padding: 7 11; -fx-background-radius: 6; -fx-cursor: hand;");
        deleteBtn.setOnAction(e -> handleDelete());

        HBox toolbar = new HBox(8, statusFilterCombo, searchField, approveBtn, rejectBtn, deleteBtn);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        leaveTable = new TableView<>();
        TableHelper.configureDefaults(leaveTable);
        VBox.setVgrow(leaveTable, Priority.ALWAYS);

        TableHelper.addColumn(leaveTable, "Reg No", LeaveRow::studentId, 100);
        TableHelper.addColumn(leaveTable, "Student", LeaveRow::studentName, 140);
        TableHelper.addColumn(leaveTable, "Reason", LeaveRow::reason, 105);
        TableHelper.addColumn(leaveTable, "Other Reason", LeaveRow::otherReason, 110);
        TableHelper.addColumn(leaveTable, "Term", LeaveRow::term, 70);
        TableHelper.addColumn(leaveTable, "Leave Date", LeaveRow::dateOfLeave, 95);
        TableHelper.addColumn(leaveTable, "Return Date", LeaveRow::returnDate, 95);
        TableHelper.addColumn(leaveTable, "Phone", LeaveRow::phone, 105);
        TableHelper.addColumn(leaveTable, "Status", LeaveRow::status, 85);

        filteredList = new FilteredList<>(masterList, row -> true);
        leaveTable.setItems(filteredList);

        statusFilterCombo.valueProperty().addListener((obs, o, n) -> applyFilters());
        searchField.textProperty().addListener((obs, o, n) -> applyFilters());

        leaveTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, selected) -> {
            if (selected != null) populateForm(selected);
        });

        historyCard.getChildren().addAll(historyTitle, toolbar, leaveTable);
        root.getItems().addAll(formScroll, historyCard);
    }

    private void handleSave() {
        if (currentStudentId == null || currentStudentId.isBlank()) {
            AlertHelper.warn("No Student Selected", "Select a student in Personal Details first.");
            return;
        }
        if (reasonCombo.getValue() == null || dateOfLeavePicker.getValue() == null
                || termCombo.getValue() == null || yearCombo.getValue() == null) {
            AlertHelper.warn("Incomplete Form", "Fill in Reason, Term, Year, and Date of Leave.");
            return;
        }
        long phoneVal;
        try {
            String digits = phoneField.getText().replaceAll("[^0-9]", "");
            phoneVal = digits.isEmpty() ? 0L : Long.parseLong(digits);
        } catch (NumberFormatException e) {
            AlertHelper.warn("Invalid Phone", "Enter numeric digits for guardian phone.");
            return;
        }

        LeaveRow row = new LeaveRow(
                editingLeaveId == null ? 0 : editingLeaveId,
                currentStudentId,
                currentStudentName != null ? currentStudentName : "",
                targetCombo.getValue(),
                reasonCombo.getValue(),
                otherReasonField.getText().trim(),
                termCombo.getValue(),
                yearCombo.getValue(),
                phoneVal,
                dateOfLeavePicker.getValue(),
                returnDatePicker.getValue(),
                statusCombo.getValue()
        );

        if (onSaveLeave != null) {
            onSaveLeave.accept(row);
        } else {
            masterList.add(0, row);
            resetForm();
        }
    }

    private void updateSelectedStatus(String newStatus) {
        LeaveRow selected = leaveTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.warn("No Selection", "Select a leave record first.");
            return;
        }
        if (onStatusChanged != null) {
            onStatusChanged.accept(selected, newStatus);
        }
    }

    private void handleDelete() {
        LeaveRow selected = leaveTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.warn("No Selection", "Select a leave record to delete.");
            return;
        }
        if (AlertHelper.confirm("Delete Leave", "Delete leave entry for " + selected.studentName() + "?")) {
            if (onDeleteLeave != null) onDeleteLeave.accept(selected);
        }
    }

    private void populateForm(LeaveRow row) {
        editingLeaveId = row.id();
        targetCombo.setValue(row.target());
        reasonCombo.setValue(row.reason());
        otherReasonField.setText(row.otherReason() != null ? row.otherReason() : "");
        termCombo.setValue(row.term());
        yearCombo.setValue(row.year());
        phoneField.setText(String.valueOf(row.phone()));
        dateOfLeavePicker.setValue(row.dateOfLeave());
        returnDatePicker.setValue(row.returnDate());
        statusCombo.setValue(row.status());
    }

    public void resetForm() {
        editingLeaveId = null;
        otherReasonField.clear();
        dateOfLeavePicker.setValue(LocalDate.now());
        returnDatePicker.setValue(LocalDate.now());
        statusCombo.setValue("Pending");
        leaveTable.getSelectionModel().clearSelection();
    }

    private void applyFilters() {
        String sf = statusFilterCombo.getValue();
        String q = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        filteredList.setPredicate(r -> {
            if (sf != null && !"All Statuses".equals(sf) && !sf.equalsIgnoreCase(r.status())) return false;
            if (!q.isEmpty()) {
                return (r.studentId() != null && r.studentId().toLowerCase().contains(q))
                        || (r.studentName() != null && r.studentName().toLowerCase().contains(q))
                        || (r.reason() != null && r.reason().toLowerCase().contains(q))
                        || (r.otherReason() != null && r.otherReason().toLowerCase().contains(q));
            }
            return true;
        });
    }

    public void setStudentContext(String registrationNo, String studentName, String defaultPhone, String summaryBanner) {
        this.currentStudentId = registrationNo;
        this.currentStudentName = studentName;
        if (defaultPhone != null && !defaultPhone.isBlank()) {
            phoneField.setText(defaultPhone.replaceAll("[^0-9]", ""));
        }
        activeStudentLabel.setText(summaryBanner);
    }

    public void setLeaveRecords(ObservableList<LeaveRow> records) {
        masterList.setAll(records);
        applyFilters();
    }

    public void setOnSaveLeave(Consumer<LeaveRow> onSaveLeave) { this.onSaveLeave = onSaveLeave; }
    public void setOnDeleteLeave(Consumer<LeaveRow> onDeleteLeave) { this.onDeleteLeave = onDeleteLeave; }
    public void setOnStatusChanged(BiConsumer<LeaveRow, String> onStatusChanged) { this.onStatusChanged = onStatusChanged; }
    public Node getRoot() { return root; }
}
