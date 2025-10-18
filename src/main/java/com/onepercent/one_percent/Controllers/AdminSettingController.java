package com.onepercent.one_percent.Controllers;

import com.onepercent.one_percent.HelloApplication;
import com.onepercent.one_percent.manager.ThemeManager;
import com.onepercent.one_percent.models.Prefs;
import com.onepercent.one_percent.models.Settings;
import com.onepercent.one_percent.services.AuthService;
import com.onepercent.one_percent.services.BackupService;
import com.onepercent.one_percent.services.SettingsService;
import com.onepercent.one_percent.utility.ConnectionSingleton;
import javafx.embed.swing.SwingFXUtils;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;

import javax.imageio.ImageIO;
import java.io.File;

public class AdminSettingController {

    // ----- Left Nav -----
    @FXML void HomeEvent(ActionEvent e){ HelloApplication.changeScene("admindashboard"); }
    @FXML void clientEvent(ActionEvent e){ HelloApplication.changeScene("clientManagement"); }
    @FXML void employeeEvent(ActionEvent e){ HelloApplication.changeScene("employeeManagement"); }
    @FXML void projectEvent(ActionEvent e){ HelloApplication.changeScene("projectManagement"); }
    @FXML void reportEvent(ActionEvent e){ HelloApplication.changeScene("reportManagement"); }
    @FXML void settingEvent(ActionEvent e){ /* already here */ }
    @FXML void logOutEvent(ActionEvent e){ HelloApplication.changeScene("login"); }

    // ----- Header -----
    @FXML private Label statusLabel;

    // ----- General -----
    @FXML private TextField orgNameField;
    @FXML private ComboBox<String> currencyBox;
    @FXML private ComboBox<String> languageBox;

    // ----- Appearance -----
    @FXML private ComboBox<String> themeBox;
    @FXML private Slider fontSizeSlider;
    @FXML private CheckBox compactModeCheck;

    // ----- DB -----
    @FXML private TextField dbHostField, dbNameField, dbUserField;
    @FXML private PasswordField dbPassField;

    // ----- Email/SMTP -----
    @FXML private TextField smtpHostField, smtpPortField, smtpUserField;
    @FXML private PasswordField smtpPassField;

    // ----- Profile & Security -----
    @FXML private ImageView profileImageView;
    @FXML private PasswordField newPasswordField, confirmPasswordField;

    // ----- Backup -----
    @FXML private TextField backupFolderField;

    private final SettingsService settingsService = new SettingsService();
    private final AuthService authService = new AuthService();
    private final BackupService backupService = new BackupService();

    @FXML
    private void initialize(){
        // General
        orgNameField.setText(Prefs.orgName());
        currencyBox.getItems().setAll("USD","BDT","EUR","INR","GBP");
        currencyBox.getSelectionModel().select(Prefs.currency());
        languageBox.getItems().setAll("en","bn","hi");
        languageBox.getSelectionModel().select(Prefs.language());

        // Appearance
        themeBox.getItems().setAll("Light","Dark");
        themeBox.getSelectionModel().select(Prefs.theme());
        fontSizeSlider.setValue(Prefs.fontSize());
        compactModeCheck.setSelected(Prefs.compactMode());

        // DB
        dbHostField.setText(Prefs.dbHost());
        dbNameField.setText(Prefs.dbName());
        dbUserField.setText(Prefs.dbUser());
        dbPassField.setText(Prefs.dbPass());

        // SMTP
        smtpHostField.setText(Prefs.smtpHost());
        smtpPortField.setText(String.valueOf(Prefs.smtpPort()));
        smtpUserField.setText(Prefs.smtpUser());
        smtpPassField.setText(Prefs.smtpPass());

        // Backup
        backupFolderField.setText(Prefs.backupFolder());

        info("Settings loaded");
    }

    // ===== Header actions =====
    @FXML
    void saveAllEvent(ActionEvent e){
        try {
            // General
            Prefs.orgName(orgNameField.getText());
            Prefs.currency(sel(currencyBox, Prefs.currency()));
            Prefs.language(sel(languageBox, Prefs.language()));

            // Appearance
            Prefs.theme(sel(themeBox, Prefs.theme()));
            Prefs.fontSize((int)Math.round(fontSizeSlider.getValue()));
            Prefs.compactMode(compactModeCheck.isSelected());

            // DB
            Settings s = new Settings(
                    val(dbHostField), val(dbNameField),
                    val(dbUserField), val(dbPassField));
            settingsService.testConnection(s);   // validate
            settingsService.save(s);
            ConnectionSingleton.reset();

            // SMTP
            int port = parseIntSafe(smtpPortField.getText(), 587);
            Prefs.smtp(val(smtpHostField), port, val(smtpUserField), val(smtpPassField), Prefs.backupEmail());

            // Backup
            Prefs.backupFolder(val(backupFolderField));

            // Apply theme to current scene
            Scene scene = statusLabel.getScene();
            if (scene!=null) ThemeManager.apply(scene, Prefs.theme());

            ok("All settings saved.");
        } catch (Exception ex){
            err(ex.getMessage());
        }
    }

