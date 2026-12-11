package danitech.shulebase;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
public final class Main extends Application{
    @Override
    public void start (Stage stage){
        Label label = new Label("ShuleBase -Launcger javafx ok");
        Scene scene = new Scene(new StackPane(label),800,500);
        stage.setTitle("ShuleBase");
        stage.setScene(scene);
        stage.show();
    }
}
