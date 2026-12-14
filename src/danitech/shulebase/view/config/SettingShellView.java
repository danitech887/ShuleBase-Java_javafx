package danitech.shulebase.view.config;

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
 * School & Settings shell containing Grade/Stream, Fee & Activities, Learning Areas & Strands,
 * and School Profile / Reg Config / Announcements.
 */
public class SettingShellView {
    private final VBox root;
    private final TabPane tabPane;
    private final Label activeSchoolBadge;

    private final GradeStreamView gradeStreamView;
    private final FeeSettingView feeSettingView;
    private final LearningAreaView learningAreaView;

    public SettingShellView() {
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

        Label hintLabel = new Label("School Configuration:");
        hintLabel.setStyle("-fx-text-fill: #64748b; -fx-font-weight: bold;");

        activeSchoolBadge = new Label("CBC School Setup — Grades, Streams, Fees, Learning Areas & Reg Formats");
        activeSchoolBadge.setStyle("-fx-text-fill: #0f172a; -fx-font-weight: bold;");

        contextBar.getChildren().addAll(hintLabel, activeSchoolBadge);

        tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        VBox.setVgrow(tabPane, Priority.ALWAYS);

        gradeStreamView = new GradeStreamView();
        feeSettingView = new FeeSettingView();
        learningAreaView = new LearningAreaView();
        tabPane.getTabs().addAll(
                createTab("Grade & Stream", gradeStreamView.getRoot()),
                createTab("Fee & Activities", feeSettingView.getRoot()),
                createTab("Learning Areas & Strands", learningAreaView.getRoot())
        );

        root.getChildren().addAll(contextBar, tabPane);
    }

    private Tab createTab(String title, Node content) {
        Tab tab = new Tab(title);
        tab.setContent(content);
        return tab;
    }

    public void setActiveSchoolBadge(String summary) {
        if (summary == null || summary.isBlank()) {
            activeSchoolBadge.setText("CBC School Setup — Grades, Streams, Fees, Learning Areas & Reg Formats");
        } else {
            activeSchoolBadge.setText(summary);
        }
    }

    public GradeStreamView getGradeStreamView() { return gradeStreamView; }
    public FeeSettingView getFeeSettingView() { return feeSettingView; }
    public LearningAreaView getLearningAreaView() { return learningAreaView; }
    public TabPane getTabPane() { return tabPane; }
    public Parent getRoot() { return root; }
}
