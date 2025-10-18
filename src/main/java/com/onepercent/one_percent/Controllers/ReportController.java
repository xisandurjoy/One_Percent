package com.onepercent.one_percent.Controllers;

import com.onepercent.one_percent.HelloApplication;
import com.onepercent.one_percent.models.Client;
import com.onepercent.one_percent.models.Employee;
import com.onepercent.one_percent.models.MonthAmount;
import com.onepercent.one_percent.models.Project;
import com.onepercent.one_percent.services.ClientService;
import com.onepercent.one_percent.services.EmployeeService;
import com.onepercent.one_percent.services.ProjectService;
import com.onepercent.one_percent.services.ReportService;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.stage.FileChooser;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.text.DateFormatSymbols;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class ReportController {

    /* ---------- KPI labels ---------- */
    @FXML private Label kpiTotalProjectsLabel;
    @FXML private Label kpiOngoingLabel;
    @FXML private Label kpiCompletedLabel;
    @FXML private Label kpiContractValueLabel;

    /* ---------- Revenue chart ---------- */
    @FXML private CategoryAxis revCostXAxis;
    @FXML private NumberAxis   revCostYAxis;
    @FXML private BarChart<String, Number> revenueCostChart;

    /* ---------- Optional extra charts (পরে ভরবে) ---------- */
    @FXML private CategoryAxis deptAxis;
    @FXML private NumberAxis   salaryAxis;
    @FXML private BarChart<String, Number> deptSalaryBar;
    @FXML private PieChart statusPie;

    /* ---------- Filters ---------- */
    @FXML private ComboBox<String> filterClientBox;
    @FXML private ComboBox<String> filterManagerBox;
    @FXML private ComboBox<String> filterPeriodBox; // e.g., "This Month","Last 3 Months","This Year"
    @FXML private DatePicker fromDatePicker;
    @FXML private DatePicker toDatePicker;
    @FXML private Button applyFilterBtn;
    @FXML private Button exportBtn;

    /* ---------- Top projects table ---------- */
    @FXML private TableView<Project> topProjectView;
    @FXML private TableColumn<Project, Integer> topProjectIdColoum;
    @FXML private TableColumn<Project, String>  topProjectProjectColoum;
    @FXML private TableColumn<Project, String>  topProjectClientColoum;
    @FXML private TableColumn<Project, String>  topProjectStatusColoum;
    @FXML private TableColumn<Project, Number>  topProjectValueColoum;

    /* ---------- Recent activities ---------- */
    @FXML private ListView<String> recentActivityList;

    private final ReportService  reportService  = new ReportService();
    private final ProjectService projectService = new ProjectService();
    private final ClientService  clientService  = new ClientService();
    private final EmployeeService employeeService = new EmployeeService();

    // cache lists for filters/table
    private List<Project> allProjects = new ArrayList<>();
    private Map<String,Integer> clientNameToId  = new HashMap<>();
    private Map<String,Integer> managerNameToId = new HashMap<>();

    @FXML
    private void initialize() {
        try {
            // 1) KPI + Revenue + Recent
            loadKPI();
            loadRevenueChart();
            loadRecentActivities();

            // 2) Table setup
            setupTopProjectsTable();
            refreshAllProjects();         // fills allProjects + table

            // 3) Filters
            setupFilters();

        } catch (Exception ex) {
            ex.printStackTrace();
            fallbackKPI();
        }
    }

    /* ====================== KPI ====================== */
    private void loadKPI() {
        setTextSafely(kpiTotalProjectsLabel,  String.valueOf(reportService.totalProjects()));
        setTextSafely(kpiOngoingLabel,        String.valueOf(reportService.totalOngoing()));
        setTextSafely(kpiCompletedLabel,      String.valueOf(reportService.totalCompleted()));
        setTextSafely(kpiContractValueLabel,  "$" + prettyMoney(reportService.totalContractValue()));
    }
    private void fallbackKPI(){
        setTextSafely(kpiTotalProjectsLabel, "--");
        setTextSafely(kpiOngoingLabel,       "--");
        setTextSafely(kpiCompletedLabel,     "--");
        setTextSafely(kpiContractValueLabel, "$0");
    }

    /* ====================== Revenue Chart ====================== */
    private void loadRevenueChart() {
        if (revenueCostChart == null) return;

        XYChart.Series<String, Number> revenue = new XYChart.Series<>();
        revenue.setName("Revenue");

        List<MonthAmount> byMonth = reportService.revenueByMonth();
        DateFormatSymbols dfs = new DateFormatSymbols();

        for (MonthAmount ma : byMonth) {
            int m = ma.getMonth(); // 1..12
            String monthName = (m >= 1 && m <= 12) ? dfs.getMonths()[m - 1] : "N/A";
            revenue.getData().add(new XYChart.Data<>(monthName, ma.getAmount()));
        }

        if (revCostXAxis != null) revCostXAxis.setLabel("Month");
        if (revCostYAxis != null) revCostYAxis.setLabel("Amount");

        revenueCostChart.getData().setAll(revenue);
    }

    /* ====================== Recent Activities ====================== */
    private void loadRecentActivities() {
        if (recentActivityList != null) {
            recentActivityList.getItems().setAll(reportService.recentActivitiesAll(10));
        }
    }

    /* ====================== Top Projects Table ====================== */
    private void setupTopProjectsTable() {
        if (topProjectView == null) return;

        // property names must match Project getters: getId(), getName(), getClientName(), getStatus(), getBudget()
        topProjectIdColoum.setCellValueFactory(c -> new javafx.beans.property.SimpleIntegerProperty(c.getValue().getId()).asObject());
        topProjectProjectColoum.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(nz(c.getValue().getName())));
        topProjectClientColoum.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(nz(c.getValue().getClientName())));
        topProjectStatusColoum.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(nz(c.getValue().getStatus())));
        topProjectValueColoum.setCellValueFactory(c -> new javafx.beans.property.SimpleDoubleProperty(c.getValue().getBudget()));
    }

    private void refreshAllProjects() {
        allProjects = projectService.listAll();               // joined with client/manager names
        // Sort by value desc for "Top"
        List<Project> top = allProjects.stream()
                .sorted(Comparator.comparingDouble(Project::getBudget).reversed())
                .limit(10)
                .collect(Collectors.toList());
        if (topProjectView != null) {
            topProjectView.setItems(FXCollections.observableArrayList(top));
        }
    }

    /* ====================== Filters ====================== */
    private void setupFilters() {
        // period presets
        if (filterPeriodBox != null) {
            filterPeriodBox.setItems(FXCollections.observableArrayList(
                    "All", "This Month", "Last 3 Months", "This Year"
            ));
            filterPeriodBox.getSelectionModel().selectFirst();
        }

        // clients
        List<Client> clients = clientService.findAll();
        List<String> clientNames = new ArrayList<>();
        clientNames.add("All Clients");
        for (Client c : clients) {
            String label = nz(c.getName());
            clientNames.add(label);
            clientNameToId.put(label, c.getId());
        }
        if (filterClientBox != null) {
            filterClientBox.setItems(FXCollections.observableArrayList(clientNames));
            filterClientBox.getSelectionModel().selectFirst();
        }

        // managers (employees)
        List<Employee> emps = employeeService.listAll();
        List<String> mgrNames = new ArrayList<>();
        mgrNames.add("All Managers");
        for (Employee e : emps) {
            String nm = nz(e.getName());
            mgrNames.add(nm);
            managerNameToId.put(nm, e.getId());
        }
        if (filterManagerBox != null) {
            filterManagerBox.setItems(FXCollections.observableArrayList(mgrNames));
            filterManagerBox.getSelectionModel().selectFirst();
        }
    }

    @FXML
    private void applyFilterBtn(ActionEvent e) {
        if (allProjects == null) return;

        // Base list
        List<Project> list = new ArrayList<>(allProjects);

        // Period preset
        LocalDate from = (fromDatePicker == null) ? null : fromDatePicker.getValue();
        LocalDate to   = (toDatePicker == null)   ? null : toDatePicker.getValue();

        String period = (filterPeriodBox == null) ? "All" : filterPeriodBox.getSelectionModel().getSelectedItem();
        if (period == null) period = "All";
        LocalDate now = LocalDate.now();
        switch (period) {
            case "This Month" -> {
                from = now.withDayOfMonth(1);
                to   = now.withDayOfMonth(now.lengthOfMonth());
            }
            case "Last 3 Months" -> {
                LocalDate start = now.minusMonths(2).withDayOfMonth(1); // include this month + last 2
                LocalDate end   = now.withDayOfMonth(now.lengthOfMonth());
                from = start; to = end;
            }
            case "This Year" -> {
                from = now.withDayOfYear(1);
                to   = now.withMonth(12).withDayOfMonth(31);
            }
            default -> { /* All → keep user-picked from/to if any */ }
        }

        // Date range filter (by start_date)
        if (from != null) {
            LocalDate finalFrom = from;
            list = list.stream()
                    .filter(p -> p.getStartDate() != null && !p.getStartDate().isBefore(finalFrom))
                    .collect(Collectors.toList());
        }
        if (to != null) {
            LocalDate finalTo = to;
            list = list.stream()
                    .filter(p -> p.getStartDate() != null && !p.getStartDate().isAfter(finalTo))
                    .collect(Collectors.toList());
        }

        // Client filter
        if (filterClientBox != null) {
            String sel = filterClientBox.getSelectionModel().getSelectedItem();
            if (sel != null && !"All Clients".equals(sel)) {
                Integer cid = clientNameToId.get(sel);
                if (cid != null) {
                    int matchId = cid;
                    list = list.stream().filter(p -> p.getClientId() == matchId).collect(Collectors.toList());
                }
            }
        }

        // Manager filter
        if (filterManagerBox != null) {
            String sel = filterManagerBox.getSelectionModel().getSelectedItem();
            if (sel != null && !"All Managers".equals(sel)) {
                Integer mid = managerNameToId.get(sel);
                if (mid != null) {
                    int matchId = mid;
                    list = list.stream().filter(p -> p.getManagerEmployeeId() == matchId).collect(Collectors.toList());
                }
            }
        }

        // Update table (Top by budget from filtered set)
        List<Project> top = list.stream()
                .sorted(Comparator.comparingDouble(Project::getBudget).reversed())
                .limit(10)
                .collect(Collectors.toList());
        if (topProjectView != null) {
            topProjectView.setItems(FXCollections.observableArrayList(top));
        }

        // (Optional) চাইলে revenue chart-ও তারিখ/ফিল্টার অনুযায়ী ফিল্টার করতে পারো।
        // এখন simple রেখেছি—চার্ট static থাকবে, শুধু টেবিল/কিপিআই ফিল্টার না।
    }

    @FXML
    private void exportBtn(ActionEvent e) {
        if (topProjectView == null || topProjectView.getItems() == null || topProjectView.getItems().isEmpty()) {
            showInfo("Export", "Nothing to export.");
            return;
        }
        FileChooser fc = new FileChooser();
        fc.setTitle("Export Top Projects (CSV)");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        fc.setInitialFileName("top-projects.csv");
        File f = fc.showSaveDialog(null);
        if (f == null) return;

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(f))) {
            bw.write("ID,Project,Client,Status,Value");
            bw.newLine();
            for (Project p : topProjectView.getItems()) {
                bw.write(p.getId() + "," +
                        csv(p.getName()) + "," +
                        csv(p.getClientName()) + "," +
                        csv(p.getStatus()) + "," +
                        p.getBudget());
                bw.newLine();
            }
            showInfo("Export", "Exported: " + f.getAbsolutePath());
        } catch (Exception ex) {
            ex.printStackTrace();
            showError("Export failed: " + ex.getMessage());
        }
    }

    /* ====================== Sidebar navigation ====================== */

    @FXML void HomeEvent(ActionEvent e)     { HelloApplication.changeScene("admindashboard"); }
    @FXML void clientEvent(ActionEvent e)   { HelloApplication.changeScene("clientManagement"); }
    @FXML void employeeEvent(ActionEvent e) { HelloApplication.changeScene("employeemanagement"); }
    @FXML void projectEvent(ActionEvent e)  { HelloApplication.changeScene("projectManagement"); }
    @FXML void reportEvent(ActionEvent e)   { HelloApplication.changeScene("reportManagement"); }
    @FXML void settingEvent(ActionEvent e)  { HelloApplication.changeScene("adminSetting"); }
    @FXML void logOutEvent(ActionEvent e)   { HelloApplication.changeScene("login"); }

    /* ====================== Helpers ====================== */
    private static void setTextSafely(Label lbl, String txt) {
        if (lbl != null) lbl.setText(txt);
    }
    private static String prettyMoney(double v) {
        String s = String.format(Locale.US, "%,.2f", v);
        return s.endsWith(".00") ? s.substring(0, s.length()-3) : s;
    }
    private static String nz(String s) { return s == null ? "" : s; }
    private static void showInfo(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        a.setHeaderText(title);
        a.showAndWait();
    }
    private static void showError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        a.setHeaderText("Error");
        a.showAndWait();
    }
    private static String csv(String s) {
        if (s == null) return "";
        String v = s.replace("\"","\"\"");
        return "\"" + v + "\"";
    }
}
