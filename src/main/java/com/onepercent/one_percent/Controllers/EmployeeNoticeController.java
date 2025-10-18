package com.onepercent.one_percent.Controllers;

import com.onepercent.one_percent.HelloApplication;
import com.onepercent.one_percent.models.Notice;
import com.onepercent.one_percent.services.NoticeService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Predicate;

public class EmployeeNoticeController {

    // -------- FXML refs (typed) --------
    @FXML private AnchorPane navigation;
    @FXML private AnchorPane rightPane;

    @FXML private Label employeeNameLabel;
    @FXML private Label headerStatusLabel;

    @FXML private DatePicker dpFrom;
    @FXML private DatePicker dpTo;
    @FXML private ComboBox<String> cmbType;    // model এ নেই, blank/All হিসেবে চালাবো
    @FXML private ComboBox<String> cmbStatus;  // model এ নেই, blank/All হিসেবে চালাবো
    @FXML private TextField txtSearch;

    @FXML private TableView<Notice> noticesTable;
    @FXML private TableColumn<Notice, Number> colId;
    @FXML private TableColumn<Notice, String> colDate;
    @FXML private TableColumn<Notice, String> colTitle;

    // extra columns যেগুলো model এ নেই — আমরা ফাঁকা রাখবো
    @FXML private TableColumn<Notice, String> colType;
    @FXML private TableColumn<Notice, String> colPriority;
    @FXML private TableColumn<Notice, String> colStatus;

    @FXML private Label lblPage;
    @FXML private Label lblRows;

    @FXML private Label viewTitle;
    @FXML private Label viewDate;
    @FXML private Label viewFrom;
    @FXML private Label viewType;
    @FXML private Label viewPriority;
    @FXML private Label viewStatus;
    @FXML private TextArea viewBody;

    @FXML private ListView<String> attachmentsList; // attachments model এ নেই; empty রাখবো

    // -------- Data/Paging --------
    private final NoticeService noticeService = new NoticeService();
    private final ObservableList<Notice> master = FXCollections.observableArrayList();
    private final FilteredList<Notice> filtered = new FilteredList<>(master, n -> true);

    private int pageSize = 20;
    private int currentPage = 1;

