package com.onepercent.one_percent.Controllers;

import com.onepercent.one_percent.HelloApplication;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;

public class LoginController {

    @FXML
    private Label emailError;

    @FXML
    private TextField emailField;

    @FXML
    private Label passwordError;

    @FXML
    private PasswordField passwordField;

    @FXML
    private ChoiceBox<?> roleChoice;

    @FXML
    void forgotEvent(MouseEvent event) {
        HelloApplication.changeScene("forgot");

    }

    @FXML
    void loginEvent(ActionEvent event) {
        HelloApplication.changeScene("admindashboard");

    }

    @FXML
    void regEvent(MouseEvent event) {
        HelloApplication.changeScene("registration");

    }

}
