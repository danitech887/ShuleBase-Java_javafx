package danitech.shulebase.view.config;

import danitech.shulebase.util.AlertHelper;
import danitech.shulebase.util.TableHelper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public final class CurriculumSettingsView {
    public record LearningAreaRow(long id, String name, String gradeLevel, String category) {}
    public record StrandRow(long id, String grade, String stream, String subject, String name, String description) {}
    public record SubStrandRow(long id, long strandId, String strandLabel, String name, String description) {}

    private final ObservableList<LearningAreaRow> learningAreas = FXCollections.observableArrayList();
    private final ObservableList<StrandRow> strands = FXCollections.observableArrayList();
    private final ObservableList<SubStrandRow> subStrands = FXCollections.observableArrayList();
    private final ObservableList<String> grades = FXCollections.observableArrayList();
    private final ObservableList<String> streams = FXCollections.observableArrayList();
    private final Map<String, Long> strandIdsByLabel = new LinkedHashMap<>();
    private final TableView<LearningAreaRow> areaTable = new TableView<>(learningAreas);
    private final TableView<StrandRow> strandTable = new TableView<>(strands);
    private final TableView<SubStrandRow> subStrandTable = new TableView<>(subStrands);
    private final TabPane root = new TabPane();
    private Dialog<?> activeEditor;

    private Consumer<LearningAreaRow> onSaveLearningArea;
    private Consumer<LearningAreaRow> onDeleteLearningArea;
    private Consumer<StrandRow> onSaveStrand;
    private Consumer<StrandRow> onDeleteStrand;
    private Consumer<SubStrandRow> onSaveSubStrand;
    private Consumer<SubStrandRow> onDeleteSubStrand;

    public CurriculumSettingsView() {
        root.getTabs().add(new Tab("Learning Areas", buildLearningAreaPage()));
        root.getTabs().add(new Tab("Strands", buildStrandPage()));
        root.getTabs().add(new Tab("Sub-strands", buildSubStrandPage()));
        root.getTabs().forEach(tab -> tab.setClosable(false));
    }

    private Node buildLearningAreaPage() {
        configureTable(areaTable);
        TableHelper.addColumn(areaTable, "Learning Area", LearningAreaRow::name, 220);
        TableHelper.addColumn(areaTable, "Grade Level", LearningAreaRow::gradeLevel, 170);
        TableHelper.addColumn(areaTable, "Category", LearningAreaRow::category, 170);
        Button add = new Button("Add Learning Area");
        Button edit = new Button("Edit Selected");
        Button delete = new Button("Delete Selected");
        add.setOnAction(event -> showLearningAreaDialog(null));
        edit.setOnAction(event -> {
            LearningAreaRow row = areaTable.getSelectionModel().getSelectedItem();
            if (row == null) AlertHelper.warn("No Selection", "Select a learning area first.");
            else showLearningAreaDialog(row);
        });
        delete.setOnAction(event -> deleteRow(areaTable.getSelectionModel().getSelectedItem(),
                "learning area", LearningAreaRow::name, onDeleteLearningArea));
        return page("School Learning Areas", areaTable, add, edit, delete);
    }

    private Node buildStrandPage() {
        configureTable(strandTable);
        TableHelper.addColumn(strandTable, "Grade", StrandRow::grade, 110);
        TableHelper.addColumn(strandTable, "Stream", StrandRow::stream, 100);
        TableHelper.addColumn(strandTable, "Learning Area", StrandRow::subject, 170);
        TableHelper.addColumn(strandTable, "Strand", StrandRow::name, 210);
        Button add = new Button("Add Strand");
        Button edit = new Button("Edit Selected");
        Button delete = new Button("Delete Selected");
        add.setOnAction(event -> showStrandDialog(null));
        edit.setOnAction(event -> {
            StrandRow row = strandTable.getSelectionModel().getSelectedItem();
            if (row == null) AlertHelper.warn("No Selection", "Select a strand first.");
            else showStrandDialog(row);
        });
        delete.setOnAction(event -> deleteRow(strandTable.getSelectionModel().getSelectedItem(),
                "strand", StrandRow::name, onDeleteStrand));
        return page("Curriculum Strands", strandTable, add, edit, delete);
    }

    private Node buildSubStrandPage() {
        configureTable(subStrandTable);
        TableHelper.addColumn(subStrandTable, "Parent Strand", SubStrandRow::strandLabel, 260);
        TableHelper.addColumn(subStrandTable, "Sub-strand", SubStrandRow::name, 230);
        TableHelper.addColumn(subStrandTable, "Description", SubStrandRow::description, 300);
        Button add = new Button("Add Sub-strand");
        Button edit = new Button("Edit Selected");
        Button delete = new Button("Delete Selected");
        add.setOnAction(event -> showSubStrandDialog(null));
        edit.setOnAction(event -> {
            SubStrandRow row = subStrandTable.getSelectionModel().getSelectedItem();
            if (row == null) AlertHelper.warn("No Selection", "Select a sub-strand first.");
            else showSubStrandDialog(row);
        });
        delete.setOnAction(event -> deleteRow(subStrandTable.getSelectionModel().getSelectedItem(),
                "sub-strand", SubStrandRow::name, onDeleteSubStrand));
        return page("Curriculum Sub-strands", subStrandTable, add, edit, delete);
    }

    private Node page(String title, TableView<?> table, Button... actions) {
        Label heading = new Label(title);
        heading.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        HBox toolbar = new HBox(8, actions);
        VBox page = new VBox(12, heading, toolbar, table);
        page.setPadding(new Insets(16));
        VBox.setVgrow(table, Priority.ALWAYS);
        return page;
    }

    private void configureTable(TableView<?> table) {
        TableHelper.configureDefaults(table);
        table.setPlaceholder(new Label("No records to display"));
        table.setMinHeight(240);
    }

    private void showLearningAreaDialog(LearningAreaRow existing) {
        Dialog<Void> dialog = dialog(existing == null ? "Add Learning Area" : "Edit Learning Area");
        TextField name = new TextField(existing == null ? "" : existing.name());
        ComboBox<String> gradeLevel = new ComboBox<>(FXCollections.observableArrayList(
                "Pre-Primary", "Lower Primary", "Upper Primary", "Junior Secondary"));
        gradeLevel.setPromptText("Select grade level");
        if (existing != null) gradeLevel.setValue(existing.gradeLevel());
        ComboBox<String> category = new ComboBox<>(FXCollections.observableArrayList(
                "Languages", "STEM", "Humanities", "Creative Arts", "Life Skills"));
        category.setPromptText("Select category");
        if (existing != null) category.setValue(existing.category());
        VBox content = form("Name *", name, "Grade level *", gradeLevel, "Category *", category);
        configureSave(dialog, content, event -> {
            if (name.getText().isBlank() || gradeLevel.getValue() == null || category.getValue() == null) {
                invalid(event, "Enter the name and select a grade level and category.");
                return;
            }
            if (onSaveLearningArea == null) {
                invalid(event, "Learning-area persistence is not configured.");
                return;
            }
            onSaveLearningArea.accept(new LearningAreaRow(existing == null ? 0 : existing.id(),
                    name.getText().trim(), gradeLevel.getValue(), category.getValue()));
            event.consume();
        });
        show(dialog);
    }

    private void showStrandDialog(StrandRow existing) {
        Dialog<Void> dialog = dialog(existing == null ? "Add Strand" : "Edit Strand");
        ComboBox<String> grade = new ComboBox<>(grades);
        grade.setPromptText("Select grade");
        ComboBox<String> stream = new ComboBox<>(streams);
        stream.setPromptText("Select stream");
        TextField subject = new TextField(existing == null ? "" : existing.subject());
        subject.setPromptText("Learning-area name");
        TextField name = new TextField(existing == null ? "" : existing.name());
        TextArea description = new TextArea(existing == null ? "" : safe(existing.description()));
        description.setPrefRowCount(3);
        if (existing != null) {
            grade.setValue(existing.grade());
            stream.setValue(existing.stream());
        }
        VBox content = form("Grade *", grade, "Stream *", stream, "Learning area *", subject,
                "Strand name *", name, "Description", description);
        configureSave(dialog, content, event -> {
            if (grade.getValue() == null || stream.getValue() == null
                    || subject.getText().isBlank() || name.getText().isBlank()) {
                invalid(event, "Select a grade and stream, and enter the learning area and strand name.");
                return;
            }
            if (onSaveStrand == null) {
                invalid(event, "Strand persistence is not configured.");
                return;
            }
            onSaveStrand.accept(new StrandRow(existing == null ? 0 : existing.id(), grade.getValue(),
                    stream.getValue(), subject.getText().trim(), name.getText().trim(), description.getText().trim()));
            event.consume();
        });
        show(dialog);
    }

    private void showSubStrandDialog(SubStrandRow existing) {
        Dialog<Void> dialog = dialog(existing == null ? "Add Sub-strand" : "Edit Sub-strand");
        ComboBox<String> strand = new ComboBox<>(FXCollections.observableArrayList(strandIdsByLabel.keySet()));
        strand.setPromptText("Select parent strand");
        if (existing != null) strand.setValue(existing.strandLabel());
        TextField name = new TextField(existing == null ? "" : existing.name());
        TextArea description = new TextArea(existing == null ? "" : safe(existing.description()));
        description.setPrefRowCount(3);
        VBox content = form("Parent strand *", strand, "Sub-strand name *", name, "Description", description);
        configureSave(dialog, content, event -> {
            Long strandId = strandIdsByLabel.get(strand.getValue());
            if (strandId == null || name.getText().isBlank()) {
                invalid(event, "Choose a parent strand and enter a sub-strand name.");
                return;
            }
            if (onSaveSubStrand == null) {
                invalid(event, "Sub-strand persistence is not configured.");
                return;
            }
            onSaveSubStrand.accept(new SubStrandRow(existing == null ? 0 : existing.id(), strandId,
                    strand.getValue(), name.getText().trim(), description.getText().trim()));
            event.consume();
        });
        show(dialog);
    }

    private Dialog<Void> dialog(String title) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setResizable(true);
        dialog.getDialogPane().setPrefWidth(480);
        return dialog;
    }

    private VBox form(Object... items) {
        VBox form = new VBox(8);
        form.setPadding(new Insets(12));
        for (int i = 0; i < items.length; i += 2) {
            form.getChildren().add(new Label((String) items[i]));
            form.getChildren().add((Node) items[i + 1]);
        }
        return form;
    }

    private void configureSave(Dialog<Void> dialog, Node content,
                               javafx.event.EventHandler<ActionEvent> handler) {
        DialogPane pane = dialog.getDialogPane();
        pane.setContent(content);
        ButtonType save = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        pane.getButtonTypes().addAll(save, ButtonType.CANCEL);
        ((Button) pane.lookupButton(save)).addEventFilter(ActionEvent.ACTION, handler);
    }

    private void show(Dialog<?> dialog) {
        activeEditor = dialog;
        dialog.show();
    }

    private void invalid(ActionEvent event, String message) {
        AlertHelper.warn("Invalid Curriculum Entry", message);
        event.consume();
    }

    private <T> void deleteRow(T row, String type, java.util.function.Function<T, String> label,
                               Consumer<T> callback) {
        if (row == null) {
            AlertHelper.warn("No Selection", "Select a " + type + " first.");
        } else if (AlertHelper.confirm("Delete " + type, "Delete " + label.apply(row) + "?")
                && callback != null) {
            callback.accept(row);
        }
    }

    private static String safe(String value) { return value == null ? "" : value; }

    public void finishEditing() {
        if (activeEditor != null) {
            activeEditor.close();
            activeEditor = null;
        }
    }

    public void setLearningAreas(List<LearningAreaRow> rows) { learningAreas.setAll(rows); }
    public void setStrands(List<StrandRow> rows) {
        strands.setAll(rows);
        strandIdsByLabel.clear();
        for (StrandRow row : rows) strandIdsByLabel.put(strandLabel(row), row.id());
    }
    public void setSubStrands(List<SubStrandRow> rows) { subStrands.setAll(rows); }
    public void setAvailableGradesAndStreams(List<String> availableGrades, List<String> availableStreams) {
        grades.setAll(availableGrades);
        streams.setAll(availableStreams);
    }
    private static String strandLabel(StrandRow row) {
        return row.grade() + " " + row.stream() + " — " + row.subject() + " / " + row.name();
    }
    public void setOnSaveLearningArea(Consumer<LearningAreaRow> callback) { onSaveLearningArea = callback; }
    public void setOnDeleteLearningArea(Consumer<LearningAreaRow> callback) { onDeleteLearningArea = callback; }
    public void setOnSaveStrand(Consumer<StrandRow> callback) { onSaveStrand = callback; }
    public void setOnDeleteStrand(Consumer<StrandRow> callback) { onDeleteStrand = callback; }
    public void setOnSaveSubStrand(Consumer<SubStrandRow> callback) { onSaveSubStrand = callback; }
    public void setOnDeleteSubStrand(Consumer<SubStrandRow> callback) { onDeleteSubStrand = callback; }
    public Node getRoot() { return root; }
}
