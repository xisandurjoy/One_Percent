package com.onepercent.one_percent.Controllers;

import com.onepercent.one_percent.HelloApplication;
import com.onepercent.one_percent.models.User;
import com.onepercent.one_percent.services.UserService;
import com.onepercent.one_percent.utility.Session;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;

import java.util.Locale;
import java.util.Optional;

public class LoginController {

    @FXML private Label emailError;
    @FXML private TextField emailField;          // email OR phone
    @FXML private Label passwordError;
    @FXML private PasswordField passwordField;
    @FXML private ChoiceBox<String> roleChoice;  // optional

    private final UserService userService = new UserService();

    @FXML
    private void initialize() {
        if (roleChoice != null) {
            roleChoice.getItems().setAll("ADMIN","MANAGER","DESIGNER","EMPLOYEE","CLIENT");
            // roleChoice.setValue("EMPLOYEE");
        }
        clearErrors();
    }

    @FXML
    void loginEvent(ActionEvent event) {
        clearErrors();
        if (!validateInputs()) return;

        final String login = emailField.getText().trim();  // email or phone
        final String pass  = passwordField.getText();
        final String role  = roleChoice==null ? null : roleChoice.getValue();

        // email/phone—দুটোই কাজ করবে
        Optional<User> opt = userService.authenticateFlexible(login, pass, null);
        if (opt.isEmpty()) {
            showError("Invalid credentials.");
            return;
        }

        User u = opt.get();
        // যদি roleChoice সিলেক্ট করা থাকে, সেটা ম্যাচ করাই
        if (role != null && !role.isBlank()
                && !role.equalsIgnoreCase(u.getUserType())) {
            showError("Selected role doesn’t match this account.");
            return;
        }

        // --- Session সেট
        Session.clear();
        Session.setCurrentUser(u);
        //Session.setCurrentEmployeeId(0,"");

        String userRole = (u.getUserType()==null? "" : u.getUserType())
                .trim().toUpperCase(Locale.ROOT);

        switch (userRole) {
            case "ADMIN" -> HelloApplication.changeScene("admindashboard");

            case "EMPLOYEE" -> {
                // user_id থেকে employees.id খুঁজে Session-এ রাখি
                Integer empId = userService.findEmployeeIdByUserId(u.getId()).orElse(null);
                Session.setEmployeeId(empId);
                HelloApplication.changeScene("employeeDashboard");
            }

            case "CLIENT" -> HelloApplication.changeScene("clientDashboard.fxml");

            case "MANAGER" -> HelloApplication.changeScene("managerDashboard.fxml");

            case "DESIGNER" -> HelloApplication.changeScene("designerDashboard.fxml");

            default -> {
                showError("Unknown role: " + userRole);
                Session.clear();
            }
        }
    }

    @FXML
    void regEvent(MouseEvent event) { HelloApplication.changeScene("registration"); }

    @FXML
    void forgotEvent(MouseEvent event) { HelloApplication.changeScene("forgot"); }

    /* ------------ helpers ------------ */

    private boolean validateInputs() {
        boolean ok = true;
        String login = emailField.getText()==null? "" : emailField.getText().trim();
        if (login.isEmpty()) {
            emailError.setText("Enter email or phone");
            ok = false;
        }
        String pass = passwordField.getText();
        if (pass==null || pass.isEmpty()) {
            passwordError.setText("Password required");
            ok = false;
        }
        return ok;
    }

    private void clearErrors() {
        if (emailError!=null) emailError.setText("");
        if (passwordError!=null) passwordError.setText("");
    }

    private void showError(String msg) {
        new Alert(Alert.AlertType.ERROR, msg).showAndWait();
    }
}