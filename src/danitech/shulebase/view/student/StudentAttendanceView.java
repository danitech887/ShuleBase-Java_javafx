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
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Student daily attendance view aligned with {@code StudentAttendance} ({@code student_attendance}).
 */
public class StudentAttendanceView {
    public record AttendanceRow(
            int id,
            String registrationNo,
            String studentName,
            String gender,
            LocalDate dateOfAttendance,
            String term,
            int year,
            String time,
            String status
    ) {}

    private final VBox root;
    private final Label activeStudentLabel;

    private final Label overallRateValue;
    private final Label maleRateValue;
    private final Label femaleRateValue;
    private final Label absenteesCountValue;

    private final DatePicker fromDatePicker;
    private final DatePicker toDatePicker;
    private final ComboBox<String> statusFilterCombo;
    private final TextField searchField;

    private final DatePicker recordDatePicker;
    private final ComboBox<String> termCombo;
    private final ComboBox<Integer> yearCombo;
    private final ComboBox<String> statusCombo;

    private final TableView<AttendanceRow> attendanceTable;
    private final ObservableList<AttendanceRow> masterList = FXCollections.observableArrayList();
    private final FilteredList<AttendanceRow> filteredList;

    private String currentRegistrationNo = null;
    private String currentStudentName = null;
    private String currentStudentGender = null;

    private Consumer<AttendanceRow> onRecordAttendance;
    private Consumer<AttendanceRow> onDeleteAttendance;
    private BiConsumer<LocalDate, LocalDate> onDateRangeChanged;

