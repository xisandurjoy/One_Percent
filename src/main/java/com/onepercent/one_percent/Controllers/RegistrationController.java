package com.onepercent.one_percent.Controllers;

import com.onepercent.one_percent.HelloApplication;
import com.onepercent.one_percent.models.User;
import com.onepercent.one_percent.services.UserService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.stage.FileChooser;
import javafx.scene.control.TextInputControl;

import java.io.File;

public class RegistrationController {

    // Error labels
    @FXML private Label addressError, confirmPassError, emailError, fileError, nameError, passError, phoneError, userTypeError;

    // Step-1 fields
    @FXML private TextField namField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private ChoiceBox<String> userTypeBox;   // FXML-এও String বানাও

    // Step-2 fields
    @FXML private TextField phoneField;
    @FXML private TextField companyField;
    @FXML private TextField addressField;
    @FXML private TextField deptField;
    @FXML private ImageView profileImage;

    // Step panes
    @FXML private AnchorPane step1Anchorpane;
    @FXML private AnchorPane step2Anchorpane;

    // Services / state
    private final UserService userService = new UserService();
    private final User pendingUser = new User();   // Step-1 cache
    private String selectedImagePath = null;

    @FXML
    private void initialize() {
        // user types
        userTypeBox.getItems().setAll("ADMIN","EMPLOYEE","CLIENT");
        showStep1();
    }

    /* ---------------- Step switching ---------------- */
    private void showStep1() {
        step1Anchorpane.setVisible(true);  step1Anchorpane.setManaged(true);
        step2Anchorpane.setVisible(false); step2Anchorpane.setManaged(false);
    }
    private void showStep2() {
        step1Anchorpane.setVisible(false); step1Anchorpane.setManaged(false);
        step2Anchorpane.setVisible(true);  step2Anchorpane.setManaged(true);
    }

    /* ---------------- Events ---------------- */
    @FXML
    void backEvent(ActionEvent event) { showStep1(); }

    @FXML
    void goToLoginEvent(MouseEvent event) {
        HelloApplication.changeScene("login");
    }

    /** Step-1 → Next বোতনের হ্যান্ডলার (FXML-এ onAction bind করো) */
    @FXML
    void nextEvent(ActionEvent event) {
        clearErrors();
        if (!validateStep1()) return;

        // cache step-1
        pendingUser.setName(namField.getText().trim());
        pendingUser.setEmail(emailField.getText().trim());
        // username আলাদা না থাকলে email-ই ব্যবহার করো:
        pendingUser.setUsername(emailField.getText().trim());
        pendingUser.setPassword(passwordField.getText());  // plain (MVP)
        pendingUser.setUserType(userTypeBox.getValue());

        showStep2();
    }

    @FXML
    void uploadImage(ActionEvent event) {
        FileChooser fc = new FileChooser();
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images", "*.png","*.jpg","*.jpeg"));
        File f = fc.showOpenDialog(profileImage.getScene().getWindow());
        if (f != null) {
            selectedImagePath = f.getAbsolutePath();
            profileImage.setImage(new Image(f.toURI().toString()));
            fileError.setText("");
        }
    }

    @FXML
    void registerEvent(ActionEvent event) {
        clearErrors();
        if (!validateStep2()) return;

        pendingUser.setPhone(safe(phoneField));
        pendingUser.setCompany(safe(companyField));
        pendingUser.setAddress(safe(addressField));
        pendingUser.setDept(safe(deptField));
        pendingUser.setProfileImagePath(selectedImagePath);

        boolean ok = userService.register(pendingUser);
        if (ok) {
            new Alert(Alert.AlertType.INFORMATION, "Registration successful! Please login.").showAndWait();
            HelloApplication.changeScene("login");
        } else {
            new Alert(Alert.AlertType.ERROR, "Registration failed. Email/Username may already exist.").showAndWait();
        }
    }

    /* ---------------- Validation ---------------- */
    private boolean validateStep1() {
        boolean ok = true;

        if (isEmpty(namField)) { nameError.setText("Required"); ok = false; }

        String email = emailField.getText().trim();
        if (email.isEmpty() || !email.matches("^[\\w._%+-]+@[\\w.-]+\\.[A-Za-z]{2,}$")) {
            emailError.setText("Invalid email"); ok = false;
        }

        String p1 = passwordField.getText();
        String p2 = confirmPasswordField.getText();
        if (p1.length() < 6) { passError.setText("Min 6 chars"); ok = false; }
        if (!p1.equals(p2)) { confirmPassError.setText("Passwords do not match"); ok = false; }

        if (userTypeBox.getValue() == null) { userTypeError.setText("Select user type"); ok = false; }

        return ok;
    }

    private boolean validateStep2() {
        boolean ok = true;

        String phone = phoneField.getText().trim();
        if (!phone.isEmpty() && !phone.matches("^[+]?\\d{6,15}$")) {
            phoneError.setText("Invalid phone"); ok = false;
        }

        if (isEmpty(addressField)) { addressError.setText("Address required"); ok = false; }

        // Employee/Designer হলে dept রাখা ভালো:
        String type = userTypeBox.getValue();
        if ("EMPLOYEE".equals(type) || "DESIGNER".equals(type)) {
            if (isEmpty(deptField)) {
                // চাইলে আলাদা deptError লেবেল রাখো; আপাতত alert দিচ্ছি
                new Alert(Alert.AlertType.WARNING, "Please enter Department for this user type.").showAndWait();
                ok = false;
            }
        }
        return ok;
    }

    /* ---------------- Helpers ---------------- */
    private void clearErrors() {
        nameError.setText(""); emailError.setText(""); passError.setText("");
        confirmPassError.setText(""); userTypeError.setText("");
        phoneError.setText(""); addressError.setText(""); fileError.setText("");
    }
    private boolean isEmpty(TextInputControl c) {
        return c == null || c.getText() == null || c.getText().trim().isEmpty();
    }
    private String safe(TextInputControl c) {
        return c == null || c.getText() == null ? "" : c.getText().trim();
    }
}