    // ===== General =====
    @FXML void savePreferencesEvent(ActionEvent e){
        Prefs.orgName(orgNameField.getText());
        Prefs.currency(sel(currencyBox, Prefs.currency()));
        Prefs.language(sel(languageBox, Prefs.language()));
        ok("Preferences saved.");
    }

    // ===== Appearance =====
    @FXML void applyThemeEvent(ActionEvent e){
        Prefs.theme(sel(themeBox, Prefs.theme()));
        Prefs.fontSize((int)Math.round(fontSizeSlider.getValue()));
        Prefs.compactMode(compactModeCheck.isSelected());
        Scene scene = statusLabel.getScene();
        if (scene!=null) ThemeManager.apply(scene, Prefs.theme());
        ok("Theme applied.");
    }

    // ===== Database =====
    @FXML void testConnectionEvent(ActionEvent e){
        try {
            Settings s = new Settings(val(dbHostField), val(dbNameField), val(dbUserField), val(dbPassField));
            settingsService.testConnection(s);
            ok("DB connection OK.");
        } catch (Exception ex){ err(ex.getMessage()); }
    }

    @FXML void saveDbConfigEvent(ActionEvent e){
        try {
            Settings s = new Settings(val(dbHostField), val(dbNameField), val(dbUserField), val(dbPassField));
            settingsService.testConnection(s);
            settingsService.save(s);
            ConnectionSingleton.reset();
            ok("DB config saved.");
        } catch (Exception ex){ err(ex.getMessage()); }
    }

    // ===== Email / SMTP =====
    @FXML void testMailConfigEvent(ActionEvent e){
        try {
            int port = parseIntSafe(smtpPortField.getText(), 587);
            Prefs.smtp(val(smtpHostField), port, val(smtpUserField), val(smtpPassField), Prefs.backupEmail());
            String to = Prefs.backupEmail().isEmpty()? Prefs.smtpUser() : Prefs.backupEmail();
            backupService.sendTestMail(to);
            ok("Test email sent to " + to);
        } catch (Exception ex){ err(ex.getMessage()); }
    }

    @FXML void saveMailConfigEvent(ActionEvent e){
        int port = parseIntSafe(smtpPortField.getText(), 587);
        Prefs.smtp(val(smtpHostField), port, val(smtpUserField), val(smtpPassField), Prefs.backupEmail());
        ok("Email config saved.");
    }

    // ===== Profile & Security =====
    @FXML void uploadProfileImageEvent(ActionEvent e){
        try {
            FileChooser fc = new FileChooser();
            fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images", "*.png","*.jpg","*.jpeg"));
            File f = fc.showOpenDialog(statusLabel.getScene().getWindow());
            if (f!=null){
                Image img = new Image(f.toURI().toString());
                profileImageView.setImage(img);
                // (optional) save preview to temp to prove write
                ImageIO.write(SwingFXUtils.fromFXImage(img, null), "png", File.createTempFile("pp_", ".png"));
                ok("Profile image loaded.");
            }
        } catch (Exception ex){ err(ex.getMessage()); }
    }

    @FXML void changePasswordEvent(ActionEvent e){
        String np = val(newPasswordField);
        String cp = val(confirmPasswordField);
        if (np.isEmpty() || !np.equals(cp)){ err("Password mismatch."); return; }
        try {
            boolean done = authService.changePassword("admin", /*current*/"", np);
            if (done){
                newPasswordField.clear(); confirmPasswordField.clear();
                ok("Password updated.");
            } else err("Current password invalid.");
        } catch (Exception ex){ err(ex.getMessage()); }
    }

    // ===== Backup =====
    @FXML void browseBackupFolderEvent(ActionEvent e){
        DirectoryChooser dc = new DirectoryChooser();
        File dir = dc.showDialog(statusLabel.getScene().getWindow());
        if (dir!=null){
            backupFolderField.setText(dir.getAbsolutePath());
            Prefs.backupFolder(dir.getAbsolutePath());
        }
    }

    @FXML void backupNowEvent(ActionEvent e){
        try {
            String to = Prefs.backupEmail().isEmpty()? Prefs.smtpUser() : Prefs.backupEmail();
            backupService.exportAllAndSend(to);
            ok("Backup sent to " + to);
        } catch (Exception ex){ err(ex.getMessage()); }
    }

    // --------- helpers ----------
    private static String val(TextField f){ return f.getText()==null? "" : f.getText().trim(); }
    private static String sel(ComboBox<String> box, String def){
        String v = box.getSelectionModel().getSelectedItem();
        return v==null? def : v;
    }
    private static int parseIntSafe(String s, int def){
        try { return Integer.parseInt(s.trim()); } catch (Exception e){ return def; }
    }
    private void info(String m){ statusLabel.setStyle(""); statusLabel.setText(m); }
    private void ok(String m){ statusLabel.setStyle("-fx-text-fill:#177d3a;"); statusLabel.setText(m); }
    private void err(String m){ statusLabel.setStyle("-fx-text-fill:#c62828;"); statusLabel.setText("❌ "+m); }
}
