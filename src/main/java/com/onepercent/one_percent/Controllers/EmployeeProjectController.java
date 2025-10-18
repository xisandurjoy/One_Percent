package com.onepercent.one_percent.Controllers;

import com.onepercent.one_percent.HelloApplication;
import com.onepercent.one_percent.models.Project;
import com.onepercent.one_percent.services.ProjectService;
// যদি Session ইউটিল তোমার প্যাকেজে আলাদা থাকে, সেটা ইমপোর্ট করো
import com.onepercent.one_percent.session.Session;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class EmployeeProjectController {

    // ====== FXML refs ======
    @FXML private MenuButton btnExport;
    @FXML private Button btnNext, btnPrev, btnRefresh, btnOpenKanban, btnOpenTasks;
    @FXML private ComboBox<String> cmbClient, cmbStatus;
    @FXML private DatePicker dpFrom, dpTo;
    @FXML private TextField txtSearch;
    @FXML private Label employeeNameLabel, headerStatusLabel, lblPage, lblRows;
    @FXML private TableView<Project> projectsTable;
    @FXML private TableColumn<Project, Number> colId;
    @FXML private TableColumn<Project, String>  colName, colClient, colStatus;
    @FXML private TableColumn<Project, LocalDate> colDeadline; // due date দেখাই

    // Right-side view labels
    @FXML private Label viewName, viewClient, viewManager, viewStatus, viewDeadline, viewBudget;
    @FXML private TextArea viewDesc;

    // ====== Services / Data ======
    private final ProjectService projectService = new ProjectService();

    private final ObservableList<Project> all = FXCollections.observableArrayList();
    private final ObservableList<Project> filtered = FXCollections.observableArrayList();
    private final ObservableList<Project> pageItems = FXCollections.observableArrayList();

    // simple paging
    private int pageIndex = 0;
    private final int pageSize = 15;

    // যদি employee প্যানেল; শুধু assigned দেখাতে চাই
    private final boolean showOnlyAssigned = true;

    // ====== Init ======
    @FXML
    public void initialize() {
        setupTable();
        setupSelections();
        loadData();
        hookRowSelection();
        updateHeader("Ready");
    }

    private void setupTable() {
        // columns
        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colName.setCellValueFactory(c -> new SimpleStringProperty(nv(c.getValue().getName())));
        colClient.setCellValueFactory(c -> new SimpleStringProperty(nv(c.getValue().getClientName())));
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(nv(c.getValue().getStatus())));
        colDeadline.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getDueDate()));

        projectsTable.setItems(pageItems);
        projectsTable.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> showDetails(n));
    }

    private void setupSelections() {
        // স্ট্যাটাস preset — চাইলে DB থেকেও টেনে আনতে পারো
        cmbStatus.getItems().setAll("All","Planned","Ongoing","Completed","Hold","Cancelled");
        cmbStatus.getSelectionModel().selectFirst();

        // client list ডেটা থেকে আসবে (loadData() পরে আবার সেট করব)
        cmbClient.getItems().setAll("All");
        cmbClient.getSelectionModel().selectFirst();
    }

    private void loadData() {
        try {
            final int empId = currentEmployeeId();
            List<Project> list = showOnlyAssigned
                    ? projectService.listForEmployee(empId)
                    : projectService.listAll();

            all.setAll(list);
            // employee name label (optional, যদি Session-এ থাকে)
            if (employeeNameLabel != null) {
                String who = Session.currentEmployeeName();
                employeeNameLabel.setText(who == null || who.isBlank() ? "Employee" : who);
            }

            // client dropdown unique list
            List<String> clients = new ArrayList<>();
            clients.add("All");
            clients.addAll(all.stream()
                    .map(Project::getClientName)
                    .filter(Objects::nonNull)
                    .filter(s -> !s.isBlank())
                    .distinct()
                    .sorted(String::compareToIgnoreCase)
                    .collect(Collectors.toList()));
            cmbClient.getItems().setAll(clients);
            if (cmbClient.getSelectionModel().isEmpty()) cmbClient.getSelectionModel().selectFirst();

            applyFilterAndRender();
            updateHeader("Loaded " + all.size() + " projects");
        } catch (Exception ex) {
            error("Load failed: " + ex.getMessage());
        }
    }

    private int currentEmployeeId() {
        return Session.currentEmployeeId(); // তোমার Session ইউটিল থেকে
    }

    // ====== Filtering / Paging ======
    private void applyFilterAndRender() {
        // filter
        String q = nv(txtSearch.getText()).toLowerCase(Locale.ROOT);
        String statusSel = sel(cmbStatus);
        String clientSel = sel(cmbClient);
        LocalDate from = dpFrom == null ? null : dpFrom.getValue();
        LocalDate to   = dpTo   == null ? null : dpTo.getValue();

        filtered.setAll(all.stream().filter(p -> {
            boolean ok = true;

            if (!q.isBlank()) {
                ok &= (s(p.getName()).contains(q) ||
                        s(p.getClientName()).contains(q) ||
                        s(p.getStatus()).contains(q) ||
                        s(p.getPriority()).contains(q));
            }
            if (statusSel != null && !"All".equalsIgnoreCase(statusSel)) {
                ok &= statusSel.equalsIgnoreCase(nv(p.getStatus()));
            }
            if (clientSel != null && !"All".equalsIgnoreCase(clientSel)) {
                ok &= clientSel.equalsIgnoreCase(nv(p.getClientName()));
            }
            if (from != null) {
                LocalDate due = p.getDueDate();
                ok &= (due == null || !due.isBefore(from)); // due >= from (null মানে পাস)
            }
            if (to != null) {
                LocalDate due = p.getDueDate();
                ok &= (due == null || !due.isAfter(to)); // due <= to
            }
            return ok;
        }).collect(Collectors.toList()));

        // reset to first page if current page out of range
        if (pageIndex < 0) pageIndex = 0;
        int maxPage = Math.max(0, (filtered.size() - 1) / pageSize);
        if (pageIndex > maxPage) pageIndex = 0;

        renderPage();
        lblRows.setText(String.valueOf(filtered.size()));
    }

    private void renderPage() {
        pageItems.clear();
        int from = pageIndex * pageSize;
        int to = Math.min(from + pageSize, filtered.size());
        if (from < to) pageItems.addAll(filtered.subList(from, to));
        lblPage.setText((filtered.isEmpty() ? 0 : (pageIndex + 1)) + "/" + Math.max(1, (int)Math.ceil(filtered.size() / (double)pageSize)));
    }

    // ====== Details panel ======
    private void hookRowSelection() {
        if (projectsTable == null) return;
        projectsTable.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> showDetails(sel));
    }

    private void showDetails(Project p) {
        if (p == null) {
            clearDetails();
            return;
        }
        if (viewName != null)       viewName.setText(nv(p.getName()));
        if (viewClient != null)     viewClient.setText(nv(p.getClientName()));
        if (viewManager != null)    viewManager.setText(nv(p.getManagerName()));
        if (viewStatus != null)     viewStatus.setText(nv(p.getStatus()));
        if (viewDeadline != null)   viewDeadline.setText(p.getDueDate() == null ? "-" : p.getDueDate().toString());
        if (viewBudget != null)     viewBudget.setText(String.format(Locale.US, "%.2f", p.getBudget()));
        if (viewDesc != null)       viewDesc.setText(nv(p.getPriority()) + (p.getPriority()==null||p.getPriority().isBlank() ? "" : " priority"));
    }

    private void clearDetails() {
        if (viewName != null)       viewName.setText("");
        if (viewClient != null)     viewClient.setText("");
        if (viewManager != null)    viewManager.setText("");
        if (viewStatus != null)     viewStatus.setText("");
        if (viewDeadline != null)   viewDeadline.setText("");
        if (viewBudget != null)     viewBudget.setText("");
        if (viewDesc != null)       viewDesc.clear();
    }

    // ====== Actions from FXML ======
    @FXML private void onRefresh(ActionEvent e) { loadData(); }

    @FXML private void onApplyFilter(ActionEvent e) { pageIndex = 0; applyFilterAndRender(); }

    @FXML private void onClearFilter(ActionEvent e) {
        txtSearch.clear();
        if (cmbStatus != null) cmbStatus.getSelectionModel().selectFirst();
        if (cmbClient != null) cmbClient.getSelectionModel().selectFirst();
        if (dpFrom != null) dpFrom.setValue(null);
        if (dpTo != null) dpTo.setValue(null);
        pageIndex = 0;
        applyFilterAndRender();
    }

    @FXML private void onPrevPage(ActionEvent e) {
        if (pageIndex > 0) { pageIndex--; renderPage(); }
    }

    @FXML private void onNextPage(ActionEvent e) {
        int maxPage = Math.max(0, (filtered.size() - 1) / pageSize);
        if (pageIndex < maxPage) { pageIndex++; renderPage(); }
    }

    @FXML private void onOpenKanban(ActionEvent e) {
        Project p = projectsTable.getSelectionModel().getSelectedItem();
        if (p == null) { warn("Select a project first."); return; }
        // তোমার Kanban scene নাম বসাও
        HelloApplication.changeScene("employeekanban");
    }

    @FXML private void onOpenTasks(ActionEvent e) {
        Project p = projectsTable.getSelectionModel().getSelectedItem();
        if (p == null) { warn("Select a project first."); return; }
        // তোমার Tasks scene নাম বসাও
        //HelloApplication.changeScene("employee_task.fxml", Map.of("projectId", p.getId()));
    }

    // Export CSV (সিম্পল)
    @FXML private void onExportCsv(ActionEvent e) {
        FileChooser fc = new FileChooser();
        fc.setTitle("Export Projects (CSV)");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV", "*.csv"));
        File f = fc.showSaveDialog(projectsTable.getScene().getWindow());
        if (f == null) return;
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(f))) {
            bw.write("ID,Name,Client,Status,DueDate,Budget\n");
            for (Project p : filtered) {
                bw.write(String.format(Locale.US, "%d,%s,%s,%s,%s,%.2f\n",
                        p.getId(), csv(p.getName()), csv(p.getClientName()), csv(p.getStatus()),
                        p.getDueDate()==null? "" : p.getDueDate().toString(),
                        p.getBudget()));
            }
            ok("CSV exported.");
        } catch (Exception ex) { error("Export failed: " + ex.getMessage()); }
    }

    // Export XLSX placeholder (যদি poi ব্যবহার করো)
    @FXML private void onExportXlsx(ActionEvent e) {
        // ইচ্ছা করলে Apache POI দিয়ে এক্সেল করবে; এখানে শুধু মেসেজ
        info("XLSX export not implemented in this demo.");
    }

    // ====== Left Navigation ======
    @FXML private void goDashboard(ActionEvent e) { HelloApplication.changeScene("employeedashboard.fxml"); }
    @FXML private void goMyTasks(ActionEvent e)   { HelloApplication.changeScene("employee_task.fxml"); }
    @FXML private void goNotices(ActionEvent e)   { HelloApplication.changeScene("employee_notices.fxml"); }
    @FXML private void goProfile(ActionEvent e)   { HelloApplication.changeScene("employee_profile.fxml"); }
    @FXML private void goProjects(ActionEvent e)  { /* already here */ }
    @FXML private void goSettings(ActionEvent e)  { HelloApplication.changeScene("employee_settings.fxml"); }
    @FXML private void logOutEvent(ActionEvent e) { HelloApplication.changeScene("login.fxml"); }

    // ====== Helpers ======
    private static String nv(String s){ return s==null? "" : s.trim(); }
    private static String sel(ComboBox<String> cb){
        return (cb==null || cb.getSelectionModel().isEmpty()) ? null : cb.getSelectionModel().getSelectedItem();
    }
    private static String s(String v){ return v==null? "" : v.toLowerCase(Locale.ROOT); }
    private static String csv(String v){
        if (v==null) return "";
        String x = v.replace("\"","\"\"");
        if (x.contains(",") || x.contains("\"")) return "\""+x+"\"";
        return x;
    }

    private void updateHeader(String msg){
        if (headerStatusLabel!=null) headerStatusLabel.setText(msg);
    }
    private void info(String m){ updateHeader(m); }
    private void ok(String m){ updateHeader("✓ " + m); }
    private void warn(String m){ updateHeader("⚠ " + m); }
    private void error(String m){ updateHeader("❌ " + m); }
}