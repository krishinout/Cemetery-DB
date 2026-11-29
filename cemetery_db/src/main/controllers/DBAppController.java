package cemetery.controllers;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;

public class DBAppController {

    @FXML
    private Button exitBtn;

    @FXML
    private Button generateReportBtn;

    @FXML
    private Button logBurialBtn;

    @FXML
    private Button logCremationBtn;

    @FXML
    private Button logPaymentBtn;

    @FXML
    void onExit(ActionEvent event) {
        Platform.exit();
    }

    @FXML
    void onGenerateReport(ActionEvent event) {
        System.out.println("Generate report");
    }

    @FXML
    void onLogBurial(ActionEvent event) {
        System.out.println("Log burial");
    }

    @FXML
    void onLogCremation(ActionEvent event) {
        System.out.println("Log cremation");
    }

    @FXML
    void onLogPayment(ActionEvent event) {
        System.out.println("Log payment");
    }


}
