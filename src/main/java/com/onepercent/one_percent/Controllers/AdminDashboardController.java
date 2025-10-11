package com.onepercent.one_percent.Controllers;

import com.onepercent.one_percent.HelloApplication;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.util.Duration;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class AdminDashboardController {

    @FXML private BarChart<?, ?> barChart;
    @FXML private AnchorPane homePane;
    @FXML private Label labelTime;
    @FXML private PieChart piechart;
    @FXML private Label totalgameLabel1;
    @FXML private Label totalgameLabel11;
    @FXML private Label totalgameLabel111;

    private Timeline clock;

    // -------------------- INIT --------------------
    @FXML
    private void initialize() {
        setupClock();
        setupPieChart();
        setupBarChart();
        updateQuickStats(8, 3, 12); // ডেমো মান: Active, Pending, Completed
        // চাইলে homePane এ যে কোন স্টার্টআপ ভিজিবিলিটি/স্টাইলিং করো
        if (homePane != null) {
            homePane.setVisible(true);
            homePane.setManaged(true);
            homePane.toFront();
        }
    }

    // -------------------- CLOCK --------------------
    private void setupClock() {
        if (labelTime == null) return;
        if (clock != null) clock.stop();

        // প্রথম লাইনে তারিখ+সময় দেখাতে চাইলে:
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("hh:mm:ss a");
        labelTime.setText(LocalDateTime.now().format(fmt));

        clock = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            // চাইলে শুধু সময় দেখাতে এই লাইন ইউজ করো:
            // labelTime.setText(LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm:ss a")));
            labelTime.setText(LocalDateTime.now().format(fmt));
        }));
        clock.setCycleCount(Timeline.INDEFINITE);
        clock.play();
    }

    // -------------------- PIE CHART --------------------
    private void setupPieChart() {
        if (piechart == null) return;
        piechart.getData().setAll(
                new PieChart.Data("Active Projects", 8),
                new PieChart.Data("Pending Projects", 3),
                new PieChart.Data("Completed Projects", 12)
        );
        piechart.setClockwise(true);
        piechart.setLabelsVisible(true);
    }

    // -------------------- BAR CHART --------------------
    @SuppressWarnings("unchecked")
    private void setupBarChart() {
        if (barChart == null) return;
        BarChart<String, Number> bc = (BarChart<String, Number>) barChart;
        bc.getData().clear();

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Projects/Month");
        series.getData().add(new XYChart.Data<>("Jan", 5));
        series.getData().add(new XYChart.Data<>("Feb", 7));
        series.getData().add(new XYChart.Data<>("Mar", 4));
        series.getData().add(new XYChart.Data<>("Apr", 6));

        bc.getData().add(series);
        bc.setLegendVisible(true);
        // ক্যাটেগরি অ্যাক্সিস ডেটা থেকে অটো-ক্রিয়েট হবে
    }

    // -------------------- QUICK STATS LABELS --------------------
    private void updateQuickStats(int active, int pending, int completed) {
        // totalgameLabel* — এগুলো তোমার UI-তে টপ কার্ড/স্ট্যাট দেখানোর জন্য
        if (totalgameLabel1 != null)   totalgameLabel1.setText("Active: " + active);
        if (totalgameLabel11 != null)  totalgameLabel11.setText("Pending: " + pending);
        if (totalgameLabel111 != null) totalgameLabel111.setText("Completed: " + completed);
    }

    // -------------------- EVENTS (স্টাব/ডেমো) --------------------
    @FXML
    void HomeEvent(ActionEvent event) {
        // তোমার যদি future-এ অন্য pane থাকে, এখানে pane switch করবে
        info("Navigate", "Home clicked.");
        if (homePane != null) { homePane.setVisible(true); homePane.toFront(); }
    }

    @FXML
    void clientEvent(ActionEvent event) {
        HelloApplication.changeScene("clientManagement");
        info("Navigate", "Client clicked. (Add your pane switch here)");
    }

    @FXML
    void employeeEvent(ActionEvent event) {
        info("Navigate", "Employee clicked. (Add your pane switch here)");
    }

    @FXML
    void projectEvent(ActionEvent event) {
        info("Navigate", "Project clicked. (Add your pane switch here)");
    }

    @FXML
    void reportEvent(ActionEvent event) {
        info("Reports", "Open reports (placeholder).");
    }

    @FXML
    void settingEvent(ActionEvent event) {
        info("Settings", "Open settings (placeholder).");
    }

    @FXML
    void logOutEvent(ActionEvent event) {
        // TODO: চাইলে লগআউট কনফার্মেশন দেখিয়ে scene বদলাও:
        // HelloApplication.changeScene("login");
        info("Logout", "Implement logout: HelloApplication.changeScene(\"login\").");
    }

    // -------------------- UTIL --------------------
    private void info(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, msg);
        a.setTitle(title);
        a.setHeaderText(null);
        a.showAndWait();
    }
}
