package danitech.shulebase.view.dashboard;

import danitech.shulebase.util.DateHelper;
import danitech.shulebase.util.TableHelper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableView;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Admin Dashboard view aligned with {@code shulebase-react-django}'s {@code AdminDashboard}.
 */
public class DashboardView {
    public record RecentActivityRow(
            String timestamp,
            String category,
            String description,
            String statusOrAmount
    ) {}

    public enum QuickAction {
        REGISTER_STUDENT,
        RECORD_FEE_PAYMENT,
        MARK_ATTENDANCE,
        ENTER_CBC_ASSESSMENT,
        MANAGE_TEACHERS,
        MANAGE_TIMETABLE,
        MANAGE_TRANSPORT,
        SCHOOL_SETTINGS
    }

    private final ScrollPane root;

    private final Label termBannerLabel;
    private final Label dateBannerLabel;

    private final ComboBox<String> yearFilterCombo;
    private final ComboBox<String> termFilterCombo;
    private final ComboBox<String> gradeFilterCombo;
    private final ComboBox<String> streamFilterCombo;

    private final Label enrolledLearnersValue;
    private final Label enrolledLearnersSub;
    private final Label activeTeachersValue;
    private final Label activeTeachersSub;
    private final Label termFeeCollectedValue;
    private final Label termFeeCollectedSub;
    private final Label todayAttendanceValue;
    private final Label todayAttendanceSub;

    private final VBox gradeDistributionBox;
    private final TableView<RecentActivityRow> activityTable;
    private final ObservableList<RecentActivityRow> activityList = FXCollections.observableArrayList();

    private Consumer<QuickAction> onQuickAction;
    private Runnable onRefreshRequested;

    public DashboardView() {
        VBox container = new VBox(18);
        container.setPadding(new Insets(18));
        container.setStyle("-fx-background-color: #f8fafc;");

        // Header Card
        HBox headerCard = new HBox(14);
        headerCard.setAlignment(Pos.CENTER_LEFT);
        headerCard.setPadding(new Insets(16, 20, 16, 20));
        headerCard.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-color: #e2e8f0;" +
                        "-fx-border-radius: 10;"
        );

        Label titleLabel = new Label("ShuleBase Admin Dashboard");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        int yr = DateHelper.currentYear();
        termBannerLabel = new Label("Academic Year " + yr + " • " + DateHelper.inferCurrentTerm() + " • CBC School Management");
        termBannerLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748b;");

        VBox titleBlock = new VBox(4, titleLabel, termBannerLabel);
        HBox.setHgrow(titleBlock, Priority.ALWAYS);

        dateBannerLabel = new Label(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy")));
        dateBannerLabel.setStyle(
                "-fx-background-color: #eff6ff; -fx-text-fill: #1d4ed8; " +
                        "-fx-font-weight: bold; -fx-padding: 6 12; -fx-background-radius: 6;"
        );

        Button refreshBtn = new Button("Refresh Metrics");
        refreshBtn.setStyle(
                "-fx-background-color: #0f172a; -fx-text-fill: white; " +
                        "-fx-font-weight: bold; -fx-padding: 7 14; -fx-background-radius: 6; -fx-cursor: hand;"
        );
        refreshBtn.setOnAction(e -> triggerRefresh());

        headerCard.getChildren().addAll(titleBlock, dateBannerLabel, refreshBtn);

        // Global Filters (Year, Term, Grade, Stream) matching React Dashboard.jsx
        yearFilterCombo = new ComboBox<>(FXCollections.observableArrayList(
                "All Years", String.valueOf(yr - 1), String.valueOf(yr), String.valueOf(yr + 1)
        ));
        yearFilterCombo.setValue(String.valueOf(yr));
        yearFilterCombo.setPrefWidth(130);

        termFilterCombo = new ComboBox<>(FXCollections.observableArrayList("All Terms", "Term 1", "Term 2", "Term 3"));
        termFilterCombo.setValue("All Terms");
        termFilterCombo.setPrefWidth(130);

        gradeFilterCombo = new ComboBox<>(FXCollections.observableArrayList("All Grades"));
        gradeFilterCombo.setValue("All Grades");
        gradeFilterCombo.setPrefWidth(150);

        streamFilterCombo = new ComboBox<>(FXCollections.observableArrayList("All Streams"));
        streamFilterCombo.setValue("All Streams");
        streamFilterCombo.setPrefWidth(140);

        Button clearFilterBtn = new Button("Reset Filters");
        clearFilterBtn.setStyle(
                "-fx-background-color: #e2e8f0; -fx-text-fill: #1e293b; " +
                        "-fx-font-weight: bold; -fx-padding: 6 12; -fx-background-radius: 6; -fx-cursor: hand;"
        );
        clearFilterBtn.setOnAction(e -> {
            yearFilterCombo.setValue(String.valueOf(yr));
            termFilterCombo.setValue("All Terms");
            gradeFilterCombo.setValue("All Grades");
            streamFilterCombo.setValue("All Streams");
            triggerRefresh();
        });

        HBox filterBar = new HBox(12,
                new Label("Filters:"),
                yearFilterCombo,
                termFilterCombo,
                gradeFilterCombo,
                streamFilterCombo,
                clearFilterBtn
        );
        filterBar.setAlignment(Pos.CENTER_LEFT);
        filterBar.setPadding(new Insets(10, 16, 10, 16));
        filterBar.setStyle(
                "-fx-background-color: white; -fx-background-radius: 8; " +
                        "-fx-border-color: #e2e8f0; -fx-border-radius: 8;"
        );

        yearFilterCombo.setOnAction(e -> triggerRefresh());
        termFilterCombo.setOnAction(e -> triggerRefresh());
        gradeFilterCombo.setOnAction(e -> triggerRefresh());
        streamFilterCombo.setOnAction(e -> triggerRefresh());

        // 4 KPI Summary Cards
        enrolledLearnersValue = new Label("0");
        enrolledLearnersSub = new Label("0 Male • 0 Female");
        activeTeachersValue = new Label("0");
        activeTeachersSub = new Label("0 On Leave • 0 Class Teachers");
        termFeeCollectedValue = new Label("KES 0.00");
        termFeeCollectedSub = new Label("0.0% collected • KES 0.00 balance");
        todayAttendanceValue = new Label("0.0%");
        todayAttendanceSub = new Label("0 Present • 0 Absent today");

        VBox learnersCard = createKpiCard("ENROLLED LEARNERS", enrolledLearnersValue, enrolledLearnersSub, "#1d4ed8", "#eff6ff", "#bfdbfe");
        VBox teachersCard = createKpiCard("ACTIVE TEACHERS", activeTeachersValue, activeTeachersSub, "#6d28d9", "#f5f3ff", "#ddd6fe");
        VBox feesCard = createKpiCard("TERM FEE COLLECTION", termFeeCollectedValue, termFeeCollectedSub, "#15803d", "#f0fdf4", "#bbf7d0");
        VBox attendanceCard = createKpiCard("TODAY'S ATTENDANCE", todayAttendanceValue, todayAttendanceSub, "#b45309", "#fffbeb", "#fde68a");

        HBox kpiRow = new HBox(14, learnersCard, teachersCard, feesCard, attendanceCard);
        HBox.setHgrow(learnersCard, Priority.ALWAYS);
        HBox.setHgrow(teachersCard, Priority.ALWAYS);
        HBox.setHgrow(feesCard, Priority.ALWAYS);
        HBox.setHgrow(attendanceCard, Priority.ALWAYS);

        // Quick Actions Grid
        VBox quickActionSection = new VBox(12);
        quickActionSection.setPadding(new Insets(16, 18, 16, 18));
        quickActionSection.setStyle(
                "-fx-background-color: white; -fx-background-radius: 10; " +
                        "-fx-border-color: #e2e8f0; -fx-border-radius: 10;"
        );

        Label quickTitle = new Label("Quick Admin Actions");
        quickTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        GridPane actionGrid = new GridPane();
        actionGrid.setHgap(12);
        actionGrid.setVgap(12);
        for (int col = 0; col < 4; col++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(25.0);
            cc.setHgrow(Priority.ALWAYS);
            actionGrid.getColumnConstraints().add(cc);
        }

        actionGrid.add(createActionCard("Manage Students", "StudentInfo records, grades, streams & guardian contacts.", "#2563eb", QuickAction.REGISTER_STUDENT), 0, 0);
        actionGrid.add(createActionCard("Record Fee Payment", "Post M-Pesa, bank, or cash receipts & verify balances.", "#16a34a", QuickAction.RECORD_FEE_PAYMENT), 1, 0);
        actionGrid.add(createActionCard("Daily Attendance", "Mark student or teacher daily attendance records.", "#d97706", QuickAction.MARK_ATTENDANCE), 2, 0);
        actionGrid.add(createActionCard("CBC Academics", "Enter Sub-Strand SBA levels (EE/ME/AE/BE) & exam marks.", "#7c3aed", QuickAction.ENTER_CBC_ASSESSMENT), 3, 0);
        actionGrid.add(createActionCard("Teachers & Progress", "Staff profiles, roles, leave approvals & syllabus progress.", "#0891b2", QuickAction.MANAGE_TEACHERS), 0, 1);
        actionGrid.add(createActionCard("Timetable Scheduler", "Bell slots, weekly lesson rules & class schedules.", "#4f46e5", QuickAction.MANAGE_TIMETABLE), 1, 1);
        actionGrid.add(createActionCard("Transport Fleet", "Routes, stops, vehicles, assignments & boarding logs.", "#0d9488", QuickAction.MANAGE_TRANSPORT), 2, 1);
        actionGrid.add(createActionCard("School & Settings", "Streams, fee structure, learning areas & reg formats.", "#334155", QuickAction.SCHOOL_SETTINGS), 3, 1);

        quickActionSection.getChildren().addAll(quickTitle, actionGrid);

        // Bottom Row: Class Distribution + Recent Activity
        VBox distCard = new VBox(10);
        distCard.setPadding(new Insets(16, 18, 16, 18));
        distCard.setPrefWidth(360);
        distCard.setStyle(
                "-fx-background-color: white; -fx-background-radius: 10; " +
                        "-fx-border-color: #e2e8f0; -fx-border-radius: 10;"
        );
        Label distTitle = new Label("Class Distribution");
        distTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        gradeDistributionBox = new VBox(8);
        distCard.getChildren().addAll(distTitle, gradeDistributionBox);

        VBox activityCard = new VBox(12);
        activityCard.setPadding(new Insets(16, 18, 16, 18));
        activityCard.setStyle(
                "-fx-background-color: white; -fx-background-radius: 10; " +
                        "-fx-border-color: #e2e8f0; -fx-border-radius: 10;"
        );
        HBox.setHgrow(activityCard, Priority.ALWAYS);

        Label activityTitle = new Label("Recent School Activity");
        activityTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        activityTable = new TableView<>();
        TableHelper.configureDefaults(activityTable);
        activityTable.setPrefHeight(220);
        VBox.setVgrow(activityTable, Priority.ALWAYS);

        TableHelper.addColumn(activityTable, "Date", RecentActivityRow::timestamp, 110);
        TableHelper.addColumn(activityTable, "Module", RecentActivityRow::category, 120);
        TableHelper.addColumn(activityTable, "Activity Details", RecentActivityRow::description, 260);
        TableHelper.addColumn(activityTable, "Amount / Status", RecentActivityRow::statusOrAmount, 150);
        activityTable.setItems(activityList);

        activityCard.getChildren().addAll(activityTitle, activityTable);

        HBox bottomRow = new HBox(14, distCard, activityCard);

        container.getChildren().addAll(headerCard, filterBar, kpiRow, quickActionSection, bottomRow);

        root = new ScrollPane(container);
        root.setFitToWidth(true);
        root.setStyle("-fx-background-color: #f8fafc; -fx-border-color: transparent;");
    }

    private void triggerRefresh() {
        if (onRefreshRequested != null) onRefreshRequested.run();
    }

    private VBox createKpiCard(String title, Label valueLabel, Label subLabel,
                               String accentColor, String bgColor, String borderColor) {
        Label titleLbl = new Label(title);
        titleLbl.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #475569;");
        valueLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + accentColor + ";");
        subLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");
        subLabel.setWrapText(true);

        VBox card = new VBox(6, titleLbl, valueLabel, subLabel);
        card.setPadding(new Insets(14, 16, 14, 16));
        card.setPrefWidth(210);
        card.setStyle(
                "-fx-background-color: " + bgColor + "; -fx-background-radius: 10; " +
                        "-fx-border-color: " + borderColor + "; -fx-border-radius: 10;"
        );
        return card;
    }

    private VBox createActionCard(String title, String description, String accentHex, QuickAction action) {
        Label titleLbl = new Label(title);
        titleLbl.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        Label descLbl = new Label(description);
        descLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");
        descLbl.setWrapText(true);

        Button openBtn = new Button("Open →");
        openBtn.setStyle(
                "-fx-background-color: " + accentHex + "; -fx-text-fill: white; " +
                        "-fx-font-size: 12px; -fx-font-weight: bold; -fx-padding: 6 12; " +
                        "-fx-background-radius: 6; -fx-cursor: hand;"
        );
        openBtn.setOnAction(e -> triggerAction(action));

        VBox card = new VBox(8, titleLbl, descLbl, openBtn);
        card.setPadding(new Insets(14));
        card.setStyle(
                "-fx-background-color: #f8fafc; -fx-background-radius: 8; " +
                        "-fx-border-color: #e2e8f0; -fx-border-radius: 8; -fx-cursor: hand;"
        );
        card.setOnMouseClicked(e -> triggerAction(action));
        return card;
    }

    private void triggerAction(QuickAction action) {
        if (onQuickAction != null) onQuickAction.accept(action);
    }

    public Integer getSelectedYear() {
        String val = yearFilterCombo.getValue();
        if (val == null || val.startsWith("All")) return null;
        try {
            return Integer.parseInt(val);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public String getSelectedTerm() {
        String val = termFilterCombo.getValue();
        return (val == null || val.startsWith("All")) ? null : val;
    }

    public String getSelectedGrade() {
        String val = gradeFilterCombo.getValue();
        return (val == null || val.startsWith("All")) ? null : val;
    }

    public String getSelectedStream() {
        String val = streamFilterCombo.getValue();
        return (val == null || val.startsWith("All")) ? null : val;
    }

    public void setAvailableGradesAndStreams(ObservableList<String> grades, ObservableList<String> streams) {
        String curG = gradeFilterCombo.getValue();
        gradeFilterCombo.getItems().setAll("All Grades");
        gradeFilterCombo.getItems().addAll(grades);
        gradeFilterCombo.setValue(curG != null && gradeFilterCombo.getItems().contains(curG) ? curG : "All Grades");

        String curS = streamFilterCombo.getValue();
        streamFilterCombo.getItems().setAll("All Streams");
        streamFilterCombo.getItems().addAll(streams);
        streamFilterCombo.setValue(curS != null && streamFilterCombo.getItems().contains(curS) ? curS : "All Streams");
    }

    public void setClassDistribution(Map<String, Integer> perGrade, int totalStudents) {
        gradeDistributionBox.getChildren().clear();
        if (perGrade == null || perGrade.isEmpty()) {
            Label empty = new Label("No grade enrollment data found.");
            empty.setStyle("-fx-text-fill: #64748b; -fx-font-size: 12px;");
            gradeDistributionBox.getChildren().add(empty);
            return;
        }
        int max = Math.max(totalStudents, 1);
        perGrade.forEach((grade, count) -> {
            Label nameLbl = new Label(grade);
            nameLbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #0f172a; -fx-font-size: 12px;");
            Label countLbl = new Label(count + " learners");
            countLbl.setStyle("-fx-text-fill: #64748b; -fx-font-size: 12px;");
            HBox rowTop = new HBox(8, nameLbl, countLbl);
            ProgressBar bar = new ProgressBar((double) count / max);
            bar.setMaxWidth(Double.MAX_VALUE);
            bar.setPrefHeight(8);
            gradeDistributionBox.getChildren().add(new VBox(3, rowTop, bar));
        });
    }

    public void setAcademicContext(int year, String termName) {
        termBannerLabel.setText("Academic Year " + year + " • " + termName + " • CBC School Management");
    }

    public void setLearnerMetrics(int totalEnrolled, int maleCount, int femaleCount) {
        enrolledLearnersValue.setText(String.format("%,d", totalEnrolled));
        enrolledLearnersSub.setText(maleCount + " Male • " + femaleCount + " Female");
    }

    public void setTeacherMetrics(int activeCount, int onLeaveCount, int classTeachersCount) {
        activeTeachersValue.setText(String.format("%,d", activeCount));
        activeTeachersSub.setText(onLeaveCount + " On Leave • " + classTeachersCount + " Class Teachers");
    }

    public void setFeeMetrics(double totalCollected, double totalExpected) {
        double balance = Math.max(0.0, totalExpected - totalCollected);
        double pct = totalExpected <= 0 ? 0.0 : (totalCollected * 100.0) / totalExpected;
        termFeeCollectedValue.setText(String.format("KES %,.2f", totalCollected));
        termFeeCollectedSub.setText(String.format("%.1f%% collected • KES %,.2f balance", pct, balance));
    }

    public void setAttendanceMetrics(double presentPercent, int presentCount, int absentCount) {
        todayAttendanceValue.setText(String.format("%.1f%%", presentPercent));
        todayAttendanceSub.setText(presentCount + " Present • " + absentCount + " Absent today");
    }

    public void setRecentActivities(ObservableList<RecentActivityRow> rows) {
        activityList.setAll(rows);
    }

    public void setOnQuickAction(Consumer<QuickAction> onQuickAction) {
        this.onQuickAction = onQuickAction;
    }

    public void setOnRefreshRequested(Runnable onRefreshRequested) {
        this.onRefreshRequested = onRefreshRequested;
    }

    public void refresh() {
        triggerRefresh();
    }

    public Parent getRoot() {
        return root;
    }
}
