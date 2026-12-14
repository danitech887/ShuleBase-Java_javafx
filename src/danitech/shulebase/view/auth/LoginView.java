package danitech.shulebase.view.auth;

import danitech.shulebase.config.Database;
import danitech.shulebase.util.AlertHelper;
import danitech.shulebase.util.FormHelper;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.function.BiConsumer;

/**
 * Login view authenticating against {@code users} and {@code school_info} in the {@code shulebase} database.
 */
public class LoginView {
    private final StackPane root;
    private final TextField usernameField;
    private final PasswordField passwordField;
    private final Label dbStatusLabel;
    private final Label errorLabel;
    private final Button loginButton;

    private BiConsumer<String, String> onLogin;

    public LoginView() {
        root = new StackPane();
        root.setStyle("-fx-background-color: #0f172a;");

        VBox card = new VBox(14);
        card.setMaxWidth(420);
        card.setPadding(new Insets(28));
        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 12;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.28), 24, 0, 0, 8);"
        );

        Label brand = new Label("ShuleBase");
        brand.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        Label subtitle = new Label("CBC School Management Console • PostgreSQL (" + Database.getDatabaseName() + ")");
        subtitle.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");
        subtitle.setWrapText(true);

        dbStatusLabel = new Label("Checking database connection...");
        dbStatusLabel.setPadding(new Insets(6, 10, 6, 10));
        dbStatusLabel.setMaxWidth(Double.MAX_VALUE);

        usernameField = new TextField();
        usernameField.setPromptText("Enter username (e.g. admin_daniel)");

        passwordField = new PasswordField();
        passwordField.setPromptText("Enter password");
        passwordField.setOnAction(e -> triggerLogin());

        errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #b91c1c; -fx-font-size: 12px; -fx-font-weight: bold;");
        errorLabel.setWrapText(true);
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        loginButton = new Button("Sign In");
        loginButton.setMaxWidth(Double.MAX_VALUE);
        loginButton.setStyle(
                "-fx-background-color: #2563eb; -fx-text-fill: white; " +
                        "-fx-font-weight: bold; -fx-font-size: 13px; -fx-padding: 10 14; " +
                        "-fx-background-radius: 6; -fx-cursor: hand;"
        );
        loginButton.setOnAction(e -> triggerLogin());

        card.getChildren().addAll(
                brand,
                subtitle,
                dbStatusLabel,
                FormHelper.labeledField("Username", usernameField),
                FormHelper.labeledField("Password", passwordField),
                errorLabel,
                loginButton
        );

        root.getChildren().add(card);
        refreshDbStatus();
    }

    public void refreshDbStatus() {
        Task<Boolean> task = new Task<>() {
            @Override
            protected Boolean call() {
                return Database.testConnection();
            }
        };
        task.setOnSucceeded(event -> updateDbStatus(task.getValue()));
        task.setOnFailed(event -> updateDbStatus(false));
        Thread thread = new Thread(task, "shulebase-database-status");
        thread.setDaemon(true);
        thread.start();
    }

    private void updateDbStatus(boolean connected) {
        if (connected) {
            dbStatusLabel.setText("Connected to PostgreSQL database: " + Database.getDatabaseName());
            dbStatusLabel.setStyle(
                    "-fx-background-color: #f0fdf4; -fx-text-fill: #15803d; " +
                            "-fx-font-size: 11px; -fx-font-weight: bold; -fx-background-radius: 6;"
            );
        } else {
            dbStatusLabel.setText("Database not connected (check config/db.properties & PostgreSQL driver)");
            dbStatusLabel.setStyle(
                    "-fx-background-color: #fffbeb; -fx-text-fill: #b45309; " +
                            "-fx-font-size: 11px; -fx-font-weight: bold; -fx-background-radius: 6;"
            );
        }
    }

    private void triggerLogin() {
        String user = usernameField.getText() == null ? "" : usernameField.getText().trim();
        String pass = passwordField.getText() == null ? "" : passwordField.getText();
        if (user.isEmpty() || pass.isEmpty()) {
            showError("Enter both username and password.");
            return;
        }
        clearError();
        if (onLogin != null) {
            onLogin.accept(user, pass);
        } else {
            AlertHelper.info("Login", "Auth handler not configured.");
        }
    }

    public void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    public void clearError() {
        errorLabel.setText("");
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }

    public void setOnLogin(BiConsumer<String, String> onLogin) {
        this.onLogin = onLogin;
    }

    public void setBusy(boolean busy) {
        loginButton.setDisable(busy);
        usernameField.setDisable(busy);
        passwordField.setDisable(busy);
        loginButton.setText(busy ? "Signing In..." : "Sign In");
    }

    public Parent getRoot() {
        return root;
    }
}
