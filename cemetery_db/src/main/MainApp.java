package cemetery;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.image.Image;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource("/cemetery/Login.fxml"));
        stage.setTitle("Cemetery Records Management System");
        stage.getIcons().add(new Image(getClass().getResourceAsStream("/cemetery/images/app_logo.png")));
        stage.setScene(new Scene(root, 600, 400)); // Keep login small
        stage.setResizable(false);
        stage.centerOnScreen();
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

