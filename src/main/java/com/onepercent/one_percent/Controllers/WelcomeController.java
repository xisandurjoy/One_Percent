package com.onepercent.one_percent.Controllers;

import com.onepercent.one_percent.HelloApplication;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;

public class WelcomeController {

    @FXML
    void aboutUsEvent(ActionEvent event) {

    }

    @FXML
    void loginEvent(ActionEvent event) {
        HelloApplication.changeScene("login");

    }

}
