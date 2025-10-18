package com.onepercent.one_percent.Controllers;

import com.onepercent.one_percent.HelloApplication;
import com.onepercent.one_percent.models.Employee;
import com.onepercent.one_percent.services.AuthService;
import com.onepercent.one_percent.services.EmployeeService;
import com.onepercent.one_percent.session.Session;
import javafx.embed.swing.SwingFXUtils;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.stage.FileChooser;

import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;

public class EmployeeProfileController {

    // ===== Left Nav =====
    @FXML private Label employeeNameLabel;
    @FXML private AnchorPane navigation;

    // ===== Right Pane Widgets =====
    @FXML private TextField txtFullName;
    @FXML private TextField txtEmail;
    @FXML private TextField txtPhone;
    @FXML private TextField txtDesignation;
    @FXML private TextField txtDepartment;
    @FXML private DatePicker dpJoinDate;

    // Address (FXML এ আছে; DB model-এ নেই — UI-only for now)
    @FXML private TextArea txtPresentAddress;
    @FXML private TextArea txtPermanentAddress;

    // Image
    @FXML private ImageView profileImage;

    // Security
    @FXML private PasswordField txtCurrentPass;
    @FXML private PasswordField txtNewPass;
    @FXML private PasswordField txtConfirmPass;

    // Footer
    @FXML private Label statusLabel;

    private final EmployeeService employeeService = new EmployeeService();
    private final AuthService authService = new AuthService();

    private Employee current;           // logged-in employee (from Session)
    private boolean editMode = false;   // toggle edit/save
    private File selectedImageFile;     // temporarily hold chosen file

    @FXML
    public void initialize() {
        // 1) Load current employee from Session
        current = Session.currentEmployee();  // ✅ সঠিক

        if (current == null) {
            // fallback: যদি শুধু id থাকে
            int id = Session.currentEmployeeId();
            if (id > 0) {
                current = employeeService.listAll().stream()
                        .filter(e -> e.getId() == id)
                        .findFirst()
                        .orElse(null);
            }
        }

        if (current == null) {
            err("No active employee session. Please log in.");
            disableAll(true);
            return;
        }

        employeeNameLabel.setText(current.getName() == null ? "Employee" : current.getName());
        fillForm(current);
        setEdit(false);
        info("Profile loaded.");
    }

    /* ----------------- Navigation ----------------- */
    @FXML void goDashboard(ActionEvent e){ HelloApplication.changeScene("employeedashboard.fxml"); }
    @FXML void goProjects(ActionEvent e){  HelloApplication.changeScene("employee_projects.fxml"); }
    @FXML void goMyTasks(ActionEvent e){   HelloApplication.changeScene("employee_tasks.fxml"); }
    @FXML void goNotices(ActionEvent e){   HelloApplication.changeScene("employee_notices.fxml"); }
    @FXML void goProfile(ActionEvent e){   /* already here */ }
    @FXML void goSettings(ActionEvent e){  HelloApplication.changeScene("employee_settings.fxml"); }
    @FXML void logOutEvent(ActionEvent e){ Session.clear(); HelloApplication.changeScene("login.fxml"); }

    /* ----------------- Header Buttons ----------------- */
    @FXML
    void onEditProfile(ActionEvent e) {
        if (current == null){ err("No employee selected."); return; }
        setEdit(true);
        info("Edit mode ON.");
    }

    @FXML
    void onSaveProfile(ActionEvent e) {
        if (current == null){ err("No employee selected."); return; }

        // Validation (basic)
        String name = nv(txtFullName.getText());
        String email = nv(txtEmail.getText());
        if (name.isEmpty()) { err("Full Name required."); return; }
        if (email.isEmpty()) { err("Email required."); return; }

        // Apply UI -> model
        current.setName(name);
        current.setEmail(email);
        current.setPhone(nv(txtPhone.getText()));
        current.setDesignation(nv(txtDesignation.getText()));
        current.setDept(nv(txtDepartment.getText()));
        LocalDate jd = dpJoinDate.getValue();
        current.setJoinDate(jd);

        // NOTE: Present/Permanent Address — model-এ নেই। চাইলে পরে columns যোগ করে persist করা যাবে।

        // Image persist: যদি নতুন ছবি select করা থাকে তাহলে copy করে path save করবো
        if (selectedImageFile != null) {
            try {
                String outPath = copyProfileImage(selectedImageFile, current.getId());
                current.setImagePath(outPath);
            } catch (IOException ioEx) {
                err("Image save failed: " + ioEx.getMessage());
                return;
            }
        }

        try {
            boolean ok = employeeService.update(current);
            if (ok){
                Session.currentEmployee(current); // refresh session cache
                setEdit(false);
                info("Profile updated.");
            } else err("Nothing updated.");
        } catch (Exception ex){
            err(ex.getMessage());
        }
    }

