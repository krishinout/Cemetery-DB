package cemetery.controllers;

import cemetery.dao.BurialDAO;
import cemetery.model.BurialRecord;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class LogBurialController {

    @FXML private Label lblTitle;
    @FXML private TextField txtLastName, txtFirstName, txtMiddleName, txtLotNumber, txtSection, txtApartmentUnit, txtPayorName;
    @FXML private DatePicker dpDateOfBirth, dpDateOfDeath, dpDateOfBurial;
    @FXML private ComboBox<String> cbBurialType, cbPaymentStatus;

    private final BurialDAO burialDAO = new BurialDAO();
    private Runnable onSaveSuccess;
    private BurialRecord recordToEdit = null; // Null means we are ADDING, not editing

    @FXML
    public void initialize() {
        cbBurialType.setItems(FXCollections.observableArrayList("Niche", "Apartment"));
        cbPaymentStatus.setItems(FXCollections.observableArrayList("Paid", "Pending Payment"));
    }

    public void setOnSaveSuccess(Runnable onSaveSuccess) {
        this.onSaveSuccess = onSaveSuccess;
    }

    // Call this method from DBAppController to switch to EDIT mode
    public void setBurialRecord(BurialRecord record) {
        this.recordToEdit = record;
        lblTitle.setText("Edit Burial Record");

        txtLastName.setText(record.getLastName());
        txtFirstName.setText(record.getFirstName());
        txtMiddleName.setText(record.getMiddleName());
        dpDateOfBirth.setValue(record.getDateOfBirth());
        dpDateOfDeath.setValue(record.getDateOfDeath());
        dpDateOfBurial.setValue(record.getDateOfBurial());
        cbBurialType.setValue(record.getBurialType());
        txtLotNumber.setText(record.getLotNumber());
        txtSection.setText(record.getSection());
        txtApartmentUnit.setText(record.getApartmentUnit());
        txtPayorName.setText(record.getPayorName());
        cbPaymentStatus.setValue(record.getPaymentStatus());
    }

    @FXML
    void onSave(ActionEvent event) {
        try {
            BurialRecord r;
            if (recordToEdit != null) {
                r = recordToEdit; // Update existing
            } else {
                r = new BurialRecord(); // Create new
            }

            r.setLastName(txtLastName.getText());
            r.setFirstName(txtFirstName.getText());
            r.setMiddleName(txtMiddleName.getText());
            r.setDateOfBirth(dpDateOfBirth.getValue());
            r.setDateOfDeath(dpDateOfDeath.getValue());
            r.setDateOfBurial(dpDateOfBurial.getValue());
            r.setBurialType(cbBurialType.getValue());
            r.setLotNumber(txtLotNumber.getText());
            r.setSection(txtSection.getText());
            r.setApartmentUnit(txtApartmentUnit.getText());
            r.setPayorName(txtPayorName.getText());
            r.setPaymentStatus(cbPaymentStatus.getValue());

            if (recordToEdit != null) {
                burialDAO.update(r);
            } else {
                burialDAO.insert(r);
            }

            if (onSaveSuccess != null) onSaveSuccess.run();
            closeWindow();
        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR, "Error saving record: " + e.getMessage());
            alert.showAndWait();
        }
    }

    @FXML
    void onCancel(ActionEvent event) {
        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) txtLastName.getScene().getWindow();
        stage.close();
    }
}