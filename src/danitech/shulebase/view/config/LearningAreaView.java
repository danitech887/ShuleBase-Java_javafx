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

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class LearningAreaView {
    public record LearningAreaRow(
            int id,
            String levelCategory,
            String subjectCategory,
            String learningAreaName,
            String strandName,
            String subStrandName,
            String status
    ) {}

    private static final List<String> LEVEL_OPTIONS = List.of(
            "Pre-Primary",
            "Lower Primary",
            "Upper Primary",
            "Junior Secondary"
    );

    private static final List<String> CATEGORY_OPTIONS = List.of(
            "Languages",
            "STEM",
            "Humanities",
            "Creative Arts",
            "Life Skills"
    );

    private static final Map<String, List<String>> CATEGORY_PRESETS = Map.of(
            "Languages", List.of("English", "Kiswahili", "Indigenous Language", "Kenya Sign Language", "Foreign Language"),
            "STEM", List.of("Mathematics", "Integrated Science", "Environmental Activities", "Pre-Technical Studies", "Agriculture & Nutrition", "Computer Science"),
            "Humanities", List.of("Social Studies", "Religious Education (CRE)", "Religious Education (IRE)", "Religious Education (HRE)"),
            "Creative Arts", List.of("Creative Arts & Sports", "Music", "Art & Craft", "Physical & Health Education"),
            "Life Skills", List.of("Life Skills Education", "Pastoral Programme of Instruction (PPI)", "Guidance & Counseling")
    );

    private final SplitPane root;

    // Form Controls (Left)
    private final ComboBox<String> levelCombo;
    private final ComboBox<String> categoryCombo;
    private final ComboBox<String> learningAreaCombo;
    private final TextField strandField;
    private final TextField subStrandField;
    private final ComboBox<String> statusCombo;

    // Filter & Table Controls (Right)
    private final ComboBox<String> levelFilterCombo;
    private final ComboBox<String> categoryFilterCombo;
    private final TextField searchField;
    private final TableView<LearningAreaRow> curriculumTable;
    private final ObservableList<LearningAreaRow> masterList = FXCollections.observableArrayList();
    private final FilteredList<LearningAreaRow> filteredList;

    private Integer editingId = null;

    private Consumer<LearningAreaRow> onSaveLearningArea;
    private Consumer<LearningAreaRow> onDeleteLearningArea;

    public LearningAreaView() {
        root = new SplitPane();
        root.setDividerPositions(0.36);
        root.setStyle("-fx-background-color: #f8fafc;");

        // ================= LEFT: CBC CURRICULUM ENTRY FORM =================
        VBox formCard = new VBox(11);
        formCard.setPadding(new Insets(18));
        formCard.setStyle("-fx-background-color: white;");

        Label formTitle = new Label("CBC Learning Areas & Strands");
        formTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        Label formSubtitle = new Label("Configure CBC levels, subject categories, learning areas, strands, and sub-strands.");
        formSubtitle.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");
        formSubtitle.setWrapText(true);

        levelCombo = new ComboBox<>(FXCollections.observableArrayList(LEVEL_OPTIONS));
        levelCombo.setPromptText("Select CBC level");

        categoryCombo = new ComboBox<>(FXCollections.observableArrayList(CATEGORY_OPTIONS));
        categoryCombo.setPromptText("Select category");
        categoryCombo.setOnAction(e -> populateLearningAreaPresets());

        learningAreaCombo = new ComboBox<>();
        learningAreaCombo.setEditable(true);
        learningAreaCombo.setPromptText("Pick preset or type learning area");

        strandField = new TextField();
        strandField.setPromptText("e.g. Numbers, Listening & Speaking");

        subStrandField = new TextField();
        subStrandField.setPromptText("e.g. Whole Numbers, Reading Fluency");

        statusCombo = new ComboBox<>(FXCollections.observableArrayList("Active", "Inactive"));
        statusCombo.setValue("Active");

        Button saveBtn = new Button("Save Curriculum Item");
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
                FormHelper.labeledField("CBC Level *", levelCombo),
                FormHelper.labeledField("Category *", categoryCombo),
                FormHelper.labeledField("Learning Area *", learningAreaCombo),
                FormHelper.labeledField("Strand *", strandField),
                FormHelper.labeledField("Sub-Strand *", subStrandField),
                FormHelper.labeledField("Status *", statusCombo),
                buttonRow
        );

        ScrollPane formScroll = new ScrollPane(formCard);
        formScroll.setFitToWidth(true);
        formScroll.setStyle("-fx-background-color: white; -fx-border-color: #e2e8f0;");

        // ================= RIGHT: CONFIGURED LEARNING AREAS TABLE =================
        VBox tableCard = new VBox(12);
        tableCard.setPadding(new Insets(18));
        tableCard.setStyle("-fx-background-color: white; -fx-border-color: #e2e8f0;");

        Label tableTitle = new Label("Configured CBC Curriculum Structure");
        tableTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        levelFilterCombo = new ComboBox<>();
        levelFilterCombo.getItems().add("All Levels");
        levelFilterCombo.getItems().addAll(LEVEL_OPTIONS);
        levelFilterCombo.setValue("All Levels");
        levelFilterCombo.setPrefWidth(145);

        categoryFilterCombo = new ComboBox<>();
        categoryFilterCombo.getItems().add("All Categories");
        categoryFilterCombo.getItems().addAll(CATEGORY_OPTIONS);
        categoryFilterCombo.setValue("All Categories");
        categoryFilterCombo.setPrefWidth(145);

        searchField = new TextField();
        searchField.setPromptText("Search learning area, strand, or sub-strand...");
        HBox.setHgrow(searchField, Priority.ALWAYS);

        Button deleteBtn = new Button("Delete Selected");
        deleteBtn.setStyle(
                "-fx-background-color: #fee2e2; -fx-text-fill: #b91c1c; " +
                        "-fx-font-weight: bold; -fx-padding: 7 12; -fx-background-radius: 6; -fx-cursor: hand;"
        );
        deleteBtn.setOnAction(e -> handleDelete());

        HBox toolbar = new HBox(10, levelFilterCombo, categoryFilterCombo, searchField, deleteBtn);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        curriculumTable = new TableView<>();
        TableHelper.configureDefaults(curriculumTable);
        VBox.setVgrow(curriculumTable, Priority.ALWAYS);

        TableHelper.addColumn(curriculumTable, "CBC Level", LearningAreaRow::levelCategory, 125);
        TableHelper.addColumn(curriculumTable, "Category", LearningAreaRow::subjectCategory, 110);
        TableHelper.addColumn(curriculumTable, "Learning Area", LearningAreaRow::learningAreaName, 150);
        TableHelper.addColumn(curriculumTable, "Strand", LearningAreaRow::strandName, 140);
        TableHelper.addColumn(curriculumTable, "Sub-Strand", LearningAreaRow::subStrandName, 150);
        TableHelper.addColumn(curriculumTable, "Status", LearningAreaRow::status, 75);

        filteredList = new FilteredList<>(masterList, row -> true);
        curriculumTable.setItems(filteredList);

        levelFilterCombo.valueProperty().addListener((obs, o, n) -> applyFilters());
        categoryFilterCombo.valueProperty().addListener((obs, o, n) -> applyFilters());
        searchField.textProperty().addListener((obs, o, n) -> applyFilters());

        curriculumTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, selected) -> {
            if (selected != null) {
                populateForm(selected);
            }
        });

        tableCard.getChildren().addAll(tableTitle, toolbar, curriculumTable);
        root.getItems().addAll(formScroll, tableCard);
    }

    private void populateLearningAreaPresets() {
        String category = categoryCombo.getValue();
        if (category == null) return;

        String currentText = learningAreaCombo.getEditor().getText();
        List<String> presets = CATEGORY_PRESETS.getOrDefault(category, List.of());
        learningAreaCombo.setItems(FXCollections.observableArrayList(presets));
        if (currentText != null && !currentText.isBlank()) {
            learningAreaCombo.getEditor().setText(currentText);
        }
    }

    private void handleSave() {
        String areaText = learningAreaCombo.getEditor().getText();
        if (areaText == null || areaText.isBlank()) {
            areaText = learningAreaCombo.getValue();
        }

        if (levelCombo.getValue() == null
                || categoryCombo.getValue() == null
                || areaText == null || areaText.trim().isEmpty()
                || FormHelper.isBlank(strandField)
                || FormHelper.isBlank(subStrandField)
                || statusCombo.getValue() == null) {
            AlertHelper.warn("Incomplete Form", "Fill in CBC Level, Category, Learning Area, Strand, Sub-Strand, and Status.");
            return;
        }

        String level = levelCombo.getValue();
        String category = categoryCombo.getValue();
        String area = areaText.trim();
        String strand = strandField.getText().trim();
        String subStrand = subStrandField.getText().trim();

        boolean duplicate = masterList.stream().anyMatch(r ->
                r.id() != (editingId == null ? -1 : editingId)
                        && r.levelCategory().equalsIgnoreCase(level)
                        && r.learningAreaName().equalsIgnoreCase(area)
                        && r.strandName().equalsIgnoreCase(strand)
                        && r.subStrandName().equalsIgnoreCase(subStrand)
        );
        if (duplicate) {
            AlertHelper.warn("Duplicate Entry", area + " -> " + strand + " -> " + subStrand + " already exists for " + level + ".");
            return;
        }

        LearningAreaRow row = new LearningAreaRow(
                editingId == null ? 0 : editingId,
                level,
                category,
                area,
                strand,
                subStrand,
                statusCombo.getValue()
        );

        if (onSaveLearningArea != null) {
            onSaveLearningArea.accept(row);
        } else {
            if (editingId == null) {
                masterList.add(new LearningAreaRow(
                        masterList.size() + 1,
                        row.levelCategory(),
                        row.subjectCategory(),
                        row.learningAreaName(),
                        row.strandName(),
                        row.subStrandName(),
                        row.status()
                ));
            } else {
                for (int i = 0; i < masterList.size(); i++) {
                    if (masterList.get(i).id() == editingId) {
                        masterList.set(i, row);
                        break;
                    }
                }
            }
            resetForm();
        }
    }

    private void handleDelete() {
        LearningAreaRow selected = curriculumTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.warn("No Selection", "Select a learning area / sub-strand row to delete.");
            return;
        }
        if (AlertHelper.confirm("Delete Curriculum Item", "Remove " + selected.learningAreaName() + " (" + selected.subStrandName() + ")?")) {
            if (onDeleteLearningArea != null) {
                onDeleteLearningArea.accept(selected);
            } else {
                masterList.remove(selected);
                resetForm();
            }
        }
    }

    private void populateForm(LearningAreaRow row) {
        editingId = row.id();
        levelCombo.setValue(row.levelCategory());
        categoryCombo.setValue(row.subjectCategory());
        populateLearningAreaPresets();
        learningAreaCombo.setValue(row.learningAreaName());
        learningAreaCombo.getEditor().setText(row.learningAreaName());
        strandField.setText(row.strandName());
        subStrandField.setText(row.subStrandName());
        statusCombo.setValue(row.status());
    }

    public void resetForm() {
        editingId = null;
        levelCombo.setValue(null);
        categoryCombo.setValue(null);
        learningAreaCombo.getItems().clear();
        learningAreaCombo.setValue(null);
        learningAreaCombo.getEditor().clear();
        FormHelper.clearFields(strandField, subStrandField);
        statusCombo.setValue("Active");
        curriculumTable.getSelectionModel().clearSelection();
    }

    private void applyFilters() {
        String levelFilter = levelFilterCombo.getValue();
        String categoryFilter = categoryFilterCombo.getValue();
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();

        filteredList.setPredicate(row -> {
            if (levelFilter != null && !"All Levels".equals(levelFilter) && !levelFilter.equalsIgnoreCase(row.levelCategory())) {
                return false;
            }
            if (categoryFilter != null && !"All Categories".equals(categoryFilter) && !categoryFilter.equalsIgnoreCase(row.subjectCategory())) {
                return false;
            }
            if (!query.isEmpty()) {
                return row.learningAreaName().toLowerCase().contains(query)
                        || row.strandName().toLowerCase().contains(query)
                        || row.subStrandName().toLowerCase().contains(query)
                        || row.subjectCategory().toLowerCase().contains(query);
            }
            return true;
        });
    }

    public void setLearningAreas(ObservableList<LearningAreaRow> items) {
        masterList.setAll(items);
        applyFilters();
    }

    public void setOnSaveLearningArea(Consumer<LearningAreaRow> onSaveLearningArea) {
        this.onSaveLearningArea = onSaveLearningArea;
    }

    public void setOnDeleteLearningArea(Consumer<LearningAreaRow> onDeleteLearningArea) {
        this.onDeleteLearningArea = onDeleteLearningArea;
    }

    public Node getRoot() {
        return root;
    }
}