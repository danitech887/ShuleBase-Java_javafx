package danitech.shulebase;

import danitech.shulebase.controller.main.MainController;
import danitech.shulebase.session.Sessions;
import danitech.shulebase.view.main.MainShellView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {
    private static final double WINDOW_WIDTH = 1260;
    private static final double WINDOW_HEIGHT = 650;

    @Override
    public void start(Stage primaryStage) {
        // Dev/debug school context while login screen is bypassed
        if (!Sessions.hasSchoolContext()) {
            Sessions.setSchoolContext(1L, "Danitech Academy");
        }

        MainShellView shell = new MainShellView();
        MainController mainController = new MainController(shell);

        Scene scene = new Scene(mainController.getRoot(), WINDOW_WIDTH, WINDOW_HEIGHT);
        primaryStage.setTitle("ShuleBase — " + Sessions.getSchoolName() + " (Admin)");
        primaryStage.setMinWidth(1024);
        primaryStage.setMinHeight(640);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}