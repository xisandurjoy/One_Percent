package com.onepercent.one_percent.Controllers;

import com.onepercent.one_percent.HelloApplication;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;

public class ForgotController {

    @FXML
    private Label confirmPassError;

    @FXML
    private Label emailError;

    @FXML
    private TextField emailField;

    @FXML
    private Label newpassError;

    @FXML
    private Label otpError;

    @FXML
    private PasswordField otpField;

    @FXML
    private AnchorPane passwordSetPane;

    @FXML
    private AnchorPane resetPasswordPane;

    @FXML
    void backToLoginEvent(MouseEvent event) {
        HelloApplication.changeScene("login");

    }

    @FXML
    void backToresetPassEvent(MouseEvent event) {
        HelloApplication.changeScene("forgot");

    }

    @FXML
    void newPasswordEvent(ActionEvent event) {
        passwordSetPane.setVisible(true);
        resetPasswordPane.setVisible(false);

    }

    @FXML
    void nextToLoginEvent(ActionEvent event) {
        HelloApplication.changeScene("login");

    }

    @FXML
    void resendCodeEvent(MouseEvent event) {

    }

}
