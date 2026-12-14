package danitech.shulebase.view.teacher;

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
 * Container shell for teacher management sub-modules ({@code teacher_info}, {@code teacher_attendance},
 * {@code teacher_role}, {@code teacher_leave}, and {@code teaching_progress}).
 */
public class TeacherMainView {
    private final VBox root;
    private final TabPane tabPane;
    private final Label activeTeacherBadge;

    private final ProfileTab profileView;
    private final AttendanceTab attendanceView;
    private final RoleTab roleView;
    private final LeaveTab leaveView;
//    private final TeachingProgressTab teachingProgressView;

    public TeacherMainView() {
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

        Label hintLabel = new Label("Selected Teacher:");
        hintLabel.setStyle("-fx-text-fill: #64748b; -fx-font-weight: bold;");

        activeTeacherBadge = new Label("None selected — pick a teacher in Personal Details");
        activeTeacherBadge.setStyle("-fx-text-fill: #0f172a; -fx-font-weight: bold;");

        contextBar.getChildren().addAll(hintLabel, activeTeacherBadge);

        tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        VBox.setVgrow(tabPane, Priority.ALWAYS);

        profileView = new ProfileTab();
        attendanceView = new AttendanceTab();
        roleView = new RoleTab();
        leaveView = new LeaveTab();
//        teachingProgressView = new TeachingProgressTab();

        tabPane.getTabs().addAll(
                createTab("Personal Details", profileView.getRoot()),
                createTab("Attendance", attendanceView.getRoot()),
                createTab("Role Management", roleView.getRoot()),
                createTab("Leave", leaveView.getRoot())
//                createTab("Teaching Progress", teachingProgressView.getRoot())
        );

        root.getChildren().addAll(contextBar, tabPane);
    }

    private Tab createTab(String title, Node content) {
        Tab tab = new Tab(title);
        tab.setContent(content);
        return tab;
    }

    public void setActiveTeacherBadge(String staffNo, String fullName, String primaryRole) {
        if (staffNo == null || staffNo.isBlank()) {
            activeTeacherBadge.setText("None selected — pick a teacher in Personal Details");
        } else {
            String roleSuffix = (primaryRole == null || primaryRole.isBlank()) ? "" : " (" + primaryRole + ")";
            activeTeacherBadge.setText(staffNo + " — " + fullName + roleSuffix);
        }
    }

    public ProfileTab getProfileView() { return profileView; }
    public AttendanceTab getAttendanceView() { return attendanceView; }
    public RoleTab getRoleView() { return roleView; }
    public LeaveTab getLeaveView() { return leaveView; }
//    public TeachingProgressTab getTeachingProgressView() { return teachingProgressView; }
    public TabPane getTabPane() { return tabPane; }
    public Parent getRoot() { return root; }
}