    /* ----------------- Image actions ----------------- */
    @FXML
    void onUploadImage(ActionEvent e){
        if (current == null){ err("No employee selected."); return; }

        FileChooser fc = new FileChooser();
        fc.setTitle("Choose Profile Photo");
        fc.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Images", ".png", ".jpg", "*.jpeg")
        );
        File f = fc.showOpenDialog(profileImage.getScene().getWindow());
        if (f != null){
            try {
                Image img = new Image(f.toURI().toString());
                profileImage.setImage(img);
                selectedImageFile = f;
                info("Image selected. Click Save to apply.");
            } catch (Exception ex){
                err("Invalid image: "+ex.getMessage());
            }
        }
    }

    @FXML
    void onRemoveImage(ActionEvent e){
        if (current == null){ err("No employee selected."); return; }
        profileImage.setImage(null);
        selectedImageFile = null;
        current.setImagePath(null);
        info("Image cleared. Click Save to apply.");
    }

    /* ----------------- Security ----------------- */
    @FXML
    void onChangePassword(ActionEvent e){
        if (current == null){ err("No employee selected."); return; }

        String cur = nv(txtCurrentPass.getText());
        String npw = nv(txtNewPass.getText());
        String cfm = nv(txtConfirmPass.getText());
        if (npw.isEmpty() || !npw.equals(cfm)) { err("New & Confirm password mismatch."); return; }

        try {
            // AuthService–এ employee ভিত্তিক method ধরে নিলাম
            boolean ok = authService.changePasswordForEmployee(current.getId(), cur, npw);
            if (ok){
                txtCurrentPass.clear(); txtNewPass.clear(); txtConfirmPass.clear();
                info("Password changed.");
            } else {
                err("Current password incorrect.");
            }
        } catch (Exception ex){
            err(ex.getMessage());
        }
    }

    /* ----------------- Helpers ----------------- */

    private void fillForm(Employee e){
        txtFullName.setText(nv(e.getName()));
        txtEmail.setText(nv(e.getEmail()));
        txtPhone.setText(nv(e.getPhone()));
        txtDesignation.setText(nv(e.getDesignation()));
        txtDepartment.setText(nv(e.getDept()));
        dpJoinDate.setValue(e.getJoinDate());

        // Load image if path exists
        if (e.getImagePath()!=null && !e.getImagePath().isBlank()){
            File f = new File(e.getImagePath());
            if (f.exists()) {
                profileImage.setImage(new Image(f.toURI().toString()));
            } else {
                profileImage.setImage(null);
            }
        } else {
            profileImage.setImage(null);
        }
    }

    private void setEdit(boolean on){
        editMode = on;
        txtFullName.setEditable(on);
        txtEmail.setEditable(on);
        txtPhone.setEditable(on);
        txtDesignation.setEditable(on);
        txtDepartment.setEditable(on);
        dpJoinDate.setDisable(!on);

        txtPresentAddress.setEditable(on);   // UI-only
        txtPermanentAddress.setEditable(on); // UI-only
    }

    private void disableAll(boolean on){
        if (on) setEdit(false);
        if (navigation!=null) navigation.setDisable(on);
    }

    private static String nv(String s){ return s==null? "": s.trim(); }

    private void info(String m){ statusLabel.setStyle("-fx-text-fill:#444;"); statusLabel.setText(m); }
    private void err(String m){ statusLabel.setStyle("-fx-text-fill:#c62828;"); statusLabel.setText("❌ "+m); }

    /** নির্বাচিত ছবি project-folder এ কপি করে canonical path ফেরত দেবে */
    private String copyProfileImage(File src, int employeeId) throws IOException {
        // target: ./user-photos/emp_<id>.png
        File dir = new File("user-photos");
        if (!dir.exists()) dir.mkdirs();

        File out = new File(dir, "emp_"+employeeId+".png");
        // read -> write PNG
        Image img = new Image(src.toURI().toString());
        ImageIO.write(SwingFXUtils.fromFXImage(img, null), "png", out);
        return out.getCanonicalPath();
    }
}