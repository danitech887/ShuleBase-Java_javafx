package danitech.shulebase.view.main;

import danitech.shulebase.util.AlertHelper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Main admin navigation shell mirroring {@code shulebase-react-django}'s {@code MainLayout} / {@code Sidebar}.
 */
public class MainShellView {
    public enum NavSection {
        DASHBOARD("Dashboard", ""),
        STUDENT_DASHBOARD("Main View",""),
        STUDENT_DIRECTORY("Directory", "Students"),
        STUDENT_FEES("Fees", "Students"),
        STUDENT_ATTENDANCE("Attendance", "Students"),
        STUDENT_ACADEMICS("Academics", "Students"),
        STUDENT_LEAVE("Leave", "Students"),
        TEACHER_DIRECTORY("Directory", "Teachers"),
        TEACHER_ATTENDANCE("Attendance", "Teachers"),
        TEACHER_ROLES("Roles", "Teachers"),
        TEACHER_LEAVE("Leave", "Teachers"),
        TIMETABLE("Timetable", "Academics"),
        TRANSPORT("Transport", "Operations"),
        SETTINGS_GRADE_STREAM("Grades & Streams", "School Settings"),
        SETTINGS_FEES("Fees & Activities", "School Settings"),
        SETTINGS_LEARNING_AREAS("Learning Areas", "School Settings"),
        SETTINGS_REGISTRATION("Registration Numbers", "School Settings"),
        SETTINGS_ANNOUNCEMENTS("Announcements", "School Settings");

        private final String title;
        private final String group;

        NavSection(String title, String group) {
            this.title = title;
            this.group = group;
        }

        public String getTitle() {
            return title;
        }

        public String getGroup() {
            return group;
        }
    }

    private final BorderPane root;
    private final StackPane contentArea;
    private final Label pageTitleLabel;
    private final Label schoolBadgeLabel;
    private final Label adminLabel;
    private final Map<NavSection, Button> navButtons = new LinkedHashMap<>();
    private final Map<NavSection, Node> views = new LinkedHashMap<>();
    private final Map<String, VBox> navGroups = new LinkedHashMap<>();
    private final Map<String, Button> navGroupButtons = new LinkedHashMap<>();
    private NavSection activeSection = NavSection.DASHBOARD;
    private Runnable onLogout;

    public MainShellView() {
        root = new BorderPane();
        root.setStyle("-fx-background-color: #f8fafc;");

        // Left sidebar
        VBox sideBar = new VBox(8);
        sideBar.setPrefWidth(240);
        sideBar.setPadding(new Insets(20, 14, 20, 14));
        sideBar.setStyle("-fx-background-color: #0f172a;");

        Label brand = new Label("shuleBase");
        brand.setStyle("-fx-text-fill: white; -fx-font-size: 22px; -fx-font-weight: bold;");

        schoolBadgeLabel = new Label("ADMIN CONSOLE");
        schoolBadgeLabel.setStyle("-fx-text-fill: #38bdf8; -fx-font-size: 11px; -fx-font-weight: bold;");
        schoolBadgeLabel.setWrapText(true);

        VBox headerBox = new VBox(2, brand, schoolBadgeLabel);
        headerBox.setPadding(new Insets(0, 8, 18, 8));
        sideBar.getChildren().add(headerBox);

        VBox navigation = new VBox(4);
        navigation.getChildren().add(createNavigationButton(NavSection.DASHBOARD, false));
        addNavigationGroup(navigation, "Students",
                NavSection.STUDENT_DASHBOARD,
                NavSection.STUDENT_DIRECTORY, NavSection.STUDENT_FEES, NavSection.STUDENT_ATTENDANCE,
                NavSection.STUDENT_ACADEMICS, NavSection.STUDENT_LEAVE);
        addNavigationGroup(navigation, "Teachers",
                NavSection.TEACHER_DIRECTORY, NavSection.TEACHER_ATTENDANCE,
                NavSection.TEACHER_ROLES, NavSection.TEACHER_LEAVE);
        addNavigationGroup(navigation, "Academics", NavSection.TIMETABLE);
        addNavigationGroup(navigation, "Operations", NavSection.TRANSPORT);
        addNavigationGroup(navigation, "School Settings",
                NavSection.SETTINGS_GRADE_STREAM, NavSection.SETTINGS_FEES,
                NavSection.SETTINGS_LEARNING_AREAS, NavSection.SETTINGS_REGISTRATION,
                NavSection.SETTINGS_ANNOUNCEMENTS);
        ScrollPane navigationScroll = new ScrollPane(navigation);
        navigationScroll.setFitToWidth(true);
        navigationScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        navigationScroll.setStyle("-fx-background: #0f172a; -fx-background-color: #0f172a;");
        VBox.setVgrow(navigationScroll, Priority.ALWAYS);
        sideBar.getChildren().add(navigationScroll);

        Button logoutBtn = new Button("Log Out");
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.setAlignment(Pos.CENTER_LEFT);
        logoutBtn.setStyle(
                "-fx-background-color: #1e293b;" +
                        "-fx-text-fill: #f87171;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 10 14;" +
                        "-fx-background-radius: 6;" +
                        "-fx-cursor: hand;"
        );
        logoutBtn.setOnAction(e -> {
            if (AlertHelper.confirm("Log Out", "Sign out from admin console?")) {
                if (onLogout != null) onLogout.run();
            }
        });

        sideBar.getChildren().add(logoutBtn);
        root.setLeft(sideBar);

        // Top header bar
        HBox topBar = new HBox();
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(14, 24, 14, 24));
        topBar.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #e2e8f0;" +
                        "-fx-border-width: 0 0 1 0;"
        );
        pageTitleLabel = new Label("Dashboard");
        pageTitleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        Region topSpacer = new Region();
        HBox.setHgrow(topSpacer, Priority.ALWAYS);

        adminLabel = new Label("Administrator");
        adminLabel.setStyle("-fx-text-fill: #475569; -fx-font-weight: bold;");

        topBar.getChildren().addAll(pageTitleLabel, topSpacer, adminLabel);

        // Center content area
        contentArea = new StackPane();
        contentArea.setPadding(new Insets(20));

        BorderPane mainArea = new BorderPane();
        mainArea.setTop(topBar);
        mainArea.setCenter(contentArea);
        root.setCenter(mainArea);

        for (NavSection section : NavSection.values()) views.put(section, buildPlaceholder(section.getTitle()));
        navigateTo(NavSection.DASHBOARD);
    }

    private Button createNavigationButton(NavSection section, boolean nested) {
        Button btn = new Button(section.getTitle());
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setPadding(nested ? new Insets(8, 12, 8, 26) : new Insets(10, 14, 10, 14));
        btn.setOnAction(e -> navigateTo(section));
        applyInactiveStyle(btn);
        navButtons.put(section, btn);
        return btn;
    }

    private void addNavigationGroup(VBox navigation, String title, NavSection... sections) {
        Button groupButton = new Button(title + "  +");
        groupButton.setMaxWidth(Double.MAX_VALUE);
        groupButton.setAlignment(Pos.CENTER_LEFT);
        groupButton.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: #94a3b8;" +
                        "-fx-font-weight: bold; -fx-padding: 9 10; -fx-cursor: hand;"
        );
        VBox items = new VBox(2);
        items.setVisible(false);
        items.setManaged(false);
        for (NavSection section : sections) items.getChildren().add(createNavigationButton(section, true));
        navGroups.put(title, items);
        navGroupButtons.put(title, groupButton);
        groupButton.setOnAction(event -> {
            boolean expanded = !items.isVisible();
            items.setVisible(expanded);
            items.setManaged(expanded);
            groupButton.setText(title + (expanded ? "  -" : "  +"));
        });
        navigation.getChildren().addAll(groupButton, items);
    }

    public void registerView(NavSection section, Node viewNode) {
        Node workspace = DialogFormHost.compact(viewNode, section.getTitle());
        views.put(section, workspace);
        if (activeSection == section) {
            contentArea.getChildren().setAll(workspace);
        }
    }

    public void navigateTo(NavSection section) {
        activeSection = section;
        if (!section.getGroup().isEmpty()) setGroupExpanded(section.getGroup(), true);
        pageTitleLabel.setText(section.getTitle());
        navButtons.forEach((sec, btn) -> {
            if (sec == section) applyActiveStyleBtn(btn);
            else applyInactiveStyle(btn);
        });
        Node target = views.get(section);
        if (target != null) {
            contentArea.getChildren().setAll(target);
        }
    }

    private void setGroupExpanded(String title, boolean expanded) {
        VBox items = navGroups.get(title);
        Button button = navGroupButtons.get(title);
        if (items == null || button == null) return;
        items.setVisible(expanded);
        items.setManaged(expanded);
        button.setText(title + (expanded ? "  -" : "  +"));
    }

    private void applyActiveStyleBtn(Button btn) {
        btn.setStyle(
                "-fx-background-color: #2563eb;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 10 14;" +
                        "-fx-background-radius: 6;" +
                        "-fx-cursor: hand;"
        );
    }

    private void applyInactiveStyle(Button btn) {
        btn.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: #cbd5e1;" +
                        "-fx-padding: 10 14;" +
                        "-fx-background-radius: 6;" +
                        "-fx-cursor: hand;"
        );
    }

    private Node buildPlaceholder(String title) {
        Label label = new Label("Select a " + title.toLowerCase() + " page from the navigation.");
        label.setStyle("-fx-text-fill: #64748b; -fx-font-size: 15px;");
        StackPane box = new StackPane(label);
        box.setStyle("-fx-background-color: white; -fx-background-radius: 8; -fx-border-color: #e2e8f0; -fx-border-radius: 8;");
        return box;
    }

    public void setAdminDisplayName(String name) {
        adminLabel.setText(name);
    }

    public void setSchoolBadge(String schoolName) {
        schoolBadgeLabel.setText(schoolName != null && !schoolName.isBlank() ? schoolName.toUpperCase() : "ADMIN CONSOLE");
    }

    public void setOnLogout(Runnable onLogout) {
        this.onLogout = onLogout;
    }

    public void setContextBadge(String text) {
        adminLabel.setText(text == null || text.isBlank() ? "School Administrator" : text);
    }

    public Parent getRoot() {
        return root;
    }
}
