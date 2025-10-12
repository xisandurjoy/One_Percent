package com.onepercent.one_percent.Controllers;

import com.onepercent.one_percent.HelloApplication;
import com.onepercent.one_percent.services.UserService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;

import java.util.Optional;

public class ForgotController {

    @FXML private PasswordField confirmNewPasswordField;
    @FXML private Label confirmPassError;

    @FXML private Label emailError;
    @FXML private TextField emailField;

    @FXML private PasswordField newPasswordFile;   // step-2
    @FXML private Label newpassError;

    @FXML private Label otpError;
    @FXML private PasswordField otpField;          // **step-1 pane-এই থাকতে হবে**

    @FXML private AnchorPane passwordSetPane;      // step-2: set new password
    @FXML private AnchorPane resetPasswordPane;    // step-1: email + otp

    private final UserService userService = new UserService();
    private String currentEmail = null;

    // double-send ঠেকাতে ছোট guard
    private boolean otpSending = false;

    @FXML
    private void initialize() {
        showStep(resetPasswordPane);
        clearErrors();

        // Enter on email => only SEND OTP (no pane change)
        if (emailField != null) {
            emailField.setOnAction(e -> sendOtpFlow(false)); // false = don't show alerts
        }
    }

    /* ===== Navigation ===== */
    @FXML
    void backToLoginEvent(MouseEvent event) {
        HelloApplication.changeScene("login");
    }

    @FXML
    void backToresetPassEvent(MouseEvent event) {
        clearErrors();
        showStep(resetPasswordPane);
    }

    /* ===== Step-1: SEND OTP (Enter on email / "Send code" button) ===== */
    @FXML
    void sendOTPEvent(ActionEvent event) {
        sendOtpFlow(true); // true = optional info alert
    }

    private void sendOtpFlow(boolean showInfoAlert) {
        if (otpSending) return;        // debounce
        otpSending = true;

        try {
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

            Optional<String> ok = userService.createResetCode(email);
            if (ok.isPresent()) {
                currentEmail = email;
                // কোনো কোড দেখানো হবে না, শুধু হিন্ট দিতে চাইলে:
                if (showInfoAlert) {
                    new Alert(Alert.AlertType.INFORMATION,
                            "A verification code has been sent to your email. Please check your inbox.")
                            .showAndWait();
                }
                // stay on same pane, focus OTP field
                if (otpField != null) otpField.requestFocus();
            } else {
                new Alert(Alert.AlertType.ERROR,
                        "Could not send verification code. Please check email configuration.")
                        .showAndWait();
            }
        } finally {
            otpSending = false;
        }
    }

    /* ===== Step-1: NEXT button ⇒ verify OTP then go to Step-2 ===== */
    @FXML
    void newPasswordEvent(ActionEvent event) {
        clearErrors();

        String email = (currentEmail != null) ? currentEmail : text(emailField);
        String code  = text(otpField);

        boolean ok = true;
        if (!isValidEmail(email)) { emailError.setText("Invalid email"); ok = false; }
        if (code.length() < 4)     { otpError.setText("Enter the code"); ok = false; }
        if (!ok) return;

        boolean verified = userService.verifyResetCode(email, code);
        if (verified) {
            showStep(passwordSetPane);  // এখনই দ্বিতীয় প্যানে যাবে
        } else {
            otpError.setText("Invalid or expired code");
        }
    }

    /* ===== Step-1: Resend link ===== */
    @FXML
    void resendCodeEvent(MouseEvent event) {
        // resend = আবার কেবল sendOtpFlow; pane change নয়
        sendOtpFlow(true);
    }

    /* ===== Step-2: SAVE new password ===== */
    @FXML
    void savePasswordEvent(ActionEvent event) {
        clearErrors();

        String email = (currentEmail != null) ? currentEmail : text(emailField);
        String p1    = newPasswordFile.getText();
        String p2    = confirmNewPasswordField.getText();

        boolean ok = true;
        if (!isValidEmail(email))             { emailError.setText("Invalid email"); ok = false; }
        if (p1 == null || p1.length() < 6)    { newpassError.setText("Min 6 characters"); ok = false; }
        if (p2 == null || !p2.equals(p1))     { confirmPassError.setText("Passwords do not match"); ok = false; }
        if (!ok) return;

        boolean updated = userService.updatePasswordByEmail(email, p1);
        if (updated) {
            new Alert(Alert.AlertType.INFORMATION, "Password updated. Please login.").showAndWait();
            HelloApplication.changeScene("login");
        } else {
            new Alert(Alert.AlertType.ERROR, "Failed to update password. Try again.").showAndWait();
        }
    }

    /* ===== Helpers ===== */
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
