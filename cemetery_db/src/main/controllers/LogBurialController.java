package cemetery.controllers;

import cemetery.dao.BurialDAO;
import cemetery.model.BurialRecord;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.SQLIntegrityConstraintViolationException;

public class LogBurialController {

    @FXML private Label lblTitle;
    @FXML private TextField txtLastName, txtFirstName, txtMiddleName, txtLotNumber, txtSection, txtApartmentUnit, txtPayorName;
    @FXML private DatePicker dpDateOfBirth, dpDateOfDeath, dpDateOfBurial;
    @FXML private ComboBox<String> cbBurialType, cbPaymentStatus;

    private final BurialDAO burialDAO = new BurialDAO();
    private Runnable onSaveSuccess;
    private BurialRecord recordToEdit = null;

    @FXML
    public void initialize() {
        cbBurialType.setItems(FXCollections.observableArrayList("Niche", "Apartment"));
        cbPaymentStatus.setItems(FXCollections.observableArrayList("Paid", "Pending Payment"));
        cbBurialType.valueProperty().addListener((obs, oldV, newV) -> applyTypeRules(newV));
        applyTypeRules(null);
    }

    /** Greys out the location fields that don't apply to the chosen burial type. */
    private void applyTypeRules(String type) {
        if (type == null) {
            txtLotNumber.setDisable(false);
            txtApartmentUnit.setDisable(false);
            return;
        }
        if (type.equals("Niche")) {
            txtApartmentUnit.clear();
            txtApartmentUnit.setDisable(true);
            txtLotNumber.setDisable(false);
        } else { // Apartment
            txtLotNumber.clear();
            txtLotNumber.setDisable(true);
            txtApartmentUnit.setDisable(false);
        }
    }

    public void setOnSaveSuccess(Runnable r) { this.onSaveSuccess = r; }

    public void setBurialRecord(BurialRecord record) {
        this.recordToEdit = record;
        lblTitle.setText("Edit Burial Record");

        // Set the type FIRST: its listener clears the field that doesn't apply.
        cbBurialType.setValue(record.getBurialType());

        txtLastName.setText(nz(record.getLastName()));
        txtFirstName.setText(nz(record.getFirstName()));
        txtMiddleName.setText(nz(record.getMiddleName()));
        dpDateOfBirth.setValue(record.getDateOfBirth());
        dpDateOfDeath.setValue(record.getDateOfDeath());
        dpDateOfBurial.setValue(record.getDateOfBurial());
        txtLotNumber.setText(nz(record.getLotNumber()));
        txtSection.setText(nz(record.getSection()));
        txtApartmentUnit.setText(nz(record.getApartmentUnit()));
        txtPayorName.setText(nz(record.getPayorName()));
        cbPaymentStatus.setValue(record.getPaymentStatus());
    }

    @FXML
    void onSave(ActionEvent event) {
        try {
            // --- required fields ---
            if (val(txtLastName).isEmpty())   throw new IllegalArgumentException("Last Name is required.");
            if (val(txtFirstName).isEmpty())  throw new IllegalArgumentException("First Name is required.");
            if (dpDateOfBirth.getValue() == null)  throw new IllegalArgumentException("Date of Birth is required.");
            if (dpDateOfDeath.getValue() == null)  throw new IllegalArgumentException("Date of Death is required.");
            if (dpDateOfBurial.getValue() == null) throw new IllegalArgumentException("Date of Burial is required.");
            if (cbBurialType.getValue() == null)   throw new IllegalArgumentException("Type is required.");
            if (val(txtPayorName).isEmpty())  throw new IllegalArgumentException("Payor Name is required.");
            if (cbPaymentStatus.getValue() == null) throw new IllegalArgumentException("Payment Status is required.");

            // --- date order ---
            if (dpDateOfDeath.getValue().isBefore(dpDateOfBirth.getValue()))
                throw new IllegalArgumentException("Date of Death cannot be before Date of Birth.");
            if (dpDateOfBurial.getValue().isBefore(dpDateOfDeath.getValue()))
                throw new IllegalArgumentException("Date of Burial cannot be before Date of Death.");

            // --- location shape must match burial type (chk_burial_location) ---
            String type = cbBurialType.getValue();
            String lot  = val(txtLotNumber);
            String sec  = val(txtSection);
            String unit = val(txtApartmentUnit);

            if (sec.isEmpty()) throw new IllegalArgumentException("Section is required.");

            if (type.equals("Niche")) {
                if (lot.isEmpty())   throw new IllegalArgumentException("Lot Number is required for a Niche burial.");
                if (!unit.isEmpty()) throw new IllegalArgumentException("Apartment Unit must be empty for a Niche burial.");
            } else { // Apartment
                if (unit.isEmpty())  throw new IllegalArgumentException("Apartment Unit is required for an Apartment burial.");
                if (!lot.isEmpty())  throw new IllegalArgumentException("Lot Number must be empty for an Apartment burial.");
            }

            BurialRecord r = (recordToEdit != null) ? recordToEdit : new BurialRecord();
            r.setLastName(val(txtLastName));
            r.setFirstName(val(txtFirstName));
            r.setMiddleName(emptyToNull(txtMiddleName.getText()));
            r.setDateOfBirth(dpDateOfBirth.getValue());
            r.setDateOfDeath(dpDateOfDeath.getValue());
            r.setDateOfBurial(dpDateOfBurial.getValue());
            r.setBurialType(type);
            r.setLotNumber(emptyToNull(lot));
            r.setSection(emptyToNull(sec));
            r.setApartmentUnit(emptyToNull(unit));
            r.setPayorName(val(txtPayorName));
            r.setPaymentStatus(cbPaymentStatus.getValue());

            if (recordToEdit != null) burialDAO.update(r);
            else                       burialDAO.insert(r);

            if (onSaveSuccess != null) onSaveSuccess.run();
            closeWindow();
        } catch (SQLIntegrityConstraintViolationException dbErr) {
            String msg = dbErr.getMessage() == null ? "" : dbErr.getMessage();
            if (msg.contains("uq_burial_niche_location"))
                showError("This Niche slot (Section + Lot Number) is already occupied. Choose a different slot.");
            else if (msg.contains("uq_burial_apartment_unit"))
                showError("This Apartment Unit in that Section is already occupied. Choose a different unit.");
            else
                showError("Database constraint violation: " + msg);
        } catch (Exception e) {
            e.printStackTrace();
            showError(e.getMessage() != null ? e.getMessage() : e.toString());
        }
    }

    @FXML void onCancel(ActionEvent event) { closeWindow(); }

    // ---- null-safe helpers ----
    private static String nz(String s) { return s == null ? "" : s; }
    private static String val(TextField f) { return f.getText() == null ? "" : f.getText().trim(); }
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