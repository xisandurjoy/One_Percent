package com.onepercent.one_percent.Controllers;

import com.onepercent.one_percent.HelloApplication;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;

public class RegistrationController {

    @FXML
    private Label confirmPassError;

    @FXML
    private PasswordField confirmPasswordField;

    @FXML
    private Label emailError;

    @FXML
    private TextField emailField;

    @FXML
    private TextField namField;

    @FXML
    private Label nameError;

    @FXML
    private Label passError;

    @FXML
    private PasswordField passwordField;

    @FXML
    private ChoiceBox<?> userTypeBox;

    @FXML
    private Label userTypeError;

    @FXML
    void goToLoginEvent(MouseEvent event) {
        HelloApplication.changeScene("login");

    }

    @FXML
    void registerEvent(ActionEvent event) {
        HelloApplication.changeScene("login");

    }

}
