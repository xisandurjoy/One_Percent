// src/main/java/com/onepercent/one_percent/Controllers/LoginController.java
package com.onepercent.one_percent.Controllers;

import com.onepercent.one_percent.HelloApplication;
import com.onepercent.one_percent.models.User;
import com.onepercent.one_percent.services.UserService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;

import java.util.Optional;

public class LoginController {

    @FXML private Label emailError;
    @FXML private TextField emailField;

    @FXML private Label passwordError;
    @FXML private PasswordField passwordField;

    // FXML-এ ChoiceBox<?> থাকলে এটি ChoiceBox<String> এ আপডেট করে দিও
    @FXML private ChoiceBox<String> roleChoice;

    private final UserService userService = new UserService();

    @FXML
    private void initialize() {
        if (roleChoice != null) {
            roleChoice.getItems().setAll("ADMIN","MANAGER","DESIGNER","EMPLOYEE","CLIENT");
            // roleChoice.setValue("EMPLOYEE"); // চাইলে ডিফল্ট
        }
        clearErrors();
    }

    /** Login button → onAction="#loginEvent" */
    @FXML
    void loginEvent(ActionEvent event) {
        clearErrors();
        if (!validateInputs()) return;

        final String email = emailField.getText().trim();
        final String pass  = passwordField.getText();
        final String role  = (roleChoice == null) ? null : roleChoice.getValue(); // null হলে role-check স্কিপ

        Optional<User> auth = userService.authenticate(email, pass, role);
        if (auth.isPresent()) {
            routeToDashboard(auth.get());
        } else {
            showError("Invalid email, password, or role.");
        }
    }

    /** "Create account" link/label → onMouseClicked="#regEvent" */
    @FXML
    void regEvent(MouseEvent event) {
        HelloApplication.changeScene("registration");
    }

    /** "Forgot password?" link/label → onMouseClicked="#forgotEvent" */
    @FXML
    void forgotEvent(MouseEvent event) {

        HelloApplication.changeScene("forgot");

        //showInfo("Forgot Password feature coming soon.");
    }

    /* ---------------- Helpers ---------------- */

    private boolean validateInputs() {
        boolean ok = true;

        String email = emailField.getText() == null ? "" : emailField.getText().trim();
        if (email.isEmpty() || !email.matches("^[\\w._%+-]+@[\\w.-]+\\.[A-Za-z]{2,}$")) {
            emailError.setText("Enter a valid email");
            ok = false;
        }

        String pass = passwordField.getText();
        if (pass == null || pass.isEmpty()) {
            passwordError.setText("Password required");
            ok = false;
        }

        // রোল বাধ্যতামূলক করলে আনকমেন্ট করো:
        // if (roleChoice != null && roleChoice.getValue() == null) { showWarn("Select a role"); ok = false; }

        return ok;
    }

    private void clearErrors() {
        if (emailError != null) emailError.setText("");
        if (passwordError != null) passwordError.setText("");
    }

    private void routeToDashboard(User u) {
        // তোমার resources/com/onepercent/one_percent/ এ যে FXML আছে তার নাম বসাও:
        String view;
        switch (u.getUserType()) {
            case "ADMIN"    -> view = "admindashboard";
            case "MANAGER"  -> view = "managerDashboard";
            case "DESIGNER" -> view = "designerDashboard";
            case "EMPLOYEE" -> view = "employeeDashboard";
            case "CLIENT"   -> view = "clientDashboard";
            default         -> view = "admindashboard"; // fallback
        }
        HelloApplication.changeScene(view);
    }

    private void showInfo(String msg) {
        new Alert(Alert.AlertType.INFORMATION, msg).showAndWait();
    }
    private void showError(String msg) {
        new Alert(Alert.AlertType.ERROR, msg).showAndWait();
    }
}
