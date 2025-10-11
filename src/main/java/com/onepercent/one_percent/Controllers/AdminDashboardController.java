package com.onepercent.one_percent.Controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;

public class AdminDashboardController {

    @FXML
    private BarChart<?, ?> barChart;

    @FXML
    private Button employeeEvent;

    @FXML
    private AnchorPane homePane;

    @FXML
    private Label labelTime;

    @FXML
    private Button logOutEvent;

    @FXML
    private PieChart piechart;

    @FXML
    private Button projectEvent;

    @FXML
    private Button reportEvent;

    @FXML
    private Button settingEvent;

    @FXML
    private Label totalgameLabel1;

    @FXML
    private Label totalgameLabel11;

    @FXML
    private Label totalgameLabel111;

    @FXML
    void HomeEvent(ActionEvent event) {

    }

    @FXML
    void clientEvent(ActionEvent event) {

    }

}
