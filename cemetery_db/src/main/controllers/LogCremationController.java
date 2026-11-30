package cemetery.controllers;

import cemetery.dao.CremationDAO;
import cemetery.model.CremationRecord;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class LogCremationController {

    @FXML private Label lblTitle;
    @FXML private TextField txtLastName, txtFirstName, txtMiddleName, txtFuneralHome, txtPayorName;
    @FXML private DatePicker dpDateOfBirth, dpDateOfDeath, dpDateOfCremation;
    @FXML private ComboBox<String> cbPaymentStatus;

    private final CremationDAO cremationDAO = new CremationDAO();
    private Runnable onSaveSuccess;
    private CremationRecord recordToEdit = null;

    @FXML
    public void initialize() {
        cbPaymentStatus.setItems(FXCollections.observableArrayList("Paid", "Pending Payment"));
    }

    public void setOnSaveSuccess(Runnable r) { this.onSaveSuccess = r; }

    public void setCremationRecord(CremationRecord record) {
        this.recordToEdit = record;
        lblTitle.setText("Edit Cremation Record");

        txtLastName.setText(record.getLastName());
        txtFirstName.setText(record.getFirstName());
        txtMiddleName.setText(record.getMiddleName());
        dpDateOfBirth.setValue(record.getDateOfBirth());
        dpDateOfDeath.setValue(record.getDateOfDeath());
        dpDateOfCremation.setValue(record.getDateOfCremation());
        txtFuneralHome.setText(record.getFuneralHome());
        txtPayorName.setText(record.getPayorName());
        cbPaymentStatus.setValue(record.getPaymentStatus());
    }

    @FXML
    void onSave(ActionEvent event) {
        try {
            if (txtLastName.getText().trim().isEmpty())   throw new IllegalArgumentException("Last Name is required.");
            if (txtFirstName.getText().trim().isEmpty())  throw new IllegalArgumentException("First Name is required.");
            if (dpDateOfBirth.getValue() == null)         throw new IllegalArgumentException("Date of Birth is required.");
            if (dpDateOfDeath.getValue() == null)         throw new IllegalArgumentException("Date of Death is required.");
            if (dpDateOfCremation.getValue() == null)     throw new IllegalArgumentException("Date of Cremation is required.");
            if (txtFuneralHome.getText().trim().isEmpty()) throw new IllegalArgumentException("Funeral Home is required.");
            if (txtPayorName.getText().trim().isEmpty())  throw new IllegalArgumentException("Payor Name is required.");
            if (cbPaymentStatus.getValue() == null)       throw new IllegalArgumentException("Payment Status is required.");

            if (dpDateOfDeath.getValue().isBefore(dpDateOfBirth.getValue()))
                throw new IllegalArgumentException("Date of Death cannot be before Date of Birth.");
            if (dpDateOfCremation.getValue().isBefore(dpDateOfDeath.getValue()))
                throw new IllegalArgumentException("Date of Cremation cannot be before Date of Death.");

            CremationRecord r = (recordToEdit != null) ? recordToEdit : new CremationRecord();
            r.setLastName(txtLastName.getText().trim());
            r.setFirstName(txtFirstName.getText().trim());
            r.setMiddleName(emptyToNull(txtMiddleName.getText()));
            r.setDateOfBirth(dpDateOfBirth.getValue());
            r.setDateOfDeath(dpDateOfDeath.getValue());
            r.setDateOfCremation(dpDateOfCremation.getValue());
            r.setFuneralHome(txtFuneralHome.getText().trim());
            r.setPayorName(txtPayorName.getText().trim());
            r.setPaymentStatus(cbPaymentStatus.getValue());

            if (recordToEdit != null) cremationDAO.update(r);
            else                       cremationDAO.insert(r);

            if (onSaveSuccess != null) onSaveSuccess.run();
            closeWindow();
        } catch (Exception e) {
            e.printStackTrace();
            showError(e.getMessage() != null ? e.getMessage() : e.toString());
        }
    }

    @FXML void onCancel(ActionEvent event) { closeWindow(); }

    private String emptyToNull(String s) { return (s == null || s.trim().isEmpty()) ? null : s.trim(); }

    private void showError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        a.setHeaderText(null);
        a.showAndWait();
    }

    private void closeWindow() {
        Stage stage = (Stage) txtLastName.getScene().getWindow();
        stage.close();
    }
}