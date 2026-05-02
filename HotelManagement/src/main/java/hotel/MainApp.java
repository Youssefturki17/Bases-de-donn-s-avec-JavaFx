// MainApp.java
package hotel;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("/hotel/views/main.fxml")
        );
        BorderPane root = loader.load();
        Scene scene = new Scene(root, 1200, 700);
        scene.getStylesheets().add(
            getClass().getResource("/hotel/views/styles/style.css").toExternalForm()
        );
        primaryStage.setTitle("Gestion Hôtel");
        primaryStage.setScene(scene);
        primaryStage.setMaximized(true);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}