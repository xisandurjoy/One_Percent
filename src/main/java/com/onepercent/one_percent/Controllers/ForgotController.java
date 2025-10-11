// src/main/java/com/onepercent/one_percent/Controllers/ForgotController.java
package com.onepercent.one_percent.Controllers;

import com.onepercent.one_percent.HelloApplication;
import com.onepercent.one_percent.services.UserService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;

import java.util.Optional;

public class ForgotController {

    @FXML private PasswordField confirmNewPasswordField;
    @FXML private Label confirmPassError;

    @FXML private Label emailError;
    @FXML private TextField emailField;

    @FXML private PasswordField newPasswordFile;   // fx:id তোমার মতোই রেখেছি
    @FXML private Label newpassError;

    @FXML private Label otpError;
    @FXML private PasswordField otpField;

    @FXML private AnchorPane passwordSetPane;      // Step-2: OTP + New password
    @FXML private AnchorPane resetPasswordPane;    // Step-1: Email

    private final UserService userService = new UserService();
    private String currentEmail = null;

    @FXML
    private void initialize() {
        // প্রথমে Step-1 visible, Step-2 hidden
        showStep(resetPasswordPane);

        clearErrors();

        // Enter চাপলে OTP পাঠানো—(FXML-এ onAction bind না থাকলেও কাজ করবে)
        if (emailField != null) {
            emailField.setOnAction(e -> sendOtpFlow()); // Enter key
            // বিকল্পভাবে KeyPressed:
            emailField.setOnKeyPressed(ke -> {
                if (ke.getCode() == KeyCode.ENTER) sendOtpFlow();
            });
        }
    }

    /* ================= Navigation ================= */

    @FXML
    void backToLoginEvent(MouseEvent event) {
        HelloApplication.changeScene("login");
    }

    @FXML
    void backToresetPassEvent(MouseEvent event) {
        clearErrors();
        showStep(resetPasswordPane);
    }

    /* ================= Step-1: Send OTP ================= */

    // First-pane “Next/Send OTP” বাটন
    @FXML
    void newPasswordEvent(ActionEvent event) {
        sendOtpFlow();
    }

    // যদি FXML-এ আলাদা “Send OTP” বাটনের onAction এই মেথডে bind করা থাকে
    @FXML
    void sendOTPEvent(ActionEvent event) {
        sendOtpFlow();
    }

    private void sendOtpFlow() {
        clearErrors();
        String email = text(emailField);

        if (!isValidEmail(email)) {
            emailError.setText("Enter a valid email");
            return;
        }
        if (userService.findByEmail(email).isEmpty()) {
            emailError.setText("No account found with this email");
            return;
        }

        Optional<String> code = userService.createResetCode(email);
        if (code.isPresent()) {
            currentEmail = email;
            // ডেমোতে ইউজারের সুবিধার জন্য কোড দেখিয়ে দিচ্ছি; প্রোডাকশনে এটা বাদ দাও।
            new Alert(Alert.AlertType.INFORMATION,
                    "A verification code has been sent to your email.\n\n(For demo): " + code.get()
                            + "\nValid for 10 minutes.").showAndWait();
            showStep(passwordSetPane);
        } else {
            new Alert(Alert.AlertType.ERROR,
                    "Failed to send verification code. Check your email config and try again.")
                    .showAndWait();
        }
    }

    /* ================= Step-2: Resend / Save Password ================= */

    @FXML
    void resendCodeEvent(MouseEvent event) {
        clearErrors();
        String email = (currentEmail != null) ? currentEmail : text(emailField);
        if (!isValidEmail(email)) {
            otpError.setText("Email invalid. Go back and enter email.");
            return;
        }
        Optional<String> code = userService.createResetCode(email);
        if (code.isPresent()) {
            currentEmail = email;
            new Alert(Alert.AlertType.INFORMATION,
                    "A new verification code has been sent.\n\n(For demo): " + code.get())
                    .showAndWait();
        } else {
            new Alert(Alert.AlertType.ERROR, "Could not resend the code. Try again.").showAndWait();
        }
    }

    @FXML
    void savePasswordEvent(ActionEvent event) {
        clearErrors();

        String email = currentEmail != null ? currentEmail : text(emailField);
        String code  = text(otpField);
        String p1    = newPasswordFile.getText();
        String p2    = confirmNewPasswordField.getText();

        boolean ok = true;
        if (!isValidEmail(email)) { emailError.setText("Invalid email"); ok = false; }
        if (code.length() < 4) { otpError.setText("Enter the code"); ok = false; }
        if (p1 == null || p1.length() < 6) { newpassError.setText("Min 6 characters"); ok = false; }
        if (p2 == null || !p2.equals(p1)) { confirmPassError.setText("Passwords do not match"); ok = false; }
        if (!ok) return;

        boolean codeOk = userService.verifyResetCode(email, code);
        if (!codeOk) {
            otpError.setText("Invalid or expired code");
            return;
        }

        boolean updated = userService.updatePasswordByEmail(email, p1);
        if (updated) {
            new Alert(Alert.AlertType.INFORMATION, "Password updated. Please login.").showAndWait();
            HelloApplication.changeScene("login");
        } else {
            new Alert(Alert.AlertType.ERROR, "Failed to update password. Try again.").showAndWait();
        }
    }

    /* ================= Helpers ================= */

    private void showStep(AnchorPane visible) {
        AnchorPane[] panes = {resetPasswordPane, passwordSetPane};
        for (AnchorPane p : panes) {
            boolean v = (p == visible);
            p.setVisible(v);
            p.setManaged(v);
        }
    }

    private void clearErrors() {
        if (emailError!=null) emailError.setText("");
        if (otpError!=null) otpError.setText("");
        if (newpassError!=null) newpassError.setText("");
        if (confirmPassError!=null) confirmPassError.setText("");
    }

    private String text(TextInputControl c) {
        return c == null || c.getText() == null ? "" : c.getText().trim();
    }

    private boolean isValidEmail(String e) {
        return e != null && e.matches("^[\\w._%+-]+@[\\w.-]+\\.[A-Za-z]{2,}$");
    }
}
