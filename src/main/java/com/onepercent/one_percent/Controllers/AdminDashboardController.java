package com.onepercent.one_percent.Controllers;

import com.onepercent.one_percent.HelloApplication;
import com.onepercent.one_percent.models.MonthAmount;
import com.onepercent.one_percent.models.TopProjectRow;
import com.onepercent.one_percent.services.DashboardService;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.util.Duration;

import java.time.Month;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

public class AdminDashboardController {

    @FXML
    private AnchorPane homePane;
    @FXML
    private Label labelTime;

    // IMPORTANT: FXML-এ BarChart<String, Number> টাইপ দিন
    @FXML
    private BarChart<String, Number> revenueCostChart;

    @FXML
    private TableColumn<TopProjectRow, Integer> topProjectIdColoum;
    @FXML
    private TableColumn<TopProjectRow, String> topProjectProjectColoum;
    @FXML
    private TableColumn<TopProjectRow, Double> topProjectValueColoum;
    @FXML
    private TableView<TopProjectRow> topProjectView;

    @FXML
    private Label totalClientLabel;
    @FXML
    private Label totalContractValueLabel;
    @FXML
    private Label totalEmpLabel;
    @FXML
    private Label totalProfitLabel;
    @FXML
    private Label totalProjectLabel;
    private Timeline clock;

    private final DashboardService svc = new DashboardService();

    @FXML
    public void initialize() {
        // 1) KPI labels
        long totalProjects = svc.totalProjects();
        long totalClients = svc.totalClients();
        long totalEmployees = svc.totalEmployees();
        double tcv = svc.totalContractValue();
        double msc = svc.monthlySalaryCost();
        double profit = tcv - msc;

        totalProjectLabel.setText(String.valueOf(totalProjects));
        totalClientLabel.setText(String.valueOf(totalClients));
        totalEmpLabel.setText(String.valueOf(totalEmployees));
        totalContractValueLabel.setText(fmtMoney(tcv));
        totalProfitLabel.setText(fmtMoney(profit));

        // 2) Chart: Revenue vs Cost (This Year)
        setupRevenueCostChart();

        // 3) Top projects table
        setupTopProjectsTable();
        startClock();

    }

    private void startClock() {
        if (labelTime == null) return; // fx:id mismatch হলে NPE বাঁচাতে

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("hh:mm:ss a");
        clock = new Timeline(
                new KeyFrame(Duration.ZERO, e ->
                        labelTime.setText(ZonedDateTime.now().format(fmt))),
                new KeyFrame(Duration.seconds(1))
        );
        clock.setCycleCount(Timeline.INDEFINITE);
        clock.play();

        // যদি CSS সমস্যা হয়, জোর করে রঙ ঠিক করে দাও
         labelTime.setStyle("-fx-text-fill: white;");
    }

    /* ---------- Chart ---------- */
    private void setupRevenueCostChart() {
        // মাসের লেবেল
        String[] M = new String[12];
        for (int i = 1; i <= 12; i++) {
            M[i - 1] = Month.of(i).getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
        }

        // Chart data আনো
        List<MonthAmount> rev = svc.monthlyRevenueThisYear();
        List<MonthAmount> cost = svc.monthlyCostThisYear();

        XYChart.Series<String, Number> revSeries = new XYChart.Series<>();
        revSeries.setName("Revenue");

        XYChart.Series<String, Number> costSeries = new XYChart.Series<>();
        costSeries.setName("Cost");

        for (int i = 1; i <= 12; i++) {
            String label = M[i - 1];
            double rv = rev.get(i - 1).getAmount();
            double cs = cost.get(i - 1).getAmount();

            revSeries.getData().add(new XYChart.Data<>(label, rv));
            costSeries.getData().add(new XYChart.Data<>(label, cs));
        }

        // পুরনো data clear করে নতুন বসাও
        revenueCostChart.getData().clear();
        revenueCostChart.getData().addAll(revSeries, costSeries);
        revenueCostChart.setLegendVisible(true);
        revenueCostChart.setAnimated(false);
    }


    /* ---------- Table ---------- */
    private void setupTopProjectsTable() {
        // Table columns property binding
        topProjectIdColoum.setCellValueFactory(new PropertyValueFactory<>("id"));
        topProjectProjectColoum.setCellValueFactory(new PropertyValueFactory<>("name"));
        topProjectValueColoum.setCellValueFactory(new PropertyValueFactory<>("value"));

        // ডাটা বসাও
        topProjectView.setItems(FXCollections.observableArrayList(
                svc.topProjectsByBudget(10)
        ));

        // value কলামকে টাকা ফরম্যাটে দেখাতে চাইলে cellFactory ব্যবহার করতে পারো (ঐচ্ছিক)
        // topProjectValueColoum.setCellFactory(col -> new TableCell<>() {
        //     @Override protected void updateItem(Double v, boolean empty) {
        //         super.updateItem(v, empty);
        //         setText(empty ? "" : fmtMoney(v));
        //     }
        // });
    }

    private String fmtMoney(double v) {
        return String.format("%,.2f", v);
    }

    /* ---------- Navigation handlers (placeholder) ---------- */

    @FXML
    void HomeEvent(ActionEvent e) {
        HelloApplication.changeScene("admindashboard");
    }

    @FXML
    void clientEvent(ActionEvent e) {
        HelloApplication.changeScene("clientManagement");
    }

    @FXML
    void employeeEvent(ActionEvent e) {
        HelloApplication.changeScene("employeemanagement");
    }

    @FXML
    void projectEvent(ActionEvent e) {
        HelloApplication.changeScene("projectManagement");
    }

    @FXML
    void reportEvent(ActionEvent e) {
        HelloApplication.changeScene("reportManagement");
    }

    @FXML
    void settingEvent(ActionEvent e) {
        HelloApplication.changeScene("adminSetting");
    }

    @FXML
    void logOutEvent(ActionEvent e) {
        HelloApplication.changeScene("login");
    }

    public void onHoverEnter(MouseEvent event) {
        Button btn = (Button) event.getSource();
        btn.setStyle("-fx-background-color: #e6f0ff; "
                + "-fx-background-radius: 12; "
                + "-fx-border-radius: 12; "
                + "-fx-border-color: #bbbbbb; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 8, 0, 0, 1); "
                + "-fx-font-size: 14px; "
                + "-fx-font-weight: 500; "
                + "-fx-text-fill: #1a1a1a; "
                + "-fx-alignment: CENTER_LEFT; "
                + "-fx-padding: 0 0 0 18;");
    }

    public void onHoverExit(MouseEvent event) {
        Button btn = (Button) event.getSource();
        btn.setStyle("-fx-background-color: #ffffff; "
                + "-fx-background-radius: 12; "
                + "-fx-border-radius: 12; "
                + "-fx-border-color: #dddddd; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 5, 0, 0, 1); "
                + "-fx-font-size: 14px; "
                + "-fx-font-weight: 500; "
                + "-fx-text-fill: #2e2e2e; "
                + "-fx-alignment: CENTER_LEFT; "
                + "-fx-padding: 0 0 0 18;");
    }

    public void handleAddNew(ActionEvent actionEvent) {
        
    }
}

