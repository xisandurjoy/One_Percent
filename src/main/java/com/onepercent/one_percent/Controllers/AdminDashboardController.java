package com.onepercent.one_percent.Controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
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
    private Button employeeAddButton;

    @FXML
    private Button employeeDeleteButton;

    @FXML
    private TableColumn<?, ?> employeeDeptColoum;

    @FXML
    private TextField employeeDeptField;

    @FXML
    private Button employeeEditButton;

    @FXML
    private Button employeeEvent;

    @FXML
    private TableColumn<?, ?> employeeIdColoum;

    @FXML
    private TextField employeeIdField;

    @FXML
    private TableColumn<?, ?> employeeNameColoum;

    @FXML
    private TextField employeeNameField;

    @FXML
    private AnchorPane employeePane;

    @FXML
    private TableColumn<?, ?> employeeRoleColoum;

    @FXML
    private TextField employeeRoleField;

    @FXML
    private TableColumn<?, ?> employeeSalaryColoum;

    @FXML
    private TextField employeeSalaryField;

    @FXML
    private TextField employeeSearchField;

    @FXML
    private TableColumn<?, ?> employeeStatusColoum;

    @FXML
    private TextField employeeStatusField;

    @FXML
    private TableView<?> employeeTableView;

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
    private Button projectAddButton;

    @FXML
    private TextField projectClientField;

    @FXML
    private Button projectDeleteButton;

    @FXML
    private Button projectEditButton;

    @FXML
    private TableColumn<?, ?> projectEndColoum;

    @FXML
    private TextField projectEndField;

    @FXML
    private Button projectEvent;

    @FXML
    private TableColumn<?, ?> projectIdColoum;

    @FXML
    private TextField projectIdField;

    @FXML
    private TableColumn<?, ?> projectNameColoum;

    @FXML
    private AnchorPane projectPane;

    @FXML
    private TableColumn<?, ?> projectRoleColoum;

    @FXML
    private TextField projectSearchField;

    @FXML
    private TableColumn<?, ?> projectStartColoum;

    @FXML
    private TextField projectStartField;

    @FXML
    private TableColumn<?, ?> projectStatusColoum;

    @FXML
    private TextField projectStatusField;

    @FXML
    private TableView<?> projectTableView;

    @FXML
    private TextField projectTitleField;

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

    }

    @FXML
    void addEvent(ActionEvent event) {

    }

    @FXML
    void clientEvent(ActionEvent event) {

    }

    @FXML
    void deleteEvent(ActionEvent event) {

    }

    @FXML
    void editEvent(ActionEvent event) {

    }

    @FXML
    void employeeAddEvent(ActionEvent event) {

    }

    @FXML
    void employeeDeleteEvent(ActionEvent event) {

    }

    @FXML
    void employeeEditEvent(ActionEvent event) {

    }

    @FXML
    void employeeSearchEvent(KeyEvent event) {

    }

    @FXML
    void projectAddEvent(ActionEvent event) {

    }

    @FXML
    void projectDeleteEvent(ActionEvent event) {

    }

    @FXML
    void projectEditEvent(ActionEvent event) {

    }

    @FXML
    void projectSearchEvent(KeyEvent event) {

    }

}
