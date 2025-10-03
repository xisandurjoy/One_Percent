package com.onepercent.one_percent.Controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;

public class AdminDashboardController {

    @FXML
    private Button addButton;

    @FXML
    private AnchorPane clientPane;

    @FXML
    private TableView<?> clientTable;

    @FXML
    private Button deleteButton;

    @FXML
    private Button editButton;

    @FXML
    private TableColumn<?, ?> emailClientColoum;

    @FXML
    private TextField emailField;

    @FXML
    private Button employeeEvent;

    @FXML
    private AnchorPane homePane;

    @FXML
    private TextField idField;

    @FXML
    private TableColumn<?, ?> idclientColoum;

    @FXML
    private Button logOutEvent;

    @FXML
    private TableColumn<?, ?> nameClientColoum;

    @FXML
    private TextField nameField;

    @FXML
    private Button projectEvent;

    @FXML
    private Button reportEvent;

    @FXML
    private TextField searchField;

    @FXML
    private Button settingEvent;

    @FXML
    private TableColumn<?, ?> statusClientColoum;

    @FXML
    private TextField statusField;

    @FXML
    private Label totalgameLabel;

    @FXML
    private Label totalgameLabel1;

    @FXML
    private Label totalgameLabel2;

    @FXML
    private Label totalgameLabel21;

    @FXML
    void HomeEvent(ActionEvent event) {
        homePane.setVisible(true);
        clientPane.setVisible(false);

    }

    @FXML
    void addEvent(ActionEvent event) {

    }

    @FXML
    void clientEvent(ActionEvent event) {
        clientPane.setVisible(true);
        homePane.setVisible(false);

    }

    @FXML
    void deleteEvent(ActionEvent event) {

    }

    @FXML
    void editEvent(ActionEvent event) {

    }

}