    public StudentAttendanceView() {
        root = new VBox(14);
        root.setPadding(new Insets(16));
        root.setStyle("-fx-background-color: #f8fafc;");

        activeStudentLabel = new Label("All students / select a learner in Personal Details");
        activeStudentLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #475569;");

        overallRateValue = new Label("0.0%");
        maleRateValue = new Label("0.0%");
        femaleRateValue = new Label("0.0%");
        absenteesCountValue = new Label("0");

        VBox overallCard = createSummaryCard("Overall Attendance", overallRateValue, "#0f172a", "#ffffff");
        VBox maleCard = createSummaryCard("Male Attendance", maleRateValue, "#1d4ed8", "#eff6ff");
        VBox femaleCard = createSummaryCard("Female Attendance", femaleRateValue, "#be185d", "#fdf2f8");
        VBox absentCard = createSummaryCard("Total Absentees", absenteesCountValue, "#b91c1c", "#fef2f2");

        HBox summaryRow = new HBox(12, overallCard, maleCard, femaleCard, absentCard);
        HBox.setHgrow(overallCard, Priority.ALWAYS);
        HBox.setHgrow(maleCard, Priority.ALWAYS);
        HBox.setHgrow(femaleCard, Priority.ALWAYS);
        HBox.setHgrow(absentCard, Priority.ALWAYS);

        // Record Attendance Bar
        VBox recordCard = new VBox(10);
        recordCard.setPadding(new Insets(14));
        recordCard.setStyle(
                "-fx-background-color: white; -fx-background-radius: 8; " +
                        "-fx-border-color: #e2e8f0; -fx-border-radius: 8;"
        );

        Label recordTitle = new Label("Record Daily Attendance (student_attendance)");
        recordTitle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        recordDatePicker = new DatePicker(LocalDate.now());
        recordDatePicker.setPrefWidth(145);

        termCombo = new ComboBox<>(FXCollections.observableArrayList("Term 1", "Term 2", "Term 3"));
        termCombo.setValue(DateHelper.inferCurrentTerm());
        termCombo.setPrefWidth(115);

        int yr = DateHelper.currentYear();
        yearCombo = new ComboBox<>(FXCollections.observableArrayList(yr - 1, yr, yr + 1));
        yearCombo.setValue(yr);
        yearCombo.setPrefWidth(100);

        statusCombo = new ComboBox<>(FXCollections.observableArrayList("Present", "Absent", "Late"));
        statusCombo.setValue("Present");
        statusCombo.setPrefWidth(120);

        Button saveBtn = new Button("Save Attendance");
        saveBtn.setStyle(
                "-fx-background-color: #2563eb; -fx-text-fill: white; " +
                        "-fx-font-weight: bold; -fx-padding: 8 16; -fx-background-radius: 6; -fx-cursor: hand;"
        );
        saveBtn.setOnAction(e -> handleSaveAttendance());

        HBox recordRow = new HBox(12,
                FormHelper.labeledField("Date *", recordDatePicker),
                FormHelper.labeledField("Term *", termCombo),
                FormHelper.labeledField("Year *", yearCombo),
                FormHelper.labeledField("Status *", statusCombo),
                saveBtn
        );
        recordRow.setAlignment(Pos.BOTTOM_LEFT);

        recordCard.getChildren().addAll(recordTitle, recordRow);

        // Filter Toolbar + Table
        VBox tableCard = new VBox(12);
        tableCard.setPadding(new Insets(14));
        tableCard.setStyle(
                "-fx-background-color: white; -fx-background-radius: 8; " +
                        "-fx-border-color: #e2e8f0; -fx-border-radius: 8;"
        );
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        LocalDate today = LocalDate.now();
        fromDatePicker = new DatePicker(today.withDayOfMonth(1));
        fromDatePicker.setPrefWidth(140);
        toDatePicker = new DatePicker(today);
        toDatePicker.setPrefWidth(140);

        statusFilterCombo = new ComboBox<>(FXCollections.observableArrayList("All Statuses", "Present", "Absent", "Late"));
        statusFilterCombo.setValue("All Statuses");
        statusFilterCombo.setPrefWidth(130);

        searchField = new TextField();
        searchField.setPromptText("Search by reg no, student name, or term...");
        HBox.setHgrow(searchField, Priority.ALWAYS);

        Button resetFilterBtn = new Button("Reset");
        resetFilterBtn.setStyle(
                "-fx-background-color: #e2e8f0; -fx-text-fill: #1e293b; " +
                        "-fx-font-weight: bold; -fx-padding: 7 12; -fx-background-radius: 6; -fx-cursor: hand;"
        );
        resetFilterBtn.setOnAction(e -> resetFilters());

        Button deleteBtn = new Button("Delete Selected");
        deleteBtn.setStyle(
                "-fx-background-color: #fee2e2; -fx-text-fill: #b91c1c; " +
                        "-fx-font-weight: bold; -fx-padding: 7 12; -fx-background-radius: 6; -fx-cursor: hand;"
        );
        deleteBtn.setOnAction(e -> handleDeleteAttendance());

        HBox toolbar = new HBox(10,
                FormHelper.labeledField("From", fromDatePicker),
                FormHelper.labeledField("To", toDatePicker),
                FormHelper.labeledField("Status", statusFilterCombo),
                searchField,
                resetFilterBtn,
                deleteBtn
        );
        toolbar.setAlignment(Pos.BOTTOM_LEFT);

        attendanceTable = new TableView<>();
        TableHelper.configureDefaults(attendanceTable);
        VBox.setVgrow(attendanceTable, Priority.ALWAYS);

        TableHelper.addColumn(attendanceTable, "Date", AttendanceRow::dateOfAttendance, 100);
        TableHelper.addColumn(attendanceTable, "Time", AttendanceRow::time, 70);
        TableHelper.addColumn(attendanceTable, "Reg No", AttendanceRow::registrationNo, 110);
        TableHelper.addColumn(attendanceTable, "Student", AttendanceRow::studentName, 165);
        TableHelper.addColumn(attendanceTable, "Gender", AttendanceRow::gender, 75);
        TableHelper.addColumn(attendanceTable, "Term", AttendanceRow::term, 75);
        TableHelper.addColumn(attendanceTable, "Year", AttendanceRow::year, 60);
        TableHelper.addColumn(attendanceTable, "Status", AttendanceRow::status, 85);

        filteredList = new FilteredList<>(masterList, row -> true);
        attendanceTable.setItems(filteredList);

        searchField.textProperty().addListener((obs, o, n) -> applyFilters());
        statusFilterCombo.valueProperty().addListener((obs, o, n) -> applyFilters());
        fromDatePicker.valueProperty().addListener((obs, o, n) -> {
            applyFilters();
            notifyDateRangeChanged();
        });
        toDatePicker.valueProperty().addListener((obs, o, n) -> {
            applyFilters();
            notifyDateRangeChanged();
        });

        tableCard.getChildren().addAll(toolbar, attendanceTable);
        root.getChildren().addAll(activeStudentLabel, summaryRow, recordCard, tableCard);
    }

