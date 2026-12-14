package danitech.shulebase.view.config;

import danitech.shulebase.util.AlertHelper;
import danitech.shulebase.util.FormHelper;
import danitech.shulebase.util.TableHelper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

public final class RegistrationSettingsView {
    public record RegistrationConfigRow(long id, String targetType, String regFormat) {}

    private final SplitPane root;
    private final ComboBox<String> targetCombo;
    private final TextField formatField;
    private final TableView<RegistrationConfigRow> table;
    private final ObservableList<RegistrationConfigRow> rows = FXCollections.observableArrayList();
    private Consumer<RegistrationConfigRow> onSave;

    public RegistrationSettingsView() {
        root = new SplitPane();
        root.setDividerPositions(0.35);

        VBox form = new VBox(12);
        form.setPadding(new Insets(18));
        form.setStyle("-fx-background-color: white;");
        Label title = new Label("Registration Number Formats");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        Label hint = new Label("The configured prefix is followed by the next school-specific number.");
        hint.setWrapText(true);
        targetCombo = new ComboBox<>(FXCollections.observableArrayList("student", "teacher"));
        targetCombo.setValue("student");
        formatField = new TextField();
        formatField.setPromptText("e.g. SCH-2026-STU-");
        Button save = new Button("Save Format");
        save.setMaxWidth(Double.MAX_VALUE);
        save.setOnAction(event -> saveFormat());
        form.getChildren().addAll(title, hint,
                FormHelper.labeledField("Registration target", targetCombo),
                FormHelper.labeledField("Prefix / format", formatField), save);

        VBox listing = new VBox(12);
        listing.setPadding(new Insets(18));
        listing.setStyle("-fx-background-color: white;");
        table = new TableView<>(rows);
        TableHelper.configureDefaults(table);
        TableHelper.addColumn(table, "Target", RegistrationConfigRow::targetType, 150);
        TableHelper.addColumn(table, "Configured Prefix", RegistrationConfigRow::regFormat, 260);
        VBox.setVgrow(table, Priority.ALWAYS);
        table.getSelectionModel().selectedItemProperty().addListener((obs, previous, selected) -> {
            if (selected == null) return;
            targetCombo.setValue(selected.targetType());
            formatField.setText(selected.regFormat());
        });
        listing.getChildren().addAll(new Label("School registration formats"), table);
        root.getItems().addAll(form, listing);
    }

    private void saveFormat() {
        String target = targetCombo.getValue();
        String format = formatField.getText() == null ? "" : formatField.getText().trim();
        if (target == null || format.isBlank()) {
            AlertHelper.warn("Incomplete Form", "Choose a target and enter a registration prefix.");
            return;
        }
        RegistrationConfigRow selected = table.getSelectionModel().getSelectedItem();
        long id = selected != null && selected.targetType().equals(target) ? selected.id() : 0;
        if (onSave != null) onSave.accept(new RegistrationConfigRow(id, target, format));
    }

    public void setConfigurations(ObservableList<RegistrationConfigRow> configurations) {
        rows.setAll(configurations);
    }

    public void setOnSave(Consumer<RegistrationConfigRow> onSave) {
        this.onSave = onSave;
    }

    public Node getRoot() {
        return root;
    }
}
