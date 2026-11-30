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
import java.util.stream.Collectors;
import java.util.ArrayList;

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
    @FXML private ComboBox<String> cbFilterValue;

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
            txtSearch.clear();
            txtSearchYear.clear();
            cbSearchMonth.getSelectionModel().clearSelection();
            cbFilterValue.getSelectionModel().clearSelection();

            if (newV == null || newV.equals("All")) {
                showSearchMode(true, false, false);
            } else if (newV.equals("Date (Month/Year)")) {
                showSearchMode(false, true, false);
            } else {
                List<String> opts = filterOptions(newV);
                cbFilterValue.setItems(FXCollections.observableArrayList(opts));
                cbFilterValue.setVisibleRowCount(Math.max(1, Math.min(opts.size(), 8)));
                cbFilterValue.setPromptText("Select " + newV);
                showSearchMode(false, false, true);
            }
            applySearchFilter();
        });

        cbFilterValue.valueProperty().addListener((obs, oldV, newV) -> applySearchFilter());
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

        // NEW: show which burial / cremation each payment belongs to
        TableColumn<Object, String> burialIdCol = new TableColumn<>("Burial ID");
        burialIdCol.setCellValueFactory(d -> {
            Integer id = ((PaymentRecord) d.getValue()).getBurialId();
            return new SimpleStringProperty(id == null ? "—" : id.toString());
        });
        TableColumn<Object, String> cremationIdCol = new TableColumn<>("Cremation ID");
        cremationIdCol.setCellValueFactory(d -> {
            Integer id = ((PaymentRecord) d.getValue()).getCremationId();
            return new SimpleStringProperty(id == null ? "—" : id.toString());
        });

        tblRecords.getColumns().addAll(idCol, payorCol, dateCol, amountCol, typeCol, burialIdCol, cremationIdCol);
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

            String value = cbFilterValue.getValue();
            if (value == null) {          // nothing picked yet, show everything
                loadAllRecords();
                return;
            }

            if (currentTab.equals("Burials")) {
                switch (searchBy) {
                    case "Payment Status":
                        tblRecords.setItems(FXCollections.observableArrayList(burialDAO.findByPaymentStatus(value))); break;
                    case "Type":
                        tblRecords.setItems(FXCollections.observableArrayList(burialDAO.findByType(value))); break;
                    case "Apartment Unit":
                        tblRecords.setItems(FXCollections.observableArrayList(burialDAO.findByUnitSection(value, null))); break;
                    case "Section":
                        tblRecords.setItems(FXCollections.observableArrayList(burialDAO.findBySection(value))); break;
                    default: loadAllRecords();
                }
            } else if (currentTab.equals("Cremations")) {
                switch (searchBy) {
                    case "Payment Status":
                        tblRecords.setItems(FXCollections.observableArrayList(cremationDAO.findByPaymentStatus(value))); break;
                    case "Funeral Home":
                        tblRecords.setItems(FXCollections.observableArrayList(cremationDAO.findByFuneralHome(value))); break;
                    default: loadAllRecords();
                }
            } else if (currentTab.equals("Payments")) {
                if (searchBy.equals("Type"))
                    tblRecords.setItems(FXCollections.observableArrayList(paymentDAO.findByType(value)));
                else loadAllRecords();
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
            String q = txtSearch.getText() == null ? "" : txtSearch.getText().trim().toLowerCase();

            if (currentTab.equals("Burials")) {
                List<BurialRecord> list = burialDAO.findAll();
                if (!q.isEmpty()) list = list.stream().filter(r -> matches(q,
                                String.valueOf(r.getBurialId()), r.getLastName(), r.getFirstName(), r.getMiddleName(),
                                r.getFirstName() + " " + r.getLastName(), r.getPayorName(), r.getBurialType(),
                                r.getLotNumber(), r.getSection(), r.getApartmentUnit(), r.getPaymentStatus()))
                        .collect(Collectors.toList());
                tblRecords.setItems(FXCollections.observableArrayList(list));

            } else if (currentTab.equals("Cremations")) {
                List<CremationRecord> list = cremationDAO.findAll();
                if (!q.isEmpty()) list = list.stream().filter(r -> matches(q,
                                String.valueOf(r.getCremationId()), r.getLastName(), r.getFirstName(), r.getMiddleName(),
                                r.getFirstName() + " " + r.getLastName(), r.getFuneralHome(), r.getPayorName(),
                                r.getPaymentStatus()))
                        .collect(Collectors.toList());
                tblRecords.setItems(FXCollections.observableArrayList(list));

            } else if (currentTab.equals("Payments")) {
                List<PaymentRecord> list = paymentDAO.findAll();
                if (!q.isEmpty()) list = list.stream().filter(r -> matches(q,
                                String.valueOf(r.getPaymentId()), r.getPayorName(), r.getPaymentType(),
                                String.valueOf(r.getAmount())))
                        .collect(Collectors.toList());
                tblRecords.setItems(FXCollections.observableArrayList(list));
            }
        } catch (Exception e) {
            e.printStackTrace();
            showError(e);
        }
    }

    // =============== REPORT ===============
    /** Report Summary card "Generate" button: updates ONLY the summary labels. */
    @FXML
    void onGenerate(ActionEvent event) {
        runReport(false);
    }

    /** Sidebar "Generate Report" button: updates the summary AND shows the report table. */
    @FXML
    void onGenerateReport(ActionEvent event) {
        runReport(true);
    }

    private void runReport(boolean showTable) {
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

            // Only the sidebar button replaces the table contents
            if (showTable) showRevenueReportTable(rows);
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

    private void showSearchMode(boolean text, boolean date, boolean dropdown) {
        textSearchBox.setVisible(text);     textSearchBox.setManaged(text);
        dateSearchBox.setVisible(date);     dateSearchBox.setManaged(date);
        cbFilterValue.setVisible(dropdown); cbFilterValue.setManaged(dropdown);
    }

    private List<String> filterOptions(String searchBy) {
        try {
            switch (searchBy) {
                case "Payment Status":  return List.of("Paid", "Pending Payment");
                case "Type":
                    return currentTab.equals("Payments")
                            ? List.of("Niche", "Apartment", "Cremation")
                            : List.of("Niche", "Apartment");
                case "Section":         return burialDAO.distinctSections();
                case "Apartment Unit":  return burialDAO.distinctUnits();
                case "Funeral Home":    return cremationDAO.distinctFuneralHomes();
            }
        } catch (Exception e) {
            showError(e);
        }
        return new ArrayList<>();
    }

    private boolean matches(String q, String... fields) {
        for (String f : fields)
            if (f != null && f.toLowerCase().contains(q)) return true;
        return false;
    }
}
