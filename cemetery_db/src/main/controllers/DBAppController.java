package cemetery.controllers;

import cemetery.dao.BurialDAO;
import cemetery.dao.CremationDAO;
import cemetery.dao.PaymentDAO;
import cemetery.dao.ReportDAO;
import cemetery.model.BurialRecord;
import cemetery.model.CremationRecord;
import cemetery.model.PaymentRecord;
import cemetery.model.ReportRow;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.util.List;

public class DBAppController {

    // Tabs
    @FXML private ToggleButton btnBurials, btnCremations, btnPayments;
    @FXML private ToggleGroup tabGroup;

    // Search bar
    @FXML private ComboBox<String> cbSearchBy;
    @FXML private TextField txtSearch;
    @FXML private ComboBox<String> cbSearchMonth;
    @FXML private TextField txtSearchYear;
    @FXML private StackPane textSearchBox;
    @FXML private HBox dateSearchBox;

    // Table
    @FXML private TableView<Object> tblRecords;

    // Report summary card
    @FXML private ComboBox<String> cbMonth;
    @FXML private TextField txtYear;
    @FXML private Label lblBurialCount, lblCremationCount, lblTotal;

    private final BurialDAO burialDAO = new BurialDAO();
    private final CremationDAO cremationDAO = new CremationDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final ReportDAO reportDAO = new ReportDAO();

    @FXML
    public void initialize() {
        String[] months = {"January","February","March","April","May","June",
                "July","August","September","October","November","December"};
        cbSearchMonth.setItems(FXCollections.observableArrayList(months));
        cbMonth.setItems(FXCollections.observableArrayList(months));

        cbSearchBy.setItems(FXCollections.observableArrayList(
                "All", "Date (Month/Year)", "Payment Status", "Type"));

        cbSearchBy.valueProperty().addListener((obs, oldV, newV) -> {
            boolean dateMode = "Date (Month/Year)".equals(newV);
            textSearchBox.setVisible(!dateMode);
            textSearchBox.setManaged(!dateMode);
            dateSearchBox.setVisible(dateMode);
            dateSearchBox.setManaged(dateMode);
        });

        tabGroup.selectedToggleProperty().addListener((obs, oldV, newV) -> {
            if (newV == btnBurials) setupBurialTable();
            else if (newV == btnCremations) setupCremationTable();
            else if (newV == btnPayments) setupPaymentTable();
        });

        setupBurialTable();
    }

