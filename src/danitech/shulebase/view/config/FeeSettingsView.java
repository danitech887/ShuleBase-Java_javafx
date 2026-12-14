package danitech.shulebase.view.config;

import danitech.shulebase.util.AlertHelper;
import danitech.shulebase.util.TableHelper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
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
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.event.ActionEvent;

import java.math.BigDecimal;
import java.util.function.Consumer;

public final class FeeSettingsView {
    public record GradeFeeRow(long id, String grade, String term, BigDecimal expectedFee) {}
    public record ActivityRow(long id, String grade, String activityName, BigDecimal amount) {}

    private final ObservableList<GradeFeeRow> gradeFees = FXCollections.observableArrayList();
    private final ObservableList<ActivityRow> activities = FXCollections.observableArrayList();
    private final ObservableList<String> grades = FXCollections.observableArrayList();
    private final TabPane root;
    private final TableView<GradeFeeRow> gradeFeeTable = new TableView<>(gradeFees);
    private final TableView<ActivityRow> activityTable = new TableView<>(activities);
    private Consumer<GradeFeeRow> onSaveGradeFee;
    private Consumer<GradeFeeRow> onDeleteGradeFee;
    private Consumer<ActivityRow> onSaveActivity;
    private Consumer<ActivityRow> onDeleteActivity;
    private Dialog<?> activeEditor;

    public FeeSettingsView() {
        TabPane tabs = new TabPane();
        tabs.getTabs().add(new Tab("Term Fees", createGradeFeeTab()));
        tabs.getTabs().add(new Tab("Fee Activities", createActivityTab()));
        tabs.getTabs().forEach(tab -> tab.setClosable(false));
        root = tabs;
    }

    private Node createGradeFeeTab() {
        VBox page = new VBox(12);
        page.setPadding(new Insets(16));
        Button add = new Button("Add Term Fee");
        Button edit = new Button("Edit Selected");
        Button delete = new Button("Delete Selected");
        add.setOnAction(event -> showGradeFeeEditor(null));
        edit.setOnAction(event -> {
            GradeFeeRow selected = gradeFeeTable.getSelectionModel().getSelectedItem();
            if (selected == null) AlertHelper.warn("No Selection", "Select a term fee first.");
            else showGradeFeeEditor(selected);
        });
        delete.setOnAction(event -> {
            GradeFeeRow selected = gradeFeeTable.getSelectionModel().getSelectedItem();
            if (selected == null) AlertHelper.warn("No Selection", "Select a term fee first.");
            else if (AlertHelper.confirm("Delete Term Fee", "Delete " + selected.grade() + " " + selected.term() + "?")
                    && onDeleteGradeFee != null) onDeleteGradeFee.accept(selected);
        });
        HBox actions = new HBox(8, add, edit, delete);
        TableHelper.configureDefaults(gradeFeeTable);
        TableHelper.addColumn(gradeFeeTable, "Grade", GradeFeeRow::grade, 150);
        TableHelper.addColumn(gradeFeeTable, "Term", GradeFeeRow::term, 120);
        TableHelper.addColumn(gradeFeeTable, "Expected Fee (KES)", row -> row.expectedFee().toPlainString(), 200);
        VBox.setVgrow(gradeFeeTable, Priority.ALWAYS);
        page.getChildren().addAll(actions, gradeFeeTable);
        return page;
    }

    private Node createActivityTab() {
        VBox page = new VBox(12);
        page.setPadding(new Insets(16));
        Button add = new Button("Add Activity");
        Button edit = new Button("Edit Selected");
        Button delete = new Button("Delete Selected");
        add.setOnAction(event -> showActivityEditor(null));
        edit.setOnAction(event -> {
            ActivityRow selected = activityTable.getSelectionModel().getSelectedItem();
            if (selected == null) AlertHelper.warn("No Selection", "Select a fee activity first.");
            else showActivityEditor(selected);
        });
        delete.setOnAction(event -> {
            ActivityRow selected = activityTable.getSelectionModel().getSelectedItem();
            if (selected == null) AlertHelper.warn("No Selection", "Select a fee activity first.");
            else if (AlertHelper.confirm("Delete Fee Activity", "Delete " + selected.activityName() + "?")
                    && onDeleteActivity != null) onDeleteActivity.accept(selected);
        });
        HBox actions = new HBox(8, add, edit, delete);
        TableHelper.configureDefaults(activityTable);
        TableHelper.addColumn(activityTable, "Grade", ActivityRow::grade, 150);
        TableHelper.addColumn(activityTable, "Activity", ActivityRow::activityName, 220);
        TableHelper.addColumn(activityTable, "Amount (KES)", row -> row.amount().toPlainString(), 180);
        VBox.setVgrow(activityTable, Priority.ALWAYS);
        page.getChildren().addAll(actions, activityTable);
        return page;
    }

    private void showGradeFeeEditor(GradeFeeRow existing) {
        Dialog<GradeFeeRow> dialog = createDialog(existing == null ? "Add Term Fee" : "Edit Term Fee");
        ComboBox<String> grade = new ComboBox<>(grades);
        grade.setPromptText("Select grade");
        ComboBox<String> term = new ComboBox<>(FXCollections.observableArrayList("Term 1", "Term 2", "Term 3"));
        term.setPromptText("Select term");
        TextField amount = new TextField();
        amount.setPromptText("Expected fee amount");
        if (existing != null) {
            grade.setValue(existing.grade());
            term.setValue(existing.term());
            amount.setText(existing.expectedFee().toPlainString());
        }
        VBox content = new VBox(10, new Label("Grade"), grade, new Label("Term"), term,
                new Label("Expected fee (KES)"), amount);
        configureEditor(dialog, content, event -> {
            BigDecimal fee = parseAmount(amount.getText());
            if (grade.getValue() == null || term.getValue() == null || fee == null) {
                AlertHelper.warn("Invalid Term Fee", "Select a grade and term and enter a non-negative amount.");
                event.consume();
                return;
            }
            if (onSaveGradeFee == null) {
                AlertHelper.error("Term Fees", "Term fee persistence is not configured.");
                event.consume();
                return;
            }
            onSaveGradeFee.accept(new GradeFeeRow(existing == null ? 0 : existing.id(),
                    grade.getValue(), term.getValue(), fee));
            event.consume();
        });
        activeEditor = dialog;
        dialog.show();
    }

    private void showActivityEditor(ActivityRow existing) {
        Dialog<ActivityRow> dialog = createDialog(existing == null ? "Add Fee Activity" : "Edit Fee Activity");
        ComboBox<String> grade = new ComboBox<>(grades);
        grade.setPromptText("Select grade");
        TextField name = new TextField();
        name.setPromptText("Activity name");
        TextField amount = new TextField();
        amount.setPromptText("Amount");
        if (existing != null) {
            grade.setValue(existing.grade());
            name.setText(existing.activityName());
            amount.setText(existing.amount().toPlainString());
        }
        VBox content = new VBox(10, new Label("Grade"), grade, new Label("Activity name"), name,
                new Label("Amount (KES)"), amount);
        configureEditor(dialog, content, event -> {
            BigDecimal fee = parseAmount(amount.getText());
            if (grade.getValue() == null || name.getText().isBlank() || fee == null) {
                AlertHelper.warn("Invalid Fee Activity", "Choose a grade, enter an activity name, and enter a non-negative amount.");
                event.consume();
                return;
            }
            if (onSaveActivity == null) {
                AlertHelper.error("Fee Activities", "Fee activity persistence is not configured.");
                event.consume();
                return;
            }
            onSaveActivity.accept(new ActivityRow(existing == null ? 0 : existing.id(),
                    grade.getValue(), name.getText().trim(), fee));
            event.consume();
        });
        activeEditor = dialog;
        dialog.show();
    }

    private <T> Dialog<T> createDialog(String title) {
        Dialog<T> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setResizable(true);
        dialog.getDialogPane().setPrefWidth(440);
        return dialog;
    }

    private void configureEditor(Dialog<?> dialog, Node content, javafx.event.EventHandler<ActionEvent> saveHandler) {
        DialogPane pane = dialog.getDialogPane();
        pane.setContent(content);
        ButtonType save = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        pane.getButtonTypes().addAll(save, ButtonType.CANCEL);
        Button saveButton = (Button) pane.lookupButton(save);
        saveButton.addEventFilter(ActionEvent.ACTION, saveHandler);
    }

    private static BigDecimal parseAmount(String input) {
        try {
            BigDecimal amount = new BigDecimal(input.trim());
            return amount.signum() < 0 ? null : amount;
        } catch (RuntimeException ex) {
            return null;
        }
    }

    public void finishEditing() {
        if (activeEditor != null) {
            activeEditor.close();
            activeEditor = null;
        }
    }

    public void setAvailableGrades(ObservableList<String> availableGrades) {
        grades.setAll(availableGrades);
    }

    public void setGradeFees(ObservableList<GradeFeeRow> rows) {
        gradeFees.setAll(rows);
    }

    public void setActivities(ObservableList<ActivityRow> rows) {
        activities.setAll(rows);
    }

    public void setOnSaveGradeFee(Consumer<GradeFeeRow> callback) { onSaveGradeFee = callback; }
    public void setOnDeleteGradeFee(Consumer<GradeFeeRow> callback) { onDeleteGradeFee = callback; }
    public void setOnSaveActivity(Consumer<ActivityRow> callback) { onSaveActivity = callback; }
    public void setOnDeleteActivity(Consumer<ActivityRow> callback) { onDeleteActivity = callback; }

    public Node getRoot() {
        return root;
    }
}
