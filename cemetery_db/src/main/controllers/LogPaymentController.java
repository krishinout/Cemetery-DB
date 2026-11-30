package cemetery.controllers;

import cemetery.dao.PaymentDAO;
import cemetery.model.PaymentRecord;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.math.BigDecimal;

public class LogPaymentController {

    @FXML private Label lblTitle;
    @FXML private TextField txtPayorName, txtAmount, txtBurialId, txtCremationId;
    @FXML private DatePicker dpPaymentDate;
    @FXML private ComboBox<String> cbPaymentType;

    private final PaymentDAO paymentDAO = new PaymentDAO();
    private Runnable onSaveSuccess;
    private PaymentRecord recordToEdit = null;

    @FXML
    public void initialize() {
        cbPaymentType.setItems(FXCollections.observableArrayList("Niche", "Apartment", "Cremation"));
        cbPaymentType.valueProperty().addListener((obs, oldV, newV) -> applyTypeRules(newV));
    }

    private void applyTypeRules(String type) {
        if (type == null) {
            txtBurialId.setDisable(false);
            txtCremationId.setDisable(false);
            return;
        }
        if (type.equals("Cremation")) {
            txtBurialId.clear();
            txtBurialId.setDisable(true);
            txtCremationId.setDisable(false);
        } else {
            txtCremationId.clear();
            txtCremationId.setDisable(true);
            txtBurialId.setDisable(false);
        }
    }

    public void setOnSaveSuccess(Runnable onSaveSuccess) {
        this.onSaveSuccess = onSaveSuccess;
    }

    public void setPaymentRecord(PaymentRecord record) {
        this.recordToEdit = record;
        lblTitle.setText("Edit Payment Record");

        txtPayorName.setText(record.getPayorName());
        dpPaymentDate.setValue(record.getPaymentDate());
        txtAmount.setText(record.getAmount().toString());
        cbPaymentType.setValue(record.getPaymentType());
        txtBurialId.setText(record.getBurialId() != null ? record.getBurialId().toString() : "");
        txtCremationId.setText(record.getCremationId() != null ? record.getCremationId().toString() : "");
        applyTypeRules(record.getPaymentType());
    }

    @FXML
    void onSave(ActionEvent event) {
        try {
            // --- field validation ---
            if (txtPayorName.getText().trim().isEmpty()) throw new IllegalArgumentException("Payor Name is required.");
            if (dpPaymentDate.getValue() == null)         throw new IllegalArgumentException("Payment Date is required.");
            if (txtAmount.getText().trim().isEmpty())     throw new IllegalArgumentException("Amount is required.");
            if (cbPaymentType.getValue() == null)         throw new IllegalArgumentException("Payment Type is required.");

            BigDecimal amount;
            try { amount = new BigDecimal(txtAmount.getText().trim()); }
            catch (NumberFormatException ex) { throw new IllegalArgumentException("Amount must be a number (e.g., 1500.00)."); }
            if (amount.signum() <= 0) throw new IllegalArgumentException("Amount must be greater than 0.");

            String type = cbPaymentType.getValue();
            String burialStr = txtBurialId.getText().trim();
            String cremStr   = txtCremationId.getText().trim();

            // --- cross-field rule matching chk_payment_target ---
            if (type.equals("Cremation")) {
                if (cremStr.isEmpty()) throw new IllegalArgumentException("Cremation ID is required for a Cremation payment.");
                if (!burialStr.isEmpty()) throw new IllegalArgumentException("Burial ID must be empty for a Cremation payment.");
            } else { // Niche or Apartment
                if (burialStr.isEmpty()) throw new IllegalArgumentException("Burial ID is required for a " + type + " payment.");
                if (!cremStr.isEmpty()) throw new IllegalArgumentException("Cremation ID must be empty for a " + type + " payment.");
            }

            Integer burialId = burialStr.isEmpty() ? null : Integer.valueOf(burialStr);
            Integer cremationId = cremStr.isEmpty() ? null : Integer.valueOf(cremStr);

            PaymentRecord r = (recordToEdit != null) ? recordToEdit : new PaymentRecord();
            r.setPayorName(txtPayorName.getText().trim());
            r.setPaymentDate(dpPaymentDate.getValue());
            r.setAmount(amount);
            r.setPaymentType(type);
            r.setBurialId(burialId);
            r.setCremationId(cremationId);

            if (recordToEdit != null) paymentDAO.update(r);
            else                       paymentDAO.insert(r);

            if (onSaveSuccess != null) onSaveSuccess.run();
            closeWindow();
        } catch (NumberFormatException nfe) {
            showError("Burial/Cremation ID must be a number.");
        } catch (Exception e) {
            e.printStackTrace();
            showError(e.getMessage() != null ? e.getMessage() : e.toString());
        }
    }

    @FXML
    void onCancel(ActionEvent event) { closeWindow(); }

    private void showError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        a.setHeaderText(null);
        a.showAndWait();
    }

    private void closeWindow() {
        Stage stage = (Stage) txtPayorName.getScene().getWindow();
        stage.close();
    }
}