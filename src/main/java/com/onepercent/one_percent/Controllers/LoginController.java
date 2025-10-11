package com.onepercent.one_percent.Controllers;

import com.onepercent.one_percent.HelloApplication;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;

import java.util.regex.Pattern;

public class LoginController {

    @FXML private Label emailError;
    @FXML private TextField emailField;
    @FXML private Label passwordError;
    @FXML private PasswordField passwordField;

    // আপনার skeleton ছিল ChoiceBox<?>; FXML-এ generics উপেক্ষা করা হয়, তাই কোডে String কাস্ট করছি।
    @FXML private ChoiceBox<?> roleChoice;

    // Practical email regex
    private static final Pattern EMAIL_RX = Pattern.compile(
            "^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}$",
            Pattern.CASE_INSENSITIVE
    );

    @FXML
    private void initialize() {
        // Role তালিকা সেট করা (generics-safe cast)
        if (roleChoice != null) {
            @SuppressWarnings("unchecked")
            ChoiceBox<String> rc = (ChoiceBox<String>) roleChoice;
            rc.getItems().setAll("Admin", "Employee", "Client");
            rc.getSelectionModel().selectFirst();
        }

        hide(emailError);
        hide(passwordError);

        // Live validation (optional)
        if (emailField != null) {
            emailField.textProperty().addListener((o, ov, nv) -> validateEmail());
        }
        if (passwordField != null) {
            passwordField.textProperty().addListener((o, ov, nv) -> validatePassword());
        }
    }

    @FXML
    void forgotEvent(MouseEvent event) {
        HelloApplication.changeScene("forgot");
    }

    @FXML
    void regEvent(MouseEvent event) {
        HelloApplication.changeScene("registration");
    }

    @FXML
    void loginEvent(ActionEvent event) {
        hide(emailError);
        hide(passwordError);

        boolean okEmail = validateEmail();
        boolean okPass  = validatePassword();
        if (!okEmail || !okPass) return;

        String role = getSelectedRole();

        // TODO: এখানে আপনার প্রকৃত Auth/DB যাচাই কল করুন।
        // ডেমো হিসেবে true ধরা হলো; ব্যর্থ হলে নিচের লাইন আনকমেন্ট করে দিন।
        // show(passwordError, "Invalid credentials."); return;

        // রোল-ভিত্তিক নেভিগেশন
        if ("Admin".equals(role)) {
            HelloApplication.changeScene("admindashboard");
        } else {
            HelloApplication.changeScene("welcome");
        }
    }

    // ---------- Helpers ----------

    private String getSelectedRole() {
        if (roleChoice == null) return "Client";
        @SuppressWarnings("unchecked")
        ChoiceBox<String> rc = (ChoiceBox<String>) roleChoice;
        String v = rc.getValue();
        return v == null ? "Client" : v;
    }

    private boolean validateEmail() {
        if (emailField == null) return true;
        String email = emailField.getText() == null ? "" : emailField.getText().trim();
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
            show(passwordError, "Password is required.");
            return false;
        }
        if (pass.length() < 6) {
            show(passwordError, "Password must be at least 6 characters.");
            return false;
        }
        hide(passwordError);
        return true;
    }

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
}