    private VBox createSummaryCard(String title, Label valueLabel, String valueColor, String bgColor) {
        Label titleLbl = new Label(title);
        titleLbl.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #64748b;");
        valueLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + valueColor + ";");
        VBox card = new VBox(6, titleLbl, valueLabel);
        card.setPadding(new Insets(12, 16, 12, 16));
        card.setStyle(
                "-fx-background-color: " + bgColor + "; -fx-background-radius: 8; " +
                        "-fx-border-color: #e2e8f0; -fx-border-radius: 8;"
        );
        return card;
    }

    private void handleSaveAttendance() {
        if (currentRegistrationNo == null || currentRegistrationNo.isBlank()) {
            AlertHelper.warn("No Student Selected", "Select a student in Personal Details first.");
            return;
        }
        if (recordDatePicker.getValue() == null || statusCombo.getValue() == null
                || termCombo.getValue() == null || yearCombo.getValue() == null) {
            AlertHelper.warn("Missing Fields", "Choose Date, Term, Year, and Status.");
            return;
        }

        AttendanceRow row = new AttendanceRow(
                0,
                currentRegistrationNo,
                currentStudentName != null ? currentStudentName : "",
                currentStudentGender != null ? currentStudentGender : "",
                recordDatePicker.getValue(),
                termCombo.getValue(),
                yearCombo.getValue(),
                DateHelper.formatTime(java.time.LocalTime.now()),
                statusCombo.getValue()
        );

        if (onRecordAttendance != null) {
            onRecordAttendance.accept(row);
        } else {
            masterList.add(0, row);
            recalculateSummaryFromList();
        }
    }

    private void handleDeleteAttendance() {
        AttendanceRow selected = attendanceTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.warn("No Selection", "Select an attendance row to delete.");
            return;
        }
        if (AlertHelper.confirm("Delete Record", "Delete attendance entry for " + selected.dateOfAttendance() + "?")) {
            if (onDeleteAttendance != null) {
                onDeleteAttendance.accept(selected);
            } else {
                masterList.remove(selected);
                recalculateSummaryFromList();
            }
        }
    }

    private void applyFilters() {
        LocalDate from = fromDatePicker.getValue();
        LocalDate to = toDatePicker.getValue();
        String statusFilter = statusFilterCombo.getValue();
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();

        filteredList.setPredicate(row -> {
            LocalDate d = row.dateOfAttendance();
            if (d != null) {
                if (from != null && d.isBefore(from)) return false;
                if (to != null && d.isAfter(to)) return false;
            }
            if (statusFilter != null && !"All Statuses".equals(statusFilter) && !statusFilter.equalsIgnoreCase(row.status())) {
                return false;
            }
            if (!query.isEmpty()) {
                return (row.registrationNo() != null && row.registrationNo().toLowerCase().contains(query))
                        || (row.studentName() != null && row.studentName().toLowerCase().contains(query))
                        || (row.term() != null && row.term().toLowerCase().contains(query));
            }
            return true;
        });
    }

    private void resetFilters() {
        LocalDate today = LocalDate.now();
        fromDatePicker.setValue(today.withDayOfMonth(1));
        toDatePicker.setValue(today);
        statusFilterCombo.setValue("All Statuses");
        searchField.clear();
        applyFilters();
        notifyDateRangeChanged();
    }

    private void notifyDateRangeChanged() {
        if (onDateRangeChanged != null) {
            onDateRangeChanged.accept(fromDatePicker.getValue(), toDatePicker.getValue());
        }
    }

    private void recalculateSummaryFromList() {
        int total = 0, present = 0, absent = 0;
        int maleTotal = 0, malePresent = 0;
        int femaleTotal = 0, femalePresent = 0;

        for (AttendanceRow r : masterList) {
            total++;
            boolean isPresent = "Present".equalsIgnoreCase(r.status()) || "Late".equalsIgnoreCase(r.status());
            if (isPresent) present++;
            else absent++;

            if ("Male".equalsIgnoreCase(r.gender())) {
                maleTotal++;
                if (isPresent) malePresent++;
            } else if ("Female".equalsIgnoreCase(r.gender())) {
                femaleTotal++;
                if (isPresent) femalePresent++;
            }
        }

        double overallPct = total == 0 ? 0.0 : (present * 100.0) / total;
        double malePct = maleTotal == 0 ? 0.0 : (malePresent * 100.0) / maleTotal;
        double femalePct = femaleTotal == 0 ? 0.0 : (femalePresent * 100.0) / femaleTotal;

        overallRateValue.setText(String.format("%.1f%%", overallPct));
        maleRateValue.setText(String.format("%.1f%%", malePct));
        femaleRateValue.setText(String.format("%.1f%%", femalePct));
        absenteesCountValue.setText(String.valueOf(absent));
    }

    public void setStudentContext(String registrationNo, String studentName, String gender, String summaryBanner) {
        this.currentRegistrationNo = registrationNo;
        this.currentStudentName = studentName;
        this.currentStudentGender = gender;
        activeStudentLabel.setText(summaryBanner);
    }

    public void setAttendanceRecords(ObservableList<AttendanceRow> records) {
        masterList.setAll(records);
        recalculateSummaryFromList();
        applyFilters();
    }

    public LocalDate getFromDate() { return fromDatePicker.getValue(); }
    public LocalDate getToDate() { return toDatePicker.getValue(); }

    public void setOnRecordAttendance(Consumer<AttendanceRow> onRecordAttendance) {
        this.onRecordAttendance = onRecordAttendance;
    }

    public void setOnDeleteAttendance(Consumer<AttendanceRow> onDeleteAttendance) {
        this.onDeleteAttendance = onDeleteAttendance;
    }

    public void setOnDateRangeChanged(BiConsumer<LocalDate, LocalDate> onDateRangeChanged) {
        this.onDateRangeChanged = onDateRangeChanged;
    }

    public Node getRoot() {
        return root;
    }
}
