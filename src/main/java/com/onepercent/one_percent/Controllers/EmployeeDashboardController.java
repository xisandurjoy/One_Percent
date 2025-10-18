package com.onepercent.one_percent.Controllers;

import com.onepercent.one_percent.HelloApplication;
import com.onepercent.one_percent.models.ProjectOption;
import com.onepercent.one_percent.models.Session;
import com.onepercent.one_percent.models.Task;
import com.onepercent.one_percent.services.EmployeeActivityService;
import com.onepercent.one_percent.services.NoticeService;
import com.onepercent.one_percent.services.TaskService;
import com.onepercent.one_percent.services.TimesheetService;
import com.onepercent.one_percent.utility.BaseService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class EmployeeDashboardController {

    // ====== FXML nodes (typed) ======
    @FXML private ListView<String> activityList;
    @FXML private AnchorPane dashboardPane;
    @FXML private CategoryAxis dayAxis;
    @FXML private Label employeeNameLabel;
    @FXML private NumberAxis hourAxis;
    @FXML private Label kpiDueTodayLabel;
    @FXML private Label kpiInProgressLabel;
    @FXML private Label kpiOnTimePercentLabel;
    @FXML private Label kpiTotalTasksLabel;
    @FXML private TableView<Task> myTasksTable;
    @FXML private AnchorPane navigation;
    @FXML private ListView<String> noticesList;
    @FXML private TextField quickSearchField;
    @FXML private TableColumn<Task, Integer> taskIdCol;
    @FXML private ComboBox<String> taskFilterDueBox;
    @FXML private ComboBox<ProjectOption> taskFilterProjectBox;
    @FXML private ComboBox<String> taskFilterStatusBox;
    @FXML private TableColumn<Task, String> taskProjectCol;
    @FXML private TableColumn<Task, String> taskStatusCol;
    @FXML private TableColumn<Task, String> taskTitleCol;
    @FXML private TableColumn<Task, LocalDate> taskDueCol;
    @FXML private BarChart<String, Number> timesheetBar;
    @FXML private TextField tsDescField;
    @FXML private TextField tsHoursField;
    @FXML private ComboBox<ProjectOption> tsProjectBox;

    // ====== Services ======
    private final TaskService taskService = new TaskService();
    private final TimesheetService timesheetService = new TimesheetService();
    private final NoticeService noticeService = new NoticeService();
    private final EmployeeActivityService activityService = new EmployeeActivityService();

    private int empId;

    @FXML
    public void initialize() {
        // Current session (replace with your actual login/session)
        if (Session.getEmployeeId() <= 0) {
            // fallback demo
            Session.setEmployeeId(1);
            Session.setEmployeeName("Employee");
        }
        empId = Session.getEmployeeId();
        employeeNameLabel.setText(Session.getEmployeeName());

        // Task table columns
        taskIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        taskTitleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        taskProjectCol.setCellValueFactory(new PropertyValueFactory<>("projectName"));
        taskStatusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        taskDueCol.setCellValueFactory(new PropertyValueFactory<>("dueDate"));

        // Filters
        taskFilterStatusBox.setItems(FXCollections.observableArrayList("All", "Todo", "In Progress", "Done"));
        taskFilterStatusBox.getSelectionModel().select("All");

        taskFilterDueBox.setItems(FXCollections.observableArrayList("All", "Today", "This Week", "Overdue"));
        taskFilterDueBox.getSelectionModel().select("All");

        // Project options for filter & timesheet
        ObservableList<ProjectOption> projects = loadProjectOptions();
        taskFilterProjectBox.setItems(FXCollections.observableArrayList());
        taskFilterProjectBox.getItems().add(new ProjectOption(0, "All Projects"));
        taskFilterProjectBox.getItems().addAll(projects);
        taskFilterProjectBox.getSelectionModel().selectFirst();

        tsProjectBox.setItems(projects);
        if (!projects.isEmpty()) tsProjectBox.getSelectionModel().selectFirst();

        // Load initial data
        refreshKPIs();
        refreshTasks();
        refreshTimesheetChart();
        loadNotices();
        loadActivities();
    }

    private ObservableList<ProjectOption> loadProjectOptions() {
        // lightweight: সরাসরি DB থেকে নাম/id এনে দিচ্ছি (BaseService দিয়ে)
        final String sql = "SELECT id, name FROM projects ORDER BY name";
        ObservableList<ProjectOption> list = FXCollections.observableArrayList();
        try (var c = new BaseService().getConnection();
             var ps = c.prepareStatement(sql);
             var rs = ps.executeQuery()) {
            while (rs.next()) list.add(new ProjectOption(rs.getInt(1), rs.getString(2)));
        } catch (Exception ignored) {}
        return list;
    }

    private void refreshKPIs() {
        int total = taskService.countAll(empId);
        int inProg = taskService.countInProgress(empId);
        int dueToday = taskService.countDueToday(empId);
        int onTime = taskService.onTimePercent(empId);

        kpiTotalTasksLabel.setText(String.valueOf(total));
        kpiInProgressLabel.setText(String.valueOf(inProg));
        kpiDueTodayLabel.setText(String.valueOf(dueToday));
        kpiOnTimePercentLabel.setText(onTime + "%");
    }

    private void refreshTasks() {
        String status = taskFilterStatusBox.getSelectionModel().getSelectedItem();
        ProjectOption po = taskFilterProjectBox.getSelectionModel().getSelectedItem();
        Integer projId = (po == null || po.getId() == 0) ? null : po.getId();

        String due = taskFilterDueBox.getSelectionModel().getSelectedItem();
        if (due != null && due.equalsIgnoreCase("All")) due = null;

        List<Task> tasks = taskService.listForAssignee(empId, status, projId, due);

        // Quick search
        String q = quickSearchField.getText() == null ? "" : quickSearchField.getText().trim().toLowerCase();
        if (!q.isEmpty()) {
            tasks = tasks.stream()
                    .filter(t -> (t.getTitle()!=null && t.getTitle().toLowerCase().contains(q)) ||
                            (t.getProjectName()!=null && t.getProjectName().toLowerCase().contains(q)) ||
                            (t.getStatus()!=null && t.getStatus().toLowerCase().contains(q)))
                    .toList();
        }

        myTasksTable.setItems(FXCollections.observableArrayList(tasks));
    }

    private void refreshTimesheetChart() {
        timesheetBar.getData().clear();
        Map<String, Double> week = timesheetService.weekSummary(empId, LocalDate.now());
        XYChart.Series<String, Number> s = new XYChart.Series<>();
        s.setName("Hours");
        week.forEach((day, hrs) -> s.getData().add(new XYChart.Data<>(day, hrs)));
        timesheetBar.getData().add(s);
    }

    private void loadNotices() {
        var recents = noticeService.recent(10);
        ObservableList<String> items = FXCollections.observableArrayList();
        for (var n : recents) {
            items.add("• " + n.getTitle());
        }
        noticesList.setItems(items);
    }

    private void loadActivities() {
        var items = activityService.recentForEmployee(empId, 10);
        activityList.setItems(FXCollections.observableArrayList(items));
    }

    // ====== NAV ======
    @FXML void goDashboard(ActionEvent e) { HelloApplication.changeScene("employeeDashboard"); }
    @FXML void goMyTasks(ActionEvent e)    { HelloApplication.changeScene("employeeTask"); }
    @FXML void goTimesheet(ActionEvent e)  { /* optionally switch center pane */ }
    @FXML void goLeaves(ActionEvent e)     { /* changeScene if you have leaves.fxml */ }
    @FXML void goProjects(ActionEvent e)   { HelloApplication.changeScene("employeeProject");}
    @FXML void goNotices(ActionEvent e)    { HelloApplication.changeScene("employeeNotice");}
    @FXML void goProfile(ActionEvent e)    { HelloApplication.changeScene("employeeProfile");}
    @FXML void goSettings(ActionEvent e)   { /* open emp settings scene */ }
    @FXML void logOutEvent(ActionEvent e)  { HelloApplication.changeScene("login.fxml"); }

    // ====== Actions ======
    @FXML void openKanbanEvent(ActionEvent e) { /* optional */ }

    @FXML void newTaskEvent(ActionEvent e) {
        // সাধারণত এমপ্লয়ি নিজের টাস্ক বানায় না—যদি চাও, ডায়ালগ তুলে server-call করবে।
        new Alert(Alert.AlertType.INFORMATION, "New Task: open dialog (not implemented)").showAndWait();
    }

    @FXML void openAllNoticesEvent(ActionEvent e) {
        new Alert(Alert.AlertType.INFORMATION, "Open all notices (not implemented)").showAndWait();
    }

    @FXML void quickSearchEvent(ActionEvent e) { refreshTasks(); }

    @FXML void timesheetQuickAddEvent(ActionEvent e) {
        ProjectOption po = tsProjectBox.getSelectionModel().getSelectedItem();
        if (po == null) { toast("Select a project"); return; }
        String h = tsHoursField.getText()==null? "" : tsHoursField.getText().trim();
        double hours;
        try { hours = Double.parseDouble(h); }
        catch (Exception ex){ toast("Invalid hours"); return; }
        String desc = tsDescField.getText();

        boolean ok = timesheetService.quickAdd(empId, po.getId(), LocalDate.now(), hours, desc);
        if (ok){
            toast("Timesheet added");
            tsHoursField.clear();
            tsDescField.clear();
            refreshTimesheetChart();
        } else toast("Failed");
    }

    @FXML void timesheetSubmitEvent(ActionEvent e) {
        new Alert(Alert.AlertType.INFORMATION, "Submit week for approval (not implemented)").showAndWait();
    }

    // small helper
    private void toast(String msg){
        Alert a = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        a.showAndWait();
    }
}