    private void setupBurialTable() {
        tblRecords.getColumns().clear();
        TableColumn<Object, String> idCol = new TableColumn<>("Burial ID");
        idCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(((BurialRecord) d.getValue()).getBurialId())));
        TableColumn<Object, String> nameCol = new TableColumn<>("Deceased");
        nameCol.setCellValueFactory(d -> new SimpleStringProperty(((BurialRecord) d.getValue()).getLastName() + ", " + ((BurialRecord) d.getValue()).getFirstName()));
        TableColumn<Object, String> dateCol = new TableColumn<>("Burial Date");
        dateCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(((BurialRecord) d.getValue()).getDateOfBurial())));
        TableColumn<Object, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(d -> new SimpleStringProperty(((BurialRecord) d.getValue()).getBurialType()));
        TableColumn<Object, String> statusCol = new TableColumn<>("Payment");
        statusCol.setCellValueFactory(d -> new SimpleStringProperty(((BurialRecord) d.getValue()).getPaymentStatus()));

        tblRecords.getColumns().addAll(idCol, nameCol, dateCol, typeCol, statusCol);
        try { tblRecords.setItems(FXCollections.observableArrayList(burialDAO.findAll())); }
        catch (Exception e) { showError(e); }
    }

    private void setupCremationTable() {
        tblRecords.getColumns().clear();
        TableColumn<Object, String> idCol = new TableColumn<>("Cremation ID");
        idCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(((CremationRecord) d.getValue()).getCremationId())));
        TableColumn<Object, String> nameCol = new TableColumn<>("Deceased");
        nameCol.setCellValueFactory(d -> new SimpleStringProperty(((CremationRecord) d.getValue()).getLastName() + ", " + ((CremationRecord) d.getValue()).getFirstName()));
        TableColumn<Object, String> homeCol = new TableColumn<>("Funeral Home");
        homeCol.setCellValueFactory(d -> new SimpleStringProperty(((CremationRecord) d.getValue()).getFuneralHome()));
        TableColumn<Object, String> dateCol = new TableColumn<>("Cremation Date");
        dateCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(((CremationRecord) d.getValue()).getDateOfCremation())));
        TableColumn<Object, String> statusCol = new TableColumn<>("Payment");
        statusCol.setCellValueFactory(d -> new SimpleStringProperty(((CremationRecord) d.getValue()).getPaymentStatus()));

        tblRecords.getColumns().addAll(idCol, nameCol, homeCol, dateCol, statusCol);
        try { tblRecords.setItems(FXCollections.observableArrayList(cremationDAO.findAll())); }
        catch (Exception e) { showError(e); }
    }

    private void setupPaymentTable() {
        tblRecords.getColumns().clear();
        TableColumn<Object, String> idCol = new TableColumn<>("Payment ID");
        idCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(((PaymentRecord) d.getValue()).getPaymentId())));
        TableColumn<Object, String> payorCol = new TableColumn<>("Payor");
        payorCol.setCellValueFactory(d -> new SimpleStringProperty(((PaymentRecord) d.getValue()).getPayorName()));
        TableColumn<Object, String> dateCol = new TableColumn<>("Payment Date");
        dateCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(((PaymentRecord) d.getValue()).getPaymentDate())));
        TableColumn<Object, String> amountCol = new TableColumn<>("Amount");
        amountCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(((PaymentRecord) d.getValue()).getAmount())));
        TableColumn<Object, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(d -> new SimpleStringProperty(((PaymentRecord) d.getValue()).getPaymentType()));

        tblRecords.getColumns().addAll(idCol, payorCol, dateCol, amountCol, typeCol);
        try { tblRecords.setItems(FXCollections.observableArrayList(paymentDAO.findAll())); }
        catch (Exception e) { showError(e); }
    }

    @FXML
    void onGenerate(ActionEvent event) {
        try {
            int month = cbMonth.getSelectionModel().getSelectedIndex() + 1;
            int year = Integer.parseInt(txtYear.getText().trim());
            if (month <= 0) throw new IllegalArgumentException("Pick a month.");

            List<ReportRow> rows = reportDAO.revenueFor(year, month);
            BigDecimal total = ReportDAO.total(rows);

            long burials = rows.stream().filter(r -> "Burial".equals(r.getRecordType())).count();
            long cremations = rows.stream().filter(r -> "Cremation".equals(r.getRecordType())).count();

            lblBurialCount.setText(String.valueOf(burials));
            lblCremationCount.setText(String.valueOf(cremations));
            lblTotal.setText("₱" + total.toPlainString());
        } catch (Exception e) { showError(e); }
    }

    @FXML
    void onLogBurial(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cemetery/LogBurial.fxml"));
            Parent root = loader.load();

            LogBurialController controller = loader.getController();
            controller.setOnSaveSuccess(this::setupBurialTable);

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("Log New Burial");
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (Exception e) {
            showError(e);
        }
    }

    @FXML void onLogCremation(ActionEvent event) { System.out.println("Log cremation clicked"); }
    @FXML void onLogPayment(ActionEvent event) { System.out.println("Log payment clicked"); }
    @FXML void onExit(ActionEvent event) { Platform.exit(); }

    private void showError(Exception e) {
        e.printStackTrace();
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle("Error");
        a.setHeaderText(null);
        a.setContentText(e.getMessage() != null ? e.getMessage() : e.toString());
        a.showAndWait();
    }
}
