package danitech.shulebase.view.config;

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

import java.time.Year;
import java.util.function.Consumer;

public class FeeSettingView {
    public record FeeStructureRow(
            int id,
            int academicYear,
            String term,
            String gradeName,
            double tuitionAmount,
            double activityAmount,
            double lunchAmount,
            double assessmentAmount,
            double totalExpectedFee,
            String status
    ) {}

    private final SplitPane root;

    // Form Controls (Left)
    private final ComboBox<Integer> yearCombo;
    private final ComboBox<String> termCombo;
    private final ComboBox<String> gradeCombo;
    private final TextField tuitionField;
    private final TextField activityField;
    private final TextField lunchField;
    private final TextField assessmentField;
    private final Label totalFeePreviewLabel;
    private final ComboBox<String> statusCombo;

    // Filter & Table Controls (Right)
    private final ComboBox<String> termFilterCombo;
    private final ComboBox<String> gradeFilterCombo;
    private final TextField searchField;
    private final TableView<FeeStructureRow> feeTable;
    private final ObservableList<FeeStructureRow> masterList = FXCollections.observableArrayList();
    private final FilteredList<FeeStructureRow> filteredList;

    private Integer editingFeeId = null;

    private Consumer<FeeStructureRow> onSaveFeeStructure;
    private Consumer<FeeStructureRow> onDeleteFeeStructure;

    public FeeSettingView() {
        root = new SplitPane();
        root.setDividerPositions(0.36);
        root.setStyle("-fx-background-color: #f8fafc;");

        // ================= LEFT: TERMLY FEE STRUCTURE FORM =================
        VBox formCard = new VBox(11);
        formCard.setPadding(new Insets(18));
        formCard.setStyle("-fx-background-color: white;");

        Label formTitle = new Label("Termly Fee Configuration");
        formTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        Label formSubtitle = new Label("Define expected termly fee amounts (KES) for each grade level.");
        formSubtitle.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");
        formSubtitle.setWrapText(true);

        int currentYear = Year.now().getValue();
        yearCombo = new ComboBox<>(FXCollections.observableArrayList(
                currentYear - 1, currentYear, currentYear + 1
        ));
        yearCombo.setValue(currentYear);

        termCombo = new ComboBox<>(FXCollections.observableArrayList("Term 1", "Term 2", "Term 3"));
        termCombo.setValue("Term 1");

        HBox yearTermRow = new HBox(10,
                FormHelper.labeledField("Year *", yearCombo),
                FormHelper.labeledField("Term *", termCombo)
        );
        HBox.setHgrow(yearTermRow.getChildren().get(0), Priority.ALWAYS);
        HBox.setHgrow(yearTermRow.getChildren().get(1), Priority.ALWAYS);

        gradeCombo = new ComboBox<>(FXCollections.observableArrayList(
                "PP1", "PP2",
                "Grade 1", "Grade 2", "Grade 3",
                "Grade 4", "Grade 5", "Grade 6",
                "Grade 7", "Grade 8", "Grade 9"
        ));
        gradeCombo.setPromptText("Select grade");

        tuitionField = new TextField("0");
        tuitionField.setPromptText("e.g. 12000");

        activityField = new TextField("0");
        activityField.setPromptText("e.g. 1500");

        lunchField = new TextField("0");
        lunchField.setPromptText("e.g. 4500");

        assessmentField = new TextField("0");
        assessmentField.setPromptText("e.g. 1000");

        HBox componentRow1 = new HBox(10,
                FormHelper.labeledField("Tuition (KES) *", tuitionField),
                FormHelper.labeledField("Activity / Sports", activityField)
        );
        HBox.setHgrow(componentRow1.getChildren().get(0), Priority.ALWAYS);
        HBox.setHgrow(componentRow1.getChildren().get(1), Priority.ALWAYS);

        HBox componentRow2 = new HBox(10,
                FormHelper.labeledField("Lunch / Meals", lunchField),
                FormHelper.labeledField("CBC Assessment", assessmentField)
        );
        HBox.setHgrow(componentRow2.getChildren().get(0), Priority.ALWAYS);
        HBox.setHgrow(componentRow2.getChildren().get(1), Priority.ALWAYS);

        // Live Total Preview Banner
        totalFeePreviewLabel = new Label("Total Expected Fee: KES 0.00");
        totalFeePreviewLabel.setMaxWidth(Double.MAX_VALUE);
        totalFeePreviewLabel.setPadding(new Insets(10, 12, 10, 12));
        totalFeePreviewLabel.setStyle(
                "-fx-background-color: #eff6ff;" +
                        "-fx-text-fill: #1d4ed8;" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-color: #bfdbfe;" +
                        "-fx-border-radius: 6;"
        );

        tuitionField.textProperty().addListener((obs, o, n) -> updateTotalPreview());
        activityField.textProperty().addListener((obs, o, n) -> updateTotalPreview());
        lunchField.textProperty().addListener((obs, o, n) -> updateTotalPreview());
        assessmentField.textProperty().addListener((obs, o, n) -> updateTotalPreview());

        statusCombo = new ComboBox<>(FXCollections.observableArrayList("Active", "Inactive"));
        statusCombo.setValue("Active");

        Button saveBtn = new Button("Save Fee Structure");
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
                yearTermRow,
                FormHelper.labeledField("Grade Level *", gradeCombo),
                componentRow1,
                componentRow2,
                totalFeePreviewLabel,
                FormHelper.labeledField("Status *", statusCombo),
                buttonRow
        );

        ScrollPane formScroll = new ScrollPane(formCard);
        formScroll.setFitToWidth(true);
        formScroll.setStyle("-fx-background-color: white; -fx-border-color: #e2e8f0;");

        // ================= RIGHT: FEE STRUCTURES TABLE =================
        VBox tableCard = new VBox(12);
        tableCard.setPadding(new Insets(18));
        tableCard.setStyle("-fx-background-color: white; -fx-border-color: #e2e8f0;");

        Label tableTitle = new Label("Configured Termly Fee Structures");
        tableTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        termFilterCombo = new ComboBox<>(FXCollections.observableArrayList("All Terms", "Term 1", "Term 2", "Term 3"));
        termFilterCombo.setValue("All Terms");
        termFilterCombo.setPrefWidth(120);

        gradeFilterCombo = new ComboBox<>();
        gradeFilterCombo.getItems().add("All Grades");
        gradeFilterCombo.getItems().addAll(gradeCombo.getItems());
        gradeFilterCombo.setValue("All Grades");
        gradeFilterCombo.setPrefWidth(130);

        searchField = new TextField();
        searchField.setPromptText("Search by grade, term, or year...");
        HBox.setHgrow(searchField, Priority.ALWAYS);

        Button deleteBtn = new Button("Delete Selected");
        deleteBtn.setStyle(
                "-fx-background-color: #fee2e2; -fx-text-fill: #b91c1c; " +
                        "-fx-font-weight: bold; -fx-padding: 7 12; -fx-background-radius: 6; -fx-cursor: hand;"
        );
        deleteBtn.setOnAction(e -> handleDelete());

        HBox toolbar = new HBox(10, termFilterCombo, gradeFilterCombo, searchField, deleteBtn);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        feeTable = new TableView<>();
        TableHelper.configureDefaults(feeTable);
        VBox.setVgrow(feeTable, Priority.ALWAYS);

        TableHelper.addColumn(feeTable, "Year", FeeStructureRow::academicYear, 65);
        TableHelper.addColumn(feeTable, "Term", FeeStructureRow::term, 75);
        TableHelper.addColumn(feeTable, "Grade", FeeStructureRow::gradeName, 85);
        TableHelper.addColumn(feeTable, "Tuition", r -> String.format("%,.0f", r.tuitionAmount()), 85);
        TableHelper.addColumn(feeTable, "Activity", r -> String.format("%,.0f", r.activityAmount()), 80);
        TableHelper.addColumn(feeTable, "Lunch", r -> String.format("%,.0f", r.lunchAmount()), 80);
        TableHelper.addColumn(feeTable, "Assessment", r -> String.format("%,.0f", r.assessmentAmount()), 90);
        TableHelper.addColumn(feeTable, "Total (KES)", r -> String.format("%,.2f", r.totalExpectedFee()), 110);
        TableHelper.addColumn(feeTable, "Status", FeeStructureRow::status, 75);

        filteredList = new FilteredList<>(masterList, row -> true);
        feeTable.setItems(filteredList);

        termFilterCombo.valueProperty().addListener((obs, o, n) -> applyFilters());
        gradeFilterCombo.valueProperty().addListener((obs, o, n) -> applyFilters());
        searchField.textProperty().addListener((obs, o, n) -> applyFilters());

        feeTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, selected) -> {
            if (selected != null) {
                populateForm(selected);
            }
        });

        tableCard.getChildren().addAll(tableTitle, toolbar, feeTable);
        root.getItems().addAll(formScroll, tableCard);
    }

    private void updateTotalPreview() {
        double tuition = parseOrZero(tuitionField.getText());
        double activity = parseOrZero(activityField.getText());
        double lunch = parseOrZero(lunchField.getText());
        double assessment = parseOrZero(assessmentField.getText());
        double total = tuition + activity + lunch + assessment;

        totalFeePreviewLabel.setText(String.format("Total Expected Fee: KES %,.2f", total));
    }

    private double parseOrZero(String raw) {
        Double parsed = FormHelper.parsePositiveDouble(raw);
        return parsed != null ? parsed : 0.0;
    }

    private void handleSave() {
        if (yearCombo.getValue() == null || termCombo.getValue() == null
                || gradeCombo.getValue() == null || statusCombo.getValue() == null) {
            AlertHelper.warn("Incomplete Form", "Please select Academic Year, Term, Grade, and Status.");
            return;
        }

        Double tuition = parseAmountField(tuitionField, "Tuition");
        Double activity = parseAmountField(activityField, "Activity");
        Double lunch = parseAmountField(lunchField, "Lunch");
        Double assessment = parseAmountField(assessmentField, "Assessment");
        if (tuition == null || activity == null || lunch == null || assessment == null) {
            return;
        }

        double total = tuition + activity + lunch + assessment;
        if (total <= 0) {
            AlertHelper.warn("Invalid Fee Amount", "Total expected fee must be greater than KES 0.00.");
            return;
        }

        int year = yearCombo.getValue();
        String term = termCombo.getValue();
        String grade = gradeCombo.getValue();

        boolean duplicate = masterList.stream().anyMatch(r ->
                r.id() != (editingFeeId == null ? -1 : editingFeeId)
                        && r.academicYear() == year
                        && r.term().equalsIgnoreCase(term)
                        && r.gradeName().equalsIgnoreCase(grade)
        );
        if (duplicate) {
            AlertHelper.warn("Duplicate Structure", grade + " fee structure for " + term + " " + year + " already exists.");
            return;
        }

        FeeStructureRow row = new FeeStructureRow(
                editingFeeId == null ? 0 : editingFeeId,
                year,
                term,
                grade,
                tuition,
                activity,
                lunch,
                assessment,
                total,
                statusCombo.getValue()
        );

        if (onSaveFeeStructure != null) {
            onSaveFeeStructure.accept(row);
        } else {
            if (editingFeeId == null) {
                masterList.add(new FeeStructureRow(
                        masterList.size() + 1,
                        row.academicYear(),
                        row.term(),
                        row.gradeName(),
                        row.tuitionAmount(),
                        row.activityAmount(),
                        row.lunchAmount(),
                        row.assessmentAmount(),
                        row.totalExpectedFee(),
                        row.status()
                ));
            } else {
                for (int i = 0; i < masterList.size(); i++) {
                    if (masterList.get(i).id() == editingFeeId) {
                        masterList.set(i, row);
                        break;
                    }
                }
            }
            resetForm();
        }
    }

    private Double parseAmountField(TextField field, String label) {
        String raw = field.getText() == null ? "" : field.getText().trim();
        if (raw.isEmpty()) return 0.0;
        Double val = FormHelper.parsePositiveDouble(raw);
        if (val == null) {
            AlertHelper.warn("Invalid Amount", "Enter a valid non-negative number for " + label + ".");
        }
        return val;
    }

    private void handleDelete() {
        FeeStructureRow selected = feeTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.warn("No Selection", "Select a fee structure row to delete.");
            return;
        }
        if (AlertHelper.confirm("Delete Fee Structure", "Remove " + selected.gradeName() + " (" + selected.term() + " " + selected.academicYear() + ")?")) {
            if (onDeleteFeeStructure != null) {
                onDeleteFeeStructure.accept(selected);
            } else {
                masterList.remove(selected);
                resetForm();
            }
        }
    }

    private void populateForm(FeeStructureRow row) {
        editingFeeId = row.id();
        yearCombo.setValue(row.academicYear());
        termCombo.setValue(row.term());
        gradeCombo.setValue(row.gradeName());
        tuitionField.setText(String.valueOf(row.tuitionAmount()));
        activityField.setText(String.valueOf(row.activityAmount()));
        lunchField.setText(String.valueOf(row.lunchAmount()));
        assessmentField.setText(String.valueOf(row.assessmentAmount()));
        statusCombo.setValue(row.status());
        updateTotalPreview();
    }

    public void resetForm() {
        editingFeeId = null;
        gradeCombo.setValue(null);
        tuitionField.setText("0");
        activityField.setText("0");
        lunchField.setText("0");
        assessmentField.setText("0");
        statusCombo.setValue("Active");
        updateTotalPreview();
        feeTable.getSelectionModel().clearSelection();
    }

    private void applyFilters() {
        String termFilter = termFilterCombo.getValue();
        String gradeFilter = gradeFilterCombo.getValue();
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();

        filteredList.setPredicate(row -> {
            if (termFilter != null && !"All Terms".equals(termFilter) && !termFilter.equalsIgnoreCase(row.term())) {
                return false;
            }
            if (gradeFilter != null && !"All Grades".equals(gradeFilter) && !gradeFilter.equalsIgnoreCase(row.gradeName())) {
                return false;
            }
            if (!query.isEmpty()) {
                return row.gradeName().toLowerCase().contains(query)
                        || row.term().toLowerCase().contains(query)
                        || String.valueOf(row.academicYear()).contains(query);
            }
            return true;
        });
    }

    public void setAvailableGrades(ObservableList<String> grades) {
        gradeCombo.setItems(grades);
        gradeFilterCombo.getItems().setAll("All Grades");
        gradeFilterCombo.getItems().addAll(grades);
        gradeFilterCombo.setValue("All Grades");
    }

    public void setFeeStructures(ObservableList<FeeStructureRow> structures) {
        masterList.setAll(structures);
        applyFilters();
    }

    public void setOnSaveFeeStructure(Consumer<FeeStructureRow> onSaveFeeStructure) {
        this.onSaveFeeStructure = onSaveFeeStructure;
    }

    public void setOnDeleteFeeStructure(Consumer<FeeStructureRow> onDeleteFeeStructure) {
        this.onDeleteFeeStructure = onDeleteFeeStructure;
    }

    public Node getRoot() {
        return root;
    }
}