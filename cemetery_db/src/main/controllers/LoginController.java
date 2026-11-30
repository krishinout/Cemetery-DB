package cemetery.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;

public class LoginController {

    @FXML private Button signInButton;

    @FXML
    void handleSignIn(ActionEvent event) throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource("/cemetery/DBApp.fxml"));
        Stage stage = (Stage) signInButton.getScene().getWindow();
        stage.setScene(new Scene(root, 1200, 800));
        stage.setResizable(true);
        stage.centerOnScreen();
    }
}
