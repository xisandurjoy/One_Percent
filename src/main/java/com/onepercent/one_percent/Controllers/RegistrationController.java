package com.onepercent.one_percent.Controllers;

import com.onepercent.one_percent.HelloApplication;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.control.Alert;

import java.util.regex.Pattern;

public class RegistrationController {

    @FXML private Label confirmPassError;
    @FXML private PasswordField confirmPasswordField;

    @FXML private Label emailError;
    @FXML private TextField emailField;

    @FXML private TextField namField; // তোমার skeleton-এ যেভাবে আছে, সেভাবেই রেখেছি
    @FXML private Label nameError;

    @FXML private Label passError;
    @FXML private PasswordField passwordField;

    @FXML private ChoiceBox<?> userTypeBox; // Admin / Employee / Client
    @FXML private Label userTypeError;

    private static final Pattern EMAIL_RX = Pattern.compile(
            "^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}$",
            Pattern.CASE_INSENSITIVE
    );

    @FXML
    private void initialize() {
        // ChoiceBox<?> -> ChoiceBox<String> কাস্ট করে আইটেম সেট করা
        if (userTypeBox != null) {
            @SuppressWarnings("unchecked")
            ChoiceBox<String> cb = (ChoiceBox<String>) userTypeBox;
            cb.getItems().setAll("Admin", "Employee", "Client");
            cb.getSelectionModel().select("Client");
        }

        // শুরুতে সব এরর হাইড
        hide(nameError); hide(emailError); hide(passError); hide(confirmPassError); hide(userTypeError);

        // Optional: লাইভ ভ্যালিডেশন
        if (namField != null) namField.textProperty().addListener((o, ov, nv) -> validateName());
        if (emailField != null) emailField.textProperty().addListener((o, ov, nv) -> validateEmail());
        if (passwordField != null) passwordField.textProperty().addListener((o, ov, nv) -> validatePassword());
        if (confirmPasswordField != null) confirmPasswordField.textProperty().addListener((o, ov, nv) -> validateConfirmPassword());
    }

    @FXML
    void goToLoginEvent(MouseEvent event) {
        HelloApplication.changeScene("login");
    }

    @FXML
    void registerEvent(ActionEvent event) {
        // আগের এরর ক্লিয়ার
        hide(nameError); hide(emailError); hide(passError); hide(confirmPassError); hide(userTypeError);

        boolean ok = true;

        if (!validateName()) ok = false;
        if (!validateEmail()) ok = false;
        if (!validatePassword()) ok = false;
        if (!validateConfirmPassword()) ok = false;
        if (!validateUserType()) ok = false;

        if (!ok) return;

        // TODO: এখানে তোমার backend/DB-তে user সেভ করার কল দাও
        // saveUser(namField.getText().trim(), emailField.getText().trim(), passwordField.getText(), getSelectedRole());

        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("Registration");
        a.setHeaderText(null);
        a.setContentText("Account created successfully. Please login.");
        a.showAndWait();

        HelloApplication.changeScene("login");
    }

    // ---------- Validation helpers ----------

    private boolean validateName() {
        if (namField == null) return true;
        String name = safeTrim(namField.getText());
        if (name.isEmpty()) {
            show(nameError, "Name is required.");
            return false;
        }
        hide(nameError);
        return true;
    }

    private boolean validateEmail() {
        if (emailField == null) return true;
        String email = safeTrim(emailField.getText());
        if (email.isEmpty()) {
            show(emailError, "Email is required.");
            return false;
        }
        if (!EMAIL_RX.matcher(email).matches()) {
            show(emailError, "Enter a valid email address.");
            return false;
        }
        hide(emailError);
        return true;
    }

    private boolean validatePassword() {
        if (passwordField == null) return true;
        String pass = passwordField.getText() == null ? "" : passwordField.getText();
        if (pass.isEmpty()) {
            show(passError, "Password is required.");
            return false;
        }
        if (pass.length() < 6) {
            show(passError, "Password must be at least 6 characters.");
            return false;
        }
        hide(passError);
        return true;
    }

    private boolean validateConfirmPassword() {
        if (confirmPasswordField == null || passwordField == null) return true;
        String pass = passwordField.getText() == null ? "" : passwordField.getText();
        String cpass = confirmPasswordField.getText() == null ? "" : confirmPasswordField.getText();
        if (cpass.isEmpty()) {
            show(confirmPassError, "Confirm your password.");
            return false;
        }
        if (!cpass.equals(pass)) {
            show(confirmPassError, "Passwords do not match.");
            return false;
        }
        hide(confirmPassError);
        return true;
    }

    private boolean validateUserType() {
        if (userTypeBox == null) return true;
        @SuppressWarnings("unchecked")
        ChoiceBox<String> cb = (ChoiceBox<String>) userTypeBox;
        String role = cb.getValue();
        if (role == null || role.isEmpty()) {
            show(userTypeError, "Select a user type.");
            return false;
        }
        hide(userTypeError);
        return true;
    }

    private String getSelectedRole() {
        if (userTypeBox == null) return "Client";
        @SuppressWarnings("unchecked")
        ChoiceBox<String> cb = (ChoiceBox<String>) userTypeBox;
        String v = cb.getValue();
        return v == null ? "Client" : v;
    }

    // ---------- UI helpers ----------

    private void show(Label l, String m) {
        if (l == null) return;
        l.setText(m == null ? "" : m);
        l.setManaged(true);
        l.setVisible(true);
    }

    private void hide(Label l) {
        if (l == null) return;
        l.setText("");
        l.setManaged(false);
        l.setVisible(false);
    }

    private String safeTrim(String s) {
        return s == null ? "" : s.trim();
    }
}
