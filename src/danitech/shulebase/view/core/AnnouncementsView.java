package danitech.shulebase.view.core;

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
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDateTime;
import java.util.function.Consumer;

public final class AnnouncementsView {
    public record AnnouncementRow(
            long id,
            String title,
            String content,
            String audience,
            LocalDateTime createdAt
    ) {}

    private final TextField titleField;
    private final TextArea contentArea;
    private final ComboBox<String> audienceCombo;
    private final SplitPane root;
    private final TableView<AnnouncementRow> table;
    private final ObservableList<AnnouncementRow> rows = FXCollections.observableArrayList();
    private Consumer<AnnouncementRow> onCreate;
    private Consumer<AnnouncementRow> onDelete;

    public AnnouncementsView() {
        root = new SplitPane();
        root.setDividerPositions(0.35);

        VBox form = new VBox(12);
        form.setPadding(new Insets(18));
        form.setStyle("-fx-background-color: white;");
        titleField = new TextField();
        titleField.setPromptText("Announcement title");
        contentArea = new TextArea();
        contentArea.setPromptText("Write the announcement for your school.");
        contentArea.setWrapText(true);
        contentArea.setPrefRowCount(8);
        audienceCombo = new ComboBox<>(FXCollections.observableArrayList(
                "All", "Students", "Teachers", "Parents"));
        audienceCombo.setValue("All");
        Button publish = new Button("Publish Announcement");
        publish.setMaxWidth(Double.MAX_VALUE);
        publish.setOnAction(event -> publish());
        form.getChildren().addAll(new Label("Create Announcement"),
                FormHelper.labeledField("Title *", titleField),
                FormHelper.labeledField("Audience", audienceCombo),
                FormHelper.labeledField("Message *", contentArea), publish);

        VBox listing = new VBox(12);
        listing.setPadding(new Insets(18));
        listing.setStyle("-fx-background-color: white;");
        table = new TableView<>(rows);
        TableHelper.configureDefaults(table);
        TableHelper.addColumn(table, "Title", AnnouncementRow::title, 180);
        TableHelper.addColumn(table, "Audience", AnnouncementRow::audience, 110);
        TableHelper.addColumn(table, "Created", AnnouncementRow::createdAt, 150);
        TableHelper.addColumn(table, "Message", AnnouncementRow::content, 350);
        Button delete = new Button("Delete Selected");
        delete.setOnAction(event -> {
            AnnouncementRow selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                AlertHelper.warn("No Selection", "Select an announcement first.");
            } else if (AlertHelper.confirm("Delete Announcement", "Delete \"" + selected.title() + "\"?")) {
                if (onDelete != null) onDelete.accept(selected);
            }
        });
        VBox.setVgrow(table, Priority.ALWAYS);
        listing.getChildren().addAll(new Label("School Announcements"), delete, table);
        root.getItems().addAll(form, listing);
    }

    private void publish() {
        String title = titleField.getText() == null ? "" : titleField.getText().trim();
        String content = contentArea.getText() == null ? "" : contentArea.getText().trim();
        if (title.isBlank() || content.isBlank()) {
            AlertHelper.warn("Incomplete Form", "Enter both a title and announcement message.");
            return;
        }
        if (onCreate != null) {
            onCreate.accept(new AnnouncementRow(0, title, content, audienceCombo.getValue(), null));
        }
    }

    public void setAnnouncements(ObservableList<AnnouncementRow> announcements) {
        rows.setAll(announcements);
    }

    public void resetForm() {
        titleField.clear();
        contentArea.clear();
        audienceCombo.setValue("All");
    }

    public void setOnCreate(Consumer<AnnouncementRow> onCreate) {
        this.onCreate = onCreate;
    }

    public void setOnDelete(Consumer<AnnouncementRow> onDelete) {
        this.onDelete = onDelete;
    }

    public Node getRoot() {
        return root;
    }
}
