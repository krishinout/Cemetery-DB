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
import javafx.scene.image.Image;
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

    private String currentTab = "Burials";
    private boolean reportMode = false; // true when table is showing the revenue report list

    @FXML
    public void initialize() {
        String[] months = {"January","February","March","April","May","June",
                "July","August","September","October","November","December"};
        cbSearchMonth.setItems(FXCollections.observableArrayList(months));
        cbMonth.setItems(FXCollections.observableArrayList(months));

        cbSearchBy.valueProperty().addListener((obs, oldV, newV) -> {
            boolean dateMode = "Date (Month/Year)".equals(newV);
            textSearchBox.setVisible(!dateMode);
            textSearchBox.setManaged(!dateMode);
            dateSearchBox.setVisible(dateMode);
            dateSearchBox.setManaged(dateMode);

            txtSearch.clear();
            txtSearchYear.clear();
            cbSearchMonth.getSelectionModel().clearSelection();
            applySearchFilter();
        });

        txtSearch.textProperty().addListener((obs, oldV, newV) -> applySearchFilter());
        txtSearchYear.textProperty().addListener((obs, oldV, newV) -> applySearchFilter());
        cbSearchMonth.valueProperty().addListener((obs, oldV, newV) -> applySearchFilter());

        tabGroup.selectedToggleProperty().addListener((obs, oldV, newV) -> {
            reportMode = false;
            cbSearchBy.getSelectionModel().clearSelection();
            txtSearch.clear();
            txtSearchYear.clear();
            cbSearchMonth.getSelectionModel().clearSelection();

            if (newV == btnBurials) { currentTab = "Burials"; setupBurialTable(); }
            else if (newV == btnCremations) { currentTab = "Cremations"; setupCremationTable(); }
            else if (newV == btnPayments) { currentTab = "Payments"; setupPaymentTable(); }
        });

        setupBurialTable();
    }

    
    // =============== TABLE SETUPS ===============

    private void setupBurialTable() {
        cbSearchBy.setItems(FXCollections.observableArrayList(
                "All", "Date (Month/Year)", "Payment Status", "Type", "Apartment Unit", "Section"));

        tblRecords.getColumns().clear();
        TableColumn<Object, String> idCol = new TableColumn<>("Burial ID");
        idCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(((BurialRecord) d.getValue()).getBurialId())));
        TableColumn<Object, String> nameCol = new TableColumn<>("Deceased");
        nameCol.setCellValueFactory(d -> new SimpleStringProperty(((BurialRecord) d.getValue()).getLastName() + ", " + ((BurialRecord) d.getValue()).getFirstName()));
        TableColumn<Object, String> dateCol = new TableColumn<>("Burial Date");
        dateCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(((BurialRecord) d.getValue()).getDateOfBurial())));
        TableColumn<Object, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(d -> new SimpleStringProperty(((BurialRecord) d.getValue()).getBurialType()));
        TableColumn<Object, String> unitCol = new TableColumn<>("Unit/Section");
        unitCol.setCellValueFactory(d -> {
            BurialRecord r = (BurialRecord) d.getValue();
            return new SimpleStringProperty((r.getApartmentUnit() != null ? r.getApartmentUnit() : r.getLotNumber()) + " / " + (r.getSection() != null ? r.getSection() : "N/A"));
        });
        TableColumn<Object, String> statusCol = new TableColumn<>("Payment");
        statusCol.setCellValueFactory(d -> new SimpleStringProperty(((BurialRecord) d.getValue()).getPaymentStatus()));

        tblRecords.getColumns().addAll(idCol, nameCol, dateCol, typeCol, unitCol, statusCol);
        tblRecords.setTooltip(new Tooltip("Double-click a row to Edit it"));

        tblRecords.setRowFactory(tv -> {
            TableRow<Object> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && (!row.isEmpty())) openBurialForm((BurialRecord) row.getItem());
            });
            return row;
        });

        applySearchFilter();
    }

    private void setupCremationTable() {
        cbSearchBy.setItems(FXCollections.observableArrayList(
                "All", "Date (Month/Year)", "Payment Status", "Funeral Home"));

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
        tblRecords.setTooltip(new Tooltip("Double-click a row to Edit it"));

        tblRecords.setRowFactory(tv -> {
            TableRow<Object> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && (!row.isEmpty())) openCremationForm((CremationRecord) row.getItem());
            });
            return row;
        });

        applySearchFilter();
    }

    private void setupPaymentTable() {
        cbSearchBy.setItems(FXCollections.observableArrayList(
                "All", "Date (Month/Year)", "Type"));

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
        tblRecords.setTooltip(new Tooltip("Double-click a row to Edit it"));

        tblRecords.setRowFactory(tv -> {
            TableRow<Object> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && (!row.isEmpty())) openPaymentForm((PaymentRecord) row.getItem());
            });
            return row;
        });

        applySearchFilter();
    }

    // =============== REPORT LIST TABLE (satisfies proposal Section 4.0) ===============
    private void showRevenueReportTable(List<ReportRow> rows) {
        reportMode = true;
        tblRecords.getColumns().clear();
        TableColumn<Object, String> typeCol = new TableColumn<>("Record Type");
        typeCol.setCellValueFactory(d -> new SimpleStringProperty(((ReportRow) d.getValue()).getRecordType()));
        TableColumn<Object, String> idCol = new TableColumn<>("Record ID");
        idCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(((ReportRow) d.getValue()).getRecordId())));
        TableColumn<Object, String> nameCol = new TableColumn<>("Deceased");
        nameCol.setCellValueFactory(d -> new SimpleStringProperty(((ReportRow) d.getValue()).getDeceased()));
        TableColumn<Object, String> revCol = new TableColumn<>("Revenue");
        revCol.setCellValueFactory(d -> new SimpleStringProperty("₱" + ((ReportRow) d.getValue()).getRevenue().toPlainString()));

        tblRecords.getColumns().addAll(typeCol, idCol, nameCol, revCol);
        tblRecords.setItems(FXCollections.observableArrayList(rows));
        tblRecords.setTooltip(new Tooltip("Revenue report — list of burials/cremations with payments in the chosen month"));
    }

    // =============== SEARCH LOGIC ===============
    private void applySearchFilter() {
        if (reportMode) {
            // User is typing in search while report is displayed — return to normal view
            reportMode = false;
            if (currentTab.equals("Burials")) setupBurialTable();
            else if (currentTab.equals("Cremations")) setupCremationTable();
            else if (currentTab.equals("Payments")) setupPaymentTable();
            return;
        }
        try {
            String searchBy = cbSearchBy.getValue();
            if (searchBy == null || searchBy.equals("All")) {
                loadAllRecords();
                return;
            }

            if (searchBy.equals("Date (Month/Year)")) {
                if (cbSearchMonth.getValue() == null || txtSearchYear.getText().trim().isEmpty()) return;
                int month = cbSearchMonth.getSelectionModel().getSelectedIndex() + 1;
                int year = Integer.parseInt(txtSearchYear.getText().trim());

                if (currentTab.equals("Burials")) tblRecords.setItems(FXCollections.observableArrayList(burialDAO.findByMonthYear(month, year)));
                else if (currentTab.equals("Cremations")) tblRecords.setItems(FXCollections.observableArrayList(cremationDAO.findByMonthYear(month, year)));
                else if (currentTab.equals("Payments")) tblRecords.setItems(FXCollections.observableArrayList(paymentDAO.findByMonthYear(month, year)));
                return;
            }

            String text = txtSearch.getText().trim();
            if (text.isEmpty()) {
                loadAllRecords();
                return;
            }

            if (currentTab.equals("Burials")) {
                if (searchBy.equals("Payment Status")) {
                    tblRecords.setItems(FXCollections.observableArrayList(
                            burialDAO.findByPaymentStatus(normalizeStatus(text))));
                } else if (searchBy.equals("Type")) {
                    tblRecords.setItems(FXCollections.observableArrayList(
                            burialDAO.findByType(normalizeType(text))));
                } else if (searchBy.equals("Apartment Unit")) {
                    tblRecords.setItems(FXCollections.observableArrayList(
                            burialDAO.findByUnitSection(text, null)));
                } else if (searchBy.equals("Section")) {
                    tblRecords.setItems(FXCollections.observableArrayList(
                            burialDAO.findBySection(text)));
                } else {
                    loadAllRecords();
                }

            } else if (currentTab.equals("Cremations")) {
                if (searchBy.equals("Payment Status")) {
                    tblRecords.setItems(FXCollections.observableArrayList(
                            cremationDAO.findByPaymentStatus(normalizeStatus(text))));
                } else if (searchBy.equals("Funeral Home")) {
                    tblRecords.setItems(FXCollections.observableArrayList(
                            cremationDAO.findByFuneralHome(text)));
                } else {
                    loadAllRecords();
                }

            } else if (currentTab.equals("Payments")) {
                if (searchBy.equals("Type")) {
                    tblRecords.setItems(FXCollections.observableArrayList(
                            paymentDAO.findByType(normalizePaymentType(text))));
                } else {
                    loadAllRecords();
                }
            }

        } catch (NumberFormatException nfe) {
            // still typing the year
        } catch (Exception e) {
            e.printStackTrace();
            showError(e);
        }
    }

    private String normalizeStatus(String s) {
        if (s == null) return "Pending Payment";
        String t = s.trim().toLowerCase();
        if (t.startsWith("paid")) return "Paid";
        return "Pending Payment";
    }

    private String normalizeType(String s) {
        if (s == null) return "Niche";
        return s.trim().equalsIgnoreCase("apartment") ? "Apartment" : "Niche";
    }

    private String normalizePaymentType(String s) {
        if (s == null) return "Niche";
        String t = s.trim().toLowerCase();
        if (t.startsWith("apartment")) return "Apartment";
        if (t.startsWith("crem")) return "Cremation";
        return "Niche";
    }

    private void loadAllRecords() {
        try {
            if (currentTab.equals("Burials")) tblRecords.setItems(FXCollections.observableArrayList(burialDAO.findAll()));
            else if (currentTab.equals("Cremations")) tblRecords.setItems(FXCollections.observableArrayList(cremationDAO.findAll()));
            else if (currentTab.equals("Payments")) tblRecords.setItems(FXCollections.observableArrayList(paymentDAO.findAll()));
        } catch (Exception e) {
            e.printStackTrace();
            showError(e);
        }
    }

    // =============== REPORT ===============
    @FXML
    void onGenerate(ActionEvent event) {
        try {
            if (cbMonth.getValue() == null) throw new IllegalArgumentException("Pick a month.");
            if (txtYear.getText().trim().isEmpty()) throw new IllegalArgumentException("Enter a year.");
            int month = cbMonth.getSelectionModel().getSelectedIndex() + 1;
            int year = Integer.parseInt(txtYear.getText().trim());

            List<ReportRow> rows = reportDAO.revenueFor(year, month);
            BigDecimal total = ReportDAO.total(rows);

            long burials = rows.stream().filter(r -> "Burial".equals(r.getRecordType())).count();
            long cremations = rows.stream().filter(r -> "Cremation".equals(r.getRecordType())).count();

            lblBurialCount.setText(String.valueOf(burials));
            lblCremationCount.setText(String.valueOf(cremations));
            lblTotal.setText("₱" + total.toPlainString());

            // Proposal Section 4.0: show the per-record list in the table
            showRevenueReportTable(rows);
        } catch (NumberFormatException nfe) {
            showError(new IllegalArgumentException("Year must be a number (e.g., 2026)."));
        } catch (Exception e) {
            e.printStackTrace();
            showError(e);
        }
    }

    // =============== SIDEBAR ACTIONS ===============
    @FXML void onLogBurial(ActionEvent event) { openBurialForm(null); }
    @FXML void onLogCremation(ActionEvent event) { openCremationForm(null); }
    @FXML void onLogPayment(ActionEvent event) { openPaymentForm(null); }
    @FXML void onExit(ActionEvent event) { Platform.exit(); }

    // =============== FORM OPENERS ===============
    private void openBurialForm(BurialRecord record) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cemetery/LogBurial.fxml"));
            Parent root = loader.load();
            LogBurialController controller = loader.getController();
            controller.setOnSaveSuccess(() -> {
                if (currentTab.equals("Burials")) setupBurialTable();
            });
            if (record != null) controller.setBurialRecord(record);

            Stage stage = new Stage();
            applyIcon(stage);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle(record == null ? "Log New Burial" : "Edit Burial Record");
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
            showError(e);
        }
    }

    private void openCremationForm(CremationRecord record) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cemetery/LogCremation.fxml"));
            Parent root = loader.load();
            LogCremationController controller = loader.getController();
            controller.setOnSaveSuccess(() -> {
                if (currentTab.equals("Cremations")) setupCremationTable();
            });
            if (record != null) controller.setCremationRecord(record);

            Stage stage = new Stage();
            applyIcon(stage);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle(record == null ? "Log New Cremation" : "Edit Cremation Record");
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
            showError(e);
        }
    }

    private void openPaymentForm(PaymentRecord record) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cemetery/LogPayment.fxml"));
            Parent root = loader.load();
            LogPaymentController controller = loader.getController();
            controller.setOnSaveSuccess(() -> {
                if (currentTab.equals("Payments")) setupPaymentTable();
            });
            if (record != null) controller.setPaymentRecord(record);

            Stage stage = new Stage();
            applyIcon(stage);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle(record == null ? "Log New Payment" : "Edit Payment Record");
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
            showError(e);
        }
    }

    private void applyIcon(Stage stage) {
        stage.getIcons().add(new Image(getClass().getResourceAsStream("/cemetery/images/app_logo.png")));
    }

    private void showError(Exception e) {
        e.printStackTrace();
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle("Error");
        a.setHeaderText(null);
        a.setContentText(e.getMessage() != null ? e.getMessage() : e.toString());
        applyIcon((Stage) a.getDialogPane().getScene().getWindow());
        a.showAndWait();
    }
}