    private static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @FXML
    public void initialize() {
        // sidebar label (যদি session থাকে, এখানে সেট করো)
        employeeNameLabel.setText("Employee");

        // combo defaults
        cmbType.setItems(FXCollections.observableArrayList("All"));
        cmbType.getSelectionModel().selectFirst();
        cmbStatus.setItems(FXCollections.observableArrayList("All"));
        cmbStatus.getSelectionModel().selectFirst();

        // table bindings
        colId.setCellValueFactory(cd -> new javafx.beans.property.SimpleIntegerProperty(cd.getValue().getId()));
        colTitle.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(
                safe(cd.getValue().getTitle())
        ));
        colDate.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(
                cd.getValue().getCreatedAt()==null ? "" : DTF.format(cd.getValue().getCreatedAt())
        ));

        // extra columns blank
        if (colType != null) colType.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(""));
        if (colPriority != null) colPriority.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(""));
        if (colStatus != null) colStatus.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(""));

        // row select -> details
        noticesTable.getSelectionModel().selectedItemProperty().addListener((obs, old, cur) -> fillDetails(cur));

        // first load
        reload();

        info("Notices loaded.");
    }

    // -------- Navigation ----------
    @FXML void goDashboard(ActionEvent e){ HelloApplication.changeScene("employeedashboard.fxml"); }
    @FXML void goProjects(ActionEvent e){  HelloApplication.changeScene("employeeProjects.fxml"); }
    @FXML void goMyTasks(ActionEvent e){   HelloApplication.changeScene("employeeTasks.fxml"); }
    @FXML void goNotices(ActionEvent e){   /* already here */ }
    @FXML void goProfile(ActionEvent e){   HelloApplication.changeScene("employeeProfile.fxml"); }
    @FXML void goSettings(ActionEvent e){  HelloApplication.changeScene("employeeSettings.fxml"); }
    @FXML void logOutEvent(ActionEvent e){ HelloApplication.changeScene("login.fxml"); }

    // -------- Actions ----------
    @FXML
    void onApplyFilter(ActionEvent event) {
        Predicate<Notice> pred = buildPredicate();
        filtered.setPredicate(pred);
        currentPage = 1;
        refreshTable();
        info("Filter applied.");
    }

    @FXML
    void onClearFilter(ActionEvent event) {
        dpFrom.setValue(null);
        dpTo.setValue(null);
        txtSearch.clear();
        if (cmbType.getItems().size() > 0) cmbType.getSelectionModel().select("All");
        if (cmbStatus.getItems().size() > 0) cmbStatus.getSelectionModel().select("All");
        filtered.setPredicate(n -> true);
        currentPage = 1;
        refreshTable();
        info("Filter cleared.");
    }

    @FXML
    void onRefresh(ActionEvent event) {
        reload();
        info("Refreshed.");
    }

    @FXML
    void onPrevPage(ActionEvent event) {
        if (currentPage > 1) {
            currentPage--;
            refreshTable();
        }
    }

    @FXML
    void onNextPage(ActionEvent event) {
        int total = filtered.size();
        int maxPage = (int)Math.ceil(Math.max(1, total)/(double)pageSize);
        if (currentPage < maxPage) {
            currentPage++;
            refreshTable();
        }
    }

    @FXML
    void onOpenAll(ActionEvent event) {
        Notice sel = noticesTable.getSelectionModel().getSelectedItem();
        if (sel == null) { warn("Select a notice to open."); return; }
        // simple dialog to show full body
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("Notice: " + safe(sel.getTitle()));
        a.setHeaderText(DTF.format(sel.getCreatedAt()));
        a.setContentText(safe(sel.getBody()));
        a.showAndWait();
    }

    @FXML
    void onMarkRead(ActionEvent event) {
        // model/service-এ status নেই; তাই UI message-only
        ok("All visible notices marked as read (UI only).");
    }

    @FXML
    void onMarkReadSingle(ActionEvent event) {
        Notice sel = noticesTable.getSelectionModel().getSelectedItem();
        if (sel == null) { warn("Select a notice first."); return; }
        ok("Marked as read (UI only): #" + sel.getId());
    }

    @FXML
    void onDownloadAttachment(ActionEvent event) {
        // attachments নেই — message only
        warn("No attachments available.");
    }

    // -------- Internals ----------
    private void reload() {
        List<Notice> latest = noticeService.recent(500); // পর্যাপ্ত বাফার
        master.setAll(latest);
        filtered.setPredicate(n -> true);
        currentPage = 1;
        refreshTable();

        // first selection details
        if (!noticesTable.getItems().isEmpty()) {
            noticesTable.getSelectionModel().selectFirst();
        } else {
            clearDetails();
        }
    }

    private void refreshTable() {
        int total = filtered.size();
        int from = (currentPage - 1) * pageSize;
        if (from >= total && total > 0) {
            currentPage = 1;
            from = 0;
        }
        int to = Math.min(from + pageSize, total);

        if (total == 0) {
            noticesTable.setItems(FXCollections.observableArrayList());
            lblPage.setText("Page 0/0");
            lblRows.setText("0 rows");
            return;
        }

        ObservableList<Notice> page = FXCollections.observableArrayList(filtered.subList(from, to));
        noticesTable.setItems(page);

        int maxPage = (int) Math.ceil(total / (double) pageSize);
        lblPage.setText("Page " + currentPage + "/" + maxPage);
        lblRows.setText(total + " rows");
    }

    private Predicate<Notice> buildPredicate() {
        LocalDate f = dpFrom.getValue();
        LocalDate t = dpTo.getValue();
        String q = safe(txtSearch.getText()).toLowerCase();

        return n -> {
            // date range
            if (f != null && (n.getCreatedAt() == null || n.getCreatedAt().toLocalDate().isBefore(f))) return false;
            if (t != null && (n.getCreatedAt() == null || n.getCreatedAt().toLocalDate().isAfter(t)))  return false;

            // keyword on title/body
            if (!q.isEmpty()) {
                String title = safe(n.getTitle()).toLowerCase();
                String body  = safe(n.getBody()).toLowerCase();
                if (!(title.contains(q) || body.contains(q))) return false;
            }

            // type/status combos currently cosmetic only
            return true;
        };
    }

    private void fillDetails(Notice n) {
        if (n == null) { clearDetails(); return; }
        viewTitle.setText(safe(n.getTitle()));
        viewDate.setText(n.getCreatedAt()==null? "" : DTF.format(n.getCreatedAt()));
        viewFrom.setText("Admin");      // model-এ sender নেই, তাই Placeholder
        viewType.setText("");           // future field
        viewPriority.setText("");       // future field
        viewStatus.setText("");         // future field
        viewBody.setText(safe(n.getBody()));
        attachmentsList.setItems(FXCollections.observableArrayList()); // no attachments
    }

    private void clearDetails() {
        viewTitle.setText("");
        viewDate.setText("");
        viewFrom.setText("");
        viewType.setText("");
        viewPriority.setText("");
        viewStatus.setText("");
        viewBody.clear();
        attachmentsList.setItems(FXCollections.observableArrayList());
    }

    private String safe(String s){ return s==null? "": s; }

    private void info(String m){ headerStatusLabel.setStyle(""); headerStatusLabel.setText(m); }
    private void ok(String m){ headerStatusLabel.setStyle("-fx-text-fill:#177d3a;"); headerStatusLabel.setText(m); }
    private void warn(String m){ headerStatusLabel.setStyle("-fx-text-fill:#c77800;"); headerStatusLabel.setText("⚠ " + m); }
}