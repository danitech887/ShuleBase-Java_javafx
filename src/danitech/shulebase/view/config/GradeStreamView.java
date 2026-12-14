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

import java.util.function.Consumer;

public class GradeStreamView {
    public record GradeStreamRow(
            long id,
            String gradeName,
            String streamName
    ) {}

    private final SplitPane root;

    // Form Controls (Left)
    private final ComboBox<String> gradeCombo;
    private final TextField streamField;

    // Filter & Table Controls (Right)
    private final TextField searchField;
    private final TableView<GradeStreamRow> configTable;
    private final ObservableList<GradeStreamRow> masterList = FXCollections.observableArrayList();
    private final FilteredList<GradeStreamRow> filteredList;

    private Long editingConfigId = null;

    private Consumer<GradeStreamRow> onSaveConfig;
    private Consumer<GradeStreamRow> onDeleteConfig;

    public GradeStreamView() {
        root = new SplitPane();
        root.setDividerPositions(0.35);
        root.setStyle("-fx-background-color: #f8fafc;");

        // ================= LEFT: GRADE & STREAM FORM =================
        VBox formCard = new VBox(12);
        formCard.setPadding(new Insets(18));
        formCard.setStyle("-fx-background-color: white;");

        Label formTitle = new Label("Grade & Stream Configuration");
        formTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        Label formSubtitle = new Label("Configure CBC grade levels and class streams (e.g., Grade 4 - Stream A)");
        formSubtitle.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");
        formSubtitle.setWrapText(true);

        gradeCombo = new ComboBox<>(FXCollections.observableArrayList(
                "PP1", "PP2",
                "Grade 1", "Grade 2", "Grade 3",
                "Grade 4", "Grade 5", "Grade 6",
                "Grade 7", "Grade 8", "Grade 9"
        ));
        gradeCombo.setPromptText("Select grade");

        streamField = new TextField();
        streamField.setPromptText("e.g. A, B, East, North");

        Button saveBtn = new Button("Save Grade & Stream");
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
                FormHelper.labeledField("Grade *", gradeCombo),
                FormHelper.labeledField("Stream Name *", streamField),
                buttonRow
        );

        ScrollPane formScroll = new ScrollPane(formCard);
        formScroll.setFitToWidth(true);
        formScroll.setStyle("-fx-background-color: white; -fx-border-color: #e2e8f0;");

        // ================= RIGHT: CONFIGURED STREAMS TABLE =================
        VBox tableCard = new VBox(12);
        tableCard.setPadding(new Insets(18));
        tableCard.setStyle("-fx-background-color: white; -fx-border-color: #e2e8f0;");

        Label tableTitle = new Label("Configured Grades & Streams");
        tableTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        searchField = new TextField();
        searchField.setPromptText("Search by grade or stream...");
        HBox.setHgrow(searchField, Priority.ALWAYS);

        Button deleteBtn = new Button("Delete Selected");
        deleteBtn.setStyle(
                "-fx-background-color: #fee2e2; -fx-text-fill: #b91c1c; " +
                        "-fx-font-weight: bold; -fx-padding: 7 12; -fx-background-radius: 6; -fx-cursor: hand;"
        );
        deleteBtn.setOnAction(e -> handleDelete());

        HBox toolbar = new HBox(10, searchField, deleteBtn);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        configTable = new TableView<>();
        TableHelper.configureDefaults(configTable);
        VBox.setVgrow(configTable, Priority.ALWAYS);

        TableHelper.addColumn(configTable, "Grade", GradeStreamRow::gradeName, 95);
        TableHelper.addColumn(configTable, "Stream", GradeStreamRow::streamName, 95);

        filteredList = new FilteredList<>(masterList, row -> true);
        configTable.setItems(filteredList);

        searchField.textProperty().addListener((obs, o, n) -> applyFilters());

        configTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, selected) -> {
            if (selected != null) {
                populateForm(selected);
            }
        });

        tableCard.getChildren().addAll(tableTitle, toolbar, configTable);
        root.getItems().addAll(formScroll, tableCard);
    }

    private void handleSave() {
        if (gradeCombo.getValue() == null || FormHelper.isBlank(streamField)) {
            AlertHelper.warn("Incomplete Form", "Select a grade and enter a stream name.");
            return;
        }

        String normalizedStream = streamField.getText().trim().toUpperCase();
        String grade = gradeCombo.getValue();

        // Prevent duplicate Grade + Stream combinations locally
        boolean duplicate = masterList.stream().anyMatch(r ->
                r.id() != (editingConfigId == null ? -1 : editingConfigId)
                        && r.gradeName().equalsIgnoreCase(grade)
                        && r.streamName().equalsIgnoreCase(normalizedStream)
        );
        if (duplicate) {
            AlertHelper.warn("Duplicate Entry", grade + " Stream " + normalizedStream + " already exists.");
            return;
        }

        GradeStreamRow row = new GradeStreamRow(editingConfigId == null ? 0 : editingConfigId,
                grade, normalizedStream);

        if (onSaveConfig != null) {
            onSaveConfig.accept(row);
        } else {
            if (editingConfigId == null) {
                masterList.add(new GradeStreamRow(
                        masterList.size() + 1,
                        row.gradeName(),
                        row.streamName()
                ));
            } else {
                for (int i = 0; i < masterList.size(); i++) {
                    if (masterList.get(i).id() == editingConfigId) {
                        masterList.set(i, row);
                        break;
                    }
                }
            }
            resetForm();
        }
    }

    private void handleDelete() {
        GradeStreamRow selected = configTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.warn("No Selection", "Select a Grade & Stream row to delete.");
            return;
        }
        if (AlertHelper.confirm("Delete Configuration", "Remove " + selected.gradeName() + " - Stream " + selected.streamName() + "?")) {
            if (onDeleteConfig != null) {
                onDeleteConfig.accept(selected);
            } else {
                masterList.remove(selected);
                resetForm();
            }
        }
    }

    private void populateForm(GradeStreamRow row) {
        editingConfigId = row.id();
        gradeCombo.setValue(row.gradeName());
        streamField.setText(row.streamName());
    }

    public void resetForm() {
        editingConfigId = null;
        gradeCombo.setValue(null);
        streamField.clear();
        configTable.getSelectionModel().clearSelection();
    }

    private void applyFilters() {
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();

        filteredList.setPredicate(row -> {
            if (!query.isEmpty()) {
                return row.gradeName().toLowerCase().contains(query)
                        || row.streamName().toLowerCase().contains(query);
            }
            return true;
        });
    }

    public void setConfigurations(ObservableList<GradeStreamRow> configs) {
        masterList.setAll(configs);
        applyFilters();
    }

    public void setOnSaveConfig(Consumer<GradeStreamRow> onSaveConfig) {
        this.onSaveConfig = onSaveConfig;
    }

    public void setOnDeleteConfig(Consumer<GradeStreamRow> onDeleteConfig) {
        this.onDeleteConfig = onDeleteConfig;
    }

    public Node getRoot() {
        return root;
    }
}