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
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class TeacherAttendanceView {
    public record TeacherAttendanceRow(
            int id,
            String staffId,
            String teacherName,
            LocalDate attendanceDate,
            String term,
            int year,
            String status,
            String checkInTime
    ) {}

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private final VBox root;
    private final Label activeTeacherLabel;

    // Summary Card Labels
    private final Label overallRateValue;
    private final Label presentCountValue;
    private final Label lateCountValue;
    private final Label absentCountValue;

    // Recording Form Controls
    private final DatePicker recordDatePicker;
    private final ComboBox<String> termCombo;
    private final ComboBox<Integer> yearCombo;
    private final ComboBox<String> statusCombo;
    private final TextField checkInField;

    // Date Range & Filter Controls
    private final DatePicker fromDatePicker;
    private final DatePicker toDatePicker;
    private final ComboBox<String> statusFilterCombo;
    private final TextField searchField;

    // Table & Master Data
    private final TableView<TeacherAttendanceRow> attendanceTable;
    private final ObservableList<TeacherAttendanceRow> masterList = FXCollections.observableArrayList();
    private final FilteredList<TeacherAttendanceRow> filteredList;

    private String currentStaffId = null;
    private String currentTeacherName = null;

    private Consumer<TeacherAttendanceRow> onRecordAttendance;
    private Consumer<TeacherAttendanceRow> onDeleteAttendance;
    private BiConsumer<LocalDate, LocalDate> onDateRangeChanged;

    public TeacherAttendanceView() {
        root = new VBox(14);
        root.setPadding(new Insets(16));
        root.setStyle("-fx-background-color: #f8fafc;");

        activeTeacherLabel = new Label("No teacher selected — pick a teacher in Personal Details");
        activeTeacherLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #475569;");

        // --- Summary Cards ---
        overallRateValue = new Label("0.0%");
        presentCountValue = new Label("0");
        lateCountValue = new Label("0");
        absentCountValue = new Label("0");

        VBox overallCard = createSummaryCard("Overall Attendance", overallRateValue, "#0f172a", "#ffffff");
        VBox presentCard = createSummaryCard("Present Days", presentCountValue, "#15803d", "#f0fdf4");
        VBox lateCard = createSummaryCard("Late Arrivals", lateCountValue, "#b45309", "#fffbeb");
        VBox absentCard = createSummaryCard("Total Absentees", absentCountValue, "#b91c1c", "#fef2f2");

        HBox summaryRow = new HBox(12, overallCard, presentCard, lateCard, absentCard);
        HBox.setHgrow(overallCard, Priority.ALWAYS);
        HBox.setHgrow(presentCard, Priority.ALWAYS);
        HBox.setHgrow(lateCard, Priority.ALWAYS);
        HBox.setHgrow(absentCard, Priority.ALWAYS);

        // --- Daily Staff Attendance Recording Card ---
        VBox recordCard = new VBox(10);
        recordCard.setPadding(new Insets(14));
        recordCard.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 8;" +
                        "-fx-border-color: #e2e8f0;" +
                        "-fx-border-radius: 8;"
        );

        Label recordTitle = new Label("Record Staff Daily Attendance");
        recordTitle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        recordDatePicker = new DatePicker(LocalDate.now());
        recordDatePicker.setPrefWidth(140);

        termCombo = new ComboBox<>(FXCollections.observableArrayList("Term 1", "Term 2", "Term 3"));
        termCombo.setValue("Term 1");
        int currentYear = LocalDate.now().getYear();
        yearCombo = new ComboBox<>(FXCollections.observableArrayList(currentYear - 1, currentYear, currentYear + 1));
        yearCombo.setValue(currentYear);

        statusCombo = new ComboBox<>(FXCollections.observableArrayList("Present", "Late", "Absent"));
        statusCombo.setValue("Present");
        statusCombo.setPrefWidth(120);
        statusCombo.setOnAction(e -> handleStatusSelectionDefaults());

        checkInField = new TextField(LocalTime.now().format(TIME_FMT));
        checkInField.setPromptText("HH:mm (e.g. 07:45)");
        checkInField.setPrefWidth(115);

        Button saveBtn = new Button("Save Attendance");
        saveBtn.setStyle(
                "-fx-background-color: #2563eb; -fx-text-fill: white; " +
                        "-fx-font-weight: bold; -fx-padding: 8 14; -fx-background-radius: 6; -fx-cursor: hand;"
        );
        saveBtn.setOnAction(e -> handleSaveAttendance());

        HBox recordFieldsRow = new HBox(10,
                FormHelper.labeledField("Date *", recordDatePicker),
                FormHelper.labeledField("Term *", termCombo),
                FormHelper.labeledField("Year *", yearCombo),
                FormHelper.labeledField("Status *", statusCombo),
                FormHelper.labeledField("Check-In", checkInField)
        );
        recordFieldsRow.setAlignment(Pos.BOTTOM_LEFT);

        HBox recordActionRow = new HBox(10, saveBtn);
        recordActionRow.setAlignment(Pos.CENTER_RIGHT);

        recordCard.getChildren().addAll(recordTitle, recordFieldsRow, recordActionRow);

        // --- Filter Toolbar + Attendance History Table ---
        VBox tableCard = new VBox(12);
        tableCard.setPadding(new Insets(14));
        tableCard.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 8;" +
                        "-fx-border-color: #e2e8f0;" +
                        "-fx-border-radius: 8;"
        );
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        LocalDate today = LocalDate.now();
        fromDatePicker = new DatePicker(today.withDayOfMonth(1));
        fromDatePicker.setPrefWidth(140);

        toDatePicker = new DatePicker(today);
        toDatePicker.setPrefWidth(140);

        statusFilterCombo = new ComboBox<>(FXCollections.observableArrayList("All Statuses", "Present", "Late", "Absent"));
        statusFilterCombo.setValue("All Statuses");
        statusFilterCombo.setPrefWidth(130);

        searchField = new TextField();
        searchField.setPromptText("Search by staff ID, teacher name, or remarks...");
        HBox.setHgrow(searchField, Priority.ALWAYS);

        Button applyFilterBtn = new Button("Filter");
        applyFilterBtn.setStyle(
                "-fx-background-color: #1e293b; -fx-text-fill: white; " +
                        "-fx-font-weight: bold; -fx-padding: 7 12; -fx-background-radius: 6; -fx-cursor: hand;"
        );
        applyFilterBtn.setOnAction(e -> applyFilters());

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

        HBox filterBar = new HBox(10,
                FormHelper.labeledField("From", fromDatePicker),
                FormHelper.labeledField("To", toDatePicker),
                FormHelper.labeledField("Status", statusFilterCombo)
        );
        filterBar.setAlignment(Pos.BOTTOM_LEFT);

        HBox bottomToolbar = new HBox(10, searchField, applyFilterBtn, resetFilterBtn, deleteBtn);
        bottomToolbar.setAlignment(Pos.CENTER_LEFT);

        attendanceTable = new TableView<>();
        TableHelper.configureDefaults(attendanceTable);
        VBox.setVgrow(attendanceTable, Priority.ALWAYS);

        TableHelper.addColumn(attendanceTable, "Date", TeacherAttendanceRow::attendanceDate, 105);
        TableHelper.addColumn(attendanceTable, "Staff ID", TeacherAttendanceRow::staffId, 100);
        TableHelper.addColumn(attendanceTable, "Teacher", TeacherAttendanceRow::teacherName, 160);
        TableHelper.addColumn(attendanceTable, "Term", TeacherAttendanceRow::term, 70);
        TableHelper.addColumn(attendanceTable, "Year", TeacherAttendanceRow::year, 60);
        TableHelper.addColumn(attendanceTable, "Status", TeacherAttendanceRow::status, 85);
        TableHelper.addColumn(attendanceTable, "Check-In", TeacherAttendanceRow::checkInTime, 85);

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

        tableCard.getChildren().addAll(filterBar, bottomToolbar, attendanceTable);
        root.getChildren().addAll(activeTeacherLabel, summaryRow, recordCard, tableCard);
    }

    private VBox createSummaryCard(String title, Label valueLabel, String valueColor, String bgColor) {
        Label titleLbl = new Label(title);
        titleLbl.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #64748b;");

        valueLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + valueColor + ";");

        VBox card = new VBox(6, titleLbl, valueLabel);
        card.setPadding(new Insets(12, 16, 12, 16));
        card.setStyle(
                "-fx-background-color: " + bgColor + ";" +
                        "-fx-background-radius: 8;" +
                        "-fx-border-color: #e2e8f0;" +
                        "-fx-border-radius: 8;"
        );
        return card;
    }

    private void handleStatusSelectionDefaults() {
        String status = statusCombo.getValue();
        if ("Absent".equalsIgnoreCase(status)) {
            checkInField.setText("—");
            checkInField.setDisable(true);
        } else {
            checkInField.setDisable(false);
            if ("—".equals(checkInField.getText()) || checkInField.getText().isBlank()) {
                checkInField.setText(LocalTime.now().format(TIME_FMT));
            }
        }
    }

    private void handleSaveAttendance() {
        if (currentStaffId == null || currentStaffId.isBlank()) {
            AlertHelper.warn("No Teacher Selected", "Select a teacher in Personal Details before recording attendance.");
            return;
        }
        if (recordDatePicker.getValue() == null || termCombo.getValue() == null
                || yearCombo.getValue() == null || statusCombo.getValue() == null) {
            AlertHelper.warn("Missing Fields", "Choose an attendance date, term, year, and status.");
            return;
        }

        String status = statusCombo.getValue();
        String checkIn = "Absent".equalsIgnoreCase(status) ? "—" : checkInField.getText().trim();

        TeacherAttendanceRow row = new TeacherAttendanceRow(
                0,
                currentStaffId,
                currentTeacherName != null ? currentTeacherName : "",
                recordDatePicker.getValue(),
                termCombo.getValue(),
                yearCombo.getValue(),
                status,
                checkIn
        );

        if (onRecordAttendance != null) {
            onRecordAttendance.accept(row);
        } else {
            masterList.add(0, new TeacherAttendanceRow(
                    masterList.size() + 1,
                    row.staffId(),
                    row.teacherName(),
                    row.attendanceDate(),
                    row.term(),
                    row.year(),
                    row.status(),
                    row.checkInTime()
            ));
            recalculateSummaryFromList();
        }
    }

    private void handleDeleteAttendance() {
        TeacherAttendanceRow selected = attendanceTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.warn("No Selection", "Select an attendance row to delete.");
            return;
        }
        if (AlertHelper.confirm("Delete Record", "Delete attendance entry for " + selected.attendanceDate() + "?")) {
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
            LocalDate d = row.attendanceDate();
            if (d != null) {
                if (from != null && d.isBefore(from)) return false;
                if (to != null && d.isAfter(to)) return false;
            }
            if (statusFilter != null && !"All Statuses".equals(statusFilter) && !statusFilter.equalsIgnoreCase(row.status())) {
                return false;
            }
            if (!query.isEmpty()) {
                return (row.staffId() != null && row.staffId().toLowerCase().contains(query))
                        || (row.teacherName() != null && row.teacherName().toLowerCase().contains(query))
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
        int total = 0, present = 0, late = 0, absent = 0;

        for (TeacherAttendanceRow r : masterList) {
            total++;
            if ("Present".equalsIgnoreCase(r.status())) {
                present++;
            } else if ("Late".equalsIgnoreCase(r.status())) {
                late++;
            } else {
                absent++;
            }
        }

        // Count both Present and Late as attended days for overall attendance rate
        int attended = present + late;
        double overallPct = total == 0 ? 0.0 : (attended * 100.0) / total;
        setSummaryMetrics(overallPct, present, late, absent);
    }

    public void setSummaryMetrics(double overallPercent, int presentCount, int lateCount, int absentCount) {
        overallRateValue.setText(String.format("%.1f%%", overallPercent));
        presentCountValue.setText(String.valueOf(presentCount));
        lateCountValue.setText(String.valueOf(lateCount));
        absentCountValue.setText(String.valueOf(absentCount));
    }

    public void setTeacherContext(String staffId, String teacherName, String summaryBanner) {
        this.currentStaffId = staffId;
        this.currentTeacherName = teacherName;
        activeTeacherLabel.setText(summaryBanner);
    }

    public void setAttendanceRecords(ObservableList<TeacherAttendanceRow> records) {
        masterList.setAll(records);
        recalculateSummaryFromList();
        applyFilters();
    }

    public LocalDate getFromDate() {
        return fromDatePicker.getValue();
    }

    public LocalDate getToDate() {
        return toDatePicker.getValue();
    }

    public void setOnRecordAttendance(Consumer<TeacherAttendanceRow> onRecordAttendance) {
        this.onRecordAttendance = onRecordAttendance;
    }

    public void setOnDeleteAttendance(Consumer<TeacherAttendanceRow> onDeleteAttendance) {
        this.onDeleteAttendance = onDeleteAttendance;
    }

    public void setOnDateRangeChanged(BiConsumer<LocalDate, LocalDate> onDateRangeChanged) {
        this.onDateRangeChanged = onDateRangeChanged;
    }

    public Node getRoot() {
        return root;
    }
}