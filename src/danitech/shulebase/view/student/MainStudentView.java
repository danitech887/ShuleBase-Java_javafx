package danitech.shulebase.view.student;

import danitech.shulebase.util.TableHelper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

public class MainStudentView {
    public record StudentActivityRow(
            String timestamp,
            String module,
            String studentName,
            String detail
    ) {}

    public enum StudentAction {
        PERSONAL_DETAILS,
        FEES,
        ATTENDANCE,
        ACADEMICS,
        LEAVE
    }

    private final ScrollPane root;

    private final Label activeStudentLabel;
    private final Label totalLearnersValue;
    private final Label totalLearnersSub;
    private final Label feesCollectedValue;
    private final Label feesCollectedSub;
    private final Label attendanceValue;
    private final Label attendanceSub;
    private final Label leaveValue;
    private final Label leaveSub;

    private final TableView<StudentActivityRow> activityTable;
    private final ObservableList<StudentActivityRow> activityList = FXCollections.observableArrayList();

    private Consumer<StudentAction> onNavigate;
    private Runnable onRefresh;

    public MainStudentView() {
        VBox page = new VBox(16);
        page.setPadding(new Insets(16));
        page.setStyle("-fx-background-color: #f8fafc;");

        // Header & Section Navigation Buttons
        VBox headerCard = new VBox(12);
        headerCard.setPadding(new Insets(14, 18, 14, 18));
        headerCard.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 8;" +
                        "-fx-border-color: #e2e8f0;" +
                        "-fx-border-radius: 8;"
        );

        HBox topRow = new HBox(12);
        topRow.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Student Dashboard");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        activeStudentLabel = new Label("Selected Student: None");
        activeStudentLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #64748b;");

        VBox titleBox = new VBox(3, title, activeStudentLabel);
        HBox.setHgrow(titleBox, Priority.ALWAYS);

        Button refreshBtn = new Button("Refresh");
        refreshBtn.setStyle(
                "-fx-background-color: #f1f5f9; -fx-text-fill: #0f172a; " +
                        "-fx-font-size: 12px; -fx-font-weight: bold; -fx-padding: 7 14; " +
                        "-fx-border-color: #cbd5e1; -fx-border-radius: 6; -fx-background-radius: 6; -fx-cursor: hand;"
        );
        refreshBtn.setOnAction(e -> {
            if (onRefresh != null) {
                onRefresh.run();
            }
        });

        topRow.getChildren().addAll(titleBox, refreshBtn);

        HBox buttonBar = new HBox(10,
                createActionButton("Personal Details", "#2563eb", StudentAction.PERSONAL_DETAILS),
                createActionButton("Fees", "#16a34a", StudentAction.FEES),
                createActionButton("Attendance", "#d97706", StudentAction.ATTENDANCE),
                createActionButton("Academics (CBC & Summative)", "#7c3aed", StudentAction.ACADEMICS),
                createActionButton("Leave", "#0891b2", StudentAction.LEAVE)
        );
        buttonBar.setAlignment(Pos.CENTER_LEFT);

        headerCard.getChildren().addAll(topRow, buttonBar);

        // KPI Summary Cards
        totalLearnersValue = new Label("0");
        totalLearnersSub = new Label("0 Male • 0 Female");

        feesCollectedValue = new Label("KES 0.00");
        feesCollectedSub = new Label("0.0% collected • KES 0.00 balance");

        attendanceValue = new Label("0.0%");
        attendanceSub = new Label("0 Present • 0 Absent today");

        leaveValue = new Label("0");
        leaveSub = new Label("0 Active • 0 Pending");

        VBox c1 = createCard("ENROLLED LEARNERS", totalLearnersValue, totalLearnersSub, "#1d4ed8", "#eff6ff", "#bfdbfe");
        VBox c2 = createCard("FEE COLLECTION", feesCollectedValue, feesCollectedSub, "#15803d", "#f0fdf4", "#bbf7d0");
        VBox c3 = createCard("TODAY'S ATTENDANCE", attendanceValue, attendanceSub, "#b45309", "#fffbeb", "#fde68a");
        VBox c4 = createCard("STUDENT LEAVE", leaveValue, leaveSub, "#6d28d9", "#f5f3ff", "#ddd6fe");

        HBox kpiRow = new HBox(12, c1, c2, c3, c4);
        HBox.setHgrow(c1, Priority.ALWAYS);
        HBox.setHgrow(c2, Priority.ALWAYS);
        HBox.setHgrow(c3, Priority.ALWAYS);
        HBox.setHgrow(c4, Priority.ALWAYS);

        // Recent Student Activity Table
        VBox tableCard = new VBox(10);
        tableCard.setPadding(new Insets(14, 16, 14, 16));
        tableCard.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 8;" +
                        "-fx-border-color: #e2e8f0;" +
                        "-fx-border-radius: 8;"
        );
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        Label tableTitle = new Label("Recent Student Activity");
        tableTitle.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        activityTable = new TableView<>();
        TableHelper.configureDefaults(activityTable);
        activityTable.setPrefHeight(280);
        VBox.setVgrow(activityTable, Priority.ALWAYS);

        TableHelper.addColumn(activityTable, "Date", StudentActivityRow::timestamp, 125);
        TableHelper.addColumn(activityTable, "Section", StudentActivityRow::module, 140);
        TableHelper.addColumn(activityTable, "Student", StudentActivityRow::studentName, 240);
        TableHelper.addColumn(activityTable, "Details", StudentActivityRow::detail, 240);

        activityTable.setItems(activityList);
        tableCard.getChildren().addAll(tableTitle, activityTable);

        page.getChildren().addAll(headerCard, kpiRow, tableCard);

        root = new ScrollPane(page);
        root.setFitToWidth(true);
        root.setStyle("-fx-background-color: #f8fafc; -fx-border-color: transparent;");
    }

    private Button createActionButton(String label, String bgHex, StudentAction action) {
        Button btn = new Button(label);
        btn.setStyle(
                "-fx-background-color: " + bgHex + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 12px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 8 14;" +
                        "-fx-background-radius: 6;" +
                        "-fx-cursor: hand;"
        );
        btn.setOnAction(e -> {
            if (onNavigate != null) {
                onNavigate.accept(action);
            }
        });
        return btn;
    }

    private VBox createCard(String title, Label value, Label sub, String fg, String bg, String border) {
        Label t = new Label(title);
        t.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #475569;");
        value.setStyle("-fx-font-size: 21px; -fx-font-weight: bold; -fx-text-fill: " + fg + ";");
        sub.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");
        sub.setWrapText(true);

        VBox card = new VBox(6, t, value, sub);
        card.setPadding(new Insets(12, 16, 12, 16));
        card.setStyle(
                "-fx-background-color: " + bg + ";" +
                        "-fx-background-radius: 8;" +
                        "-fx-border-color: " + border + ";" +
                        "-fx-border-radius: 8;"
        );
        return card;
    }

    public void setSelectedStudentText(String summary) {
        activeStudentLabel.setText(
                (summary == null || summary.isBlank()) ? "Selected Student: None" : "Selected Student: " + summary
        );
    }

    public void setLearnerStats(int total, int male, int female) {
        totalLearnersValue.setText(String.format("%,d", total));
        totalLearnersSub.setText(male + " Male • " + female + " Female");
    }

    public void setFeeStats(double collected, double expected) {
        double balance = Math.max(0.0, expected - collected);
        double pct = expected <= 0 ? 0.0 : (collected * 100.0) / expected;
        feesCollectedValue.setText(String.format("KES %,.2f", collected));
        feesCollectedSub.setText(String.format("%.1f%% collected • KES %,.2f balance", pct, balance));
    }

    public void setAttendanceStats(double ratePercent, int present, int absent) {
        attendanceValue.setText(String.format("%.1f%%", ratePercent));
        attendanceSub.setText(present + " Present • " + absent + " Absent today");
    }

    public void setLeaveStats(int activeOut, int pending) {
        leaveValue.setText(String.valueOf(activeOut));
        leaveSub.setText(activeOut + " Active • " + pending + " Pending");
    }

    public void setActivities(ObservableList<StudentActivityRow> rows) {
        activityList.setAll(rows);
    }

    public void setOnNavigate(Consumer<StudentAction> onNavigate) {
        this.onNavigate = onNavigate;
    }

    public void setOnRefresh(Runnable onRefresh) {
        this.onRefresh = onRefresh;
    }

    public Parent getRoot() {
        return root;
    }
}