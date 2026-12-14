package danitech.shulebase.view.student;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Container shell for all student-related sub-modules ({@code student_info}, {@code fee},
 * {@code student_attendance}, CBC/summative academics, and {@code student_leave}).
 */
public class MainStudentView {
    private final VBox root;
    private final TabPane tabPane;
    private final Label activeStudentBadge;

    private final Tab profileTab;
    private final Tab feeTab;
    private final Tab attendanceTab;
    private final Tab academicsTab;
    private final Tab leaveTab;

    private final ProfileTab profileView;
    private final FeeTab feeView;
    private final AttendanceTab attendanceView;
    private final AcademicsTab academicsView;
    private final LeaveTab leaveView;

    public MainStudentView() {
        root = new VBox(12);
        root.setFillWidth(true);

        HBox contextBar = new HBox(12);
        contextBar.setAlignment(Pos.CENTER_LEFT);
        contextBar.setPadding(new Insets(10, 16, 10, 16));
        contextBar.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 8;" +
                        "-fx-border-color: #e2e8f0;" +
                        "-fx-border-radius: 8;"
        );
        Label hintLabel = new Label("Selected Student:");
        hintLabel.setStyle("-fx-text-fill: #64748b; -fx-font-weight: bold;");

        activeStudentBadge = new Label("None selected — pick a student from Personal Details");
        activeStudentBadge.setStyle("-fx-text-fill: #0f172a; -fx-font-weight: bold;");

        contextBar.getChildren().addAll(hintLabel, activeStudentBadge);

        tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        VBox.setVgrow(tabPane, Priority.ALWAYS);

        profileView = new ProfileTab();
        feeView = new FeeTab();
        attendanceView = new AttendanceTab();
        academicsView = new AcademicsTab();
        leaveView = new LeaveTab();

        profileTab = createTab("Personal Details", profileView.getRoot());
        feeTab = createTab("Fees", feeView.getRoot());
        attendanceTab = createTab("Attendance", attendanceView.getRoot());
        academicsTab = createTab("Academics (CBC & Summative)", academicsView.getRoot());
        leaveTab = createTab("Leave", leaveView.getRoot());

        tabPane.getTabs().addAll(profileTab, feeTab, attendanceTab, academicsTab, leaveTab);
        root.getChildren().addAll(contextBar, tabPane);
    }

    private Tab createTab(String title, Node content) {
        Tab tab = new Tab(title);
        tab.setContent(content);
        return tab;
    }

    public void setActiveStudentBadge(String regNo, String fullName, String gradeStream) {
        if (regNo == null || regNo.isBlank()) {
            activeStudentBadge.setText("None selected — pick a student from Personal Details");
        } else {
            String suffix = (gradeStream == null || gradeStream.isBlank()) ? "" : " • " + gradeStream;
            activeStudentBadge.setText(regNo + " — " + fullName + suffix);
        }
    }

    public ProfileTab getProfileView() { return profileView; }
    public FeeTab getFeeView() { return feeView; }
    public AttendanceTab getAttendanceView() { return attendanceView; }
    public AcademicsTab getAcademicsView() { return academicsView; }
    public LeaveTab getLeaveView() { return leaveView; }
    public TabPane getTabPane() { return tabPane; }
    public Parent getRoot() { return root; }
}
