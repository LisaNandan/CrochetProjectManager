import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class CrochetApp extends Application {
    @Override
    public void start(Stage stage) {
        Label label = new Label("Crochet Project Manager Ready!");
        Scene scene = new Scene(new StackPane(label), 600, 400);
        stage.setTitle("Crochet Project Manager");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
