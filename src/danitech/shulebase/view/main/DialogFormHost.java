package danitech.shulebase.view.main;

import javafx.beans.InvalidationListener;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TableView;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;

public final class DialogFormHost {
    private DialogFormHost() {}

    public static Node compact(Node view, String title) {
        if (!(view instanceof SplitPane splitPane) || splitPane.getItems().size() < 2) {
            return view;
        }

        Node form = splitPane.getItems().get(0);
        Node table = splitPane.getItems().get(1);
        splitPane.getItems().clear();

        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setResizable(true);
        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.setContent(form);
        dialogPane.getButtonTypes().add(ButtonType.CLOSE);
        dialogPane.setPrefWidth(680);
        dialogPane.setPrefHeight(760);

        VBox workspace = new VBox(10);
        workspace.setFillWidth(true);
        workspace.setPadding(new Insets(0));
        Button addButton = new Button("Add New");
        addButton.setOnAction(event -> dialog.show());
        HBox toolbar = new HBox(addButton);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        toolbar.getChildren().add(spacer);
        workspace.getChildren().addAll(toolbar, table);
        VBox.setVgrow(table, Priority.ALWAYS);

        attachTableListeners(table, dialog);
        table.addEventHandler(MouseEvent.MOUSE_CLICKED, event -> {
            if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
                dialog.show();
            }
        });
        return workspace;
    }

    private static void attachTableListeners(Node node, Dialog<?> dialog) {
        if (node instanceof TableView<?> table && table.getItems() != null) {
            table.getItems().addListener((InvalidationListener) observable -> {
                if (dialog.isShowing()) dialog.close();
            });
        }
        if (node instanceof Parent parent) {
            for (Node child : parent.getChildrenUnmodifiable()) attachTableListeners(child, dialog);
        }
    }
}
