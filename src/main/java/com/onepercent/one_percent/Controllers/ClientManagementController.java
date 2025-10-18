package com.onepercent.one_percent.Controllers;

import com.onepercent.one_percent.HelloApplication;
import com.onepercent.one_percent.models.Client;
import com.onepercent.one_percent.services.ClientService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class ClientManagementController {

    /* ------------ Panes (FXML names kept as-is) ------------ */
    @FXML private AnchorPane ClientAddPane;
    @FXML private AnchorPane viewDetailPane;

    /* ------------ Add/Edit form fields (FXML names kept as-is) ------------ */
    @FXML private TextField addIdField;
    @FXML private TextField addNameField;
    @FXML private TextField addEmailField;
    @FXML private TextField addPhonField;     // FXML typo kept as-is
    @FXML private TextField addCompanyField;
    @FXML private TextField addAddressField;
    @FXML private TextField addStatusField;
    @FXML private ImageView addImageView;

    /* ------------ View details labels (FXML names kept as-is) ------------ */
    @FXML private Label viewNameLabel;
    @FXML private Label viewEmailLabel;
    @FXML private Label viewPhoneLabel;
    @FXML private Label viewCompanyLabel;
    @FXML private Label viewAddressLabel;
    @FXML private Label viewStatusLabel;
    @FXML private Label viewRecentActivitiesLabel;
    @FXML private ImageView viewImageshow;    // FXML name kept as-is

    /* ------------ Table & columns (FXML names kept as-is) ------------ */
    @FXML private TableView<Client> clientTable;
    @FXML private TableColumn<Client, Number> clientIdColoum;      // kept
    @FXML private TableColumn<Client, String> clientNameColoum;    // kept
    @FXML private TableColumn<Client, String> clientEmailColoum;   // kept
    @FXML private TableColumn<Client, String> clientPhoneColoum;   // kept
    @FXML private TableColumn<Client, String> clientStatuscoloum;  // kept

    /* ------------ Top stats / search / filter (FXML names kept as-is) ------------ */
    @FXML private Label clientTotalclientLabel; // kept
    @FXML private Label clientActiveProjectLabel;
    @FXML private Label clientPendingLabel;
    @FXML private TextField clientSearchField;
    @FXML private ComboBox<String> clientFilterBox;

    /* ------------ Internal state (refactored / conventional) ------------ */
    private final ClientService clientService = new ClientService();
    private final ObservableList<Client> masterList = FXCollections.observableArrayList();
    private FilteredList<Client> filteredList;
    private SortedList<Client> sortedList;

    private String pickedImagePath = null;     // form image path
    private Client currentViewedClient = null; // which client is shown in view pane

    /* ===================== Initialize ===================== */
    @FXML
    private void initialize() {
        // hide both panes initially
        hidePane(ClientAddPane);
        hidePane(viewDetailPane);

        // table column bindings
        clientIdColoum.setCellValueFactory(d -> d.getValue().idProperty());
        clientNameColoum.setCellValueFactory(d -> d.getValue().nameProperty());
        clientEmailColoum.setCellValueFactory(d -> d.getValue().emailProperty());
        clientPhoneColoum.setCellValueFactory(d -> d.getValue().phoneProperty());
        clientStatuscoloum.setCellValueFactory(d -> d.getValue().statusProperty());

        // load data
        reloadTable();

        // search/filter setup
        filteredList = new FilteredList<>(masterList, _c -> true);
        sortedList = new SortedList<>(filteredList);
        sortedList.comparatorProperty().bind(clientTable.comparatorProperty());
        clientTable.setItems(sortedList);

        if (clientFilterBox != null) {
            clientFilterBox.setItems(FXCollections.observableArrayList(
                    "All", "Client", "Prospect", "Active", "Paused", "Archived"
            ));
            clientFilterBox.getSelectionModel().selectFirst();
            clientFilterBox.valueProperty().addListener((obs, oldVal, newVal) -> applyFilter());
        }

        // table selection -> show details
        clientTable.setOnMouseClicked(e -> {
            Client selected = clientTable.getSelectionModel().getSelectedItem();
            if (selected != null) showDetails(selected);
        });
        clientTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, sel) -> {
            if (sel != null) {
                if (clientTotalclientLabel != null) clientTotalclientLabel.setText(String.valueOf(masterList.size()));
                if (clientActiveProjectLabel != null) clientActiveProjectLabel.setText(String.valueOf(sel.getActiveProjects()));
                if (clientPendingLabel != null) clientPendingLabel.setText(String.valueOf(sel.getPending()));
            }
        });
    }

    /* ===================== Reload & Filter ===================== */
    private void reloadTable() {
        masterList.setAll(clientService.findAll());
        if (clientTotalclientLabel != null) clientTotalclientLabel.setText(String.valueOf(masterList.size()));
        applyFilter();
    }

    private void applyFilter() {
        final String query = safe(clientSearchField == null ? "" : clientSearchField.getText()).toLowerCase();
        final String status = Optional.ofNullable(clientFilterBox == null ? "All" : clientFilterBox.getValue()).orElse("All");

        if (filteredList == null) return;
        filteredList.setPredicate(c -> {
            if (!"All".equalsIgnoreCase(status) && !Objects.equals(c.getStatus(), status)) return false;
            if (query.isBlank()) return true;
            return containsIgnoreCase(c.getName(), query)
                    || containsIgnoreCase(c.getEmail(), query)
                    || containsIgnoreCase(c.getPhone(), query)
                    || containsIgnoreCase(c.getCompany(), query)
                    || containsIgnoreCase(c.getAddress(), query);
        });
    }

    private boolean containsIgnoreCase(String value, String q) {
        return safe(value).toLowerCase().contains(q);
    }

    /* ===================== View pane logic ===================== */
    private void showDetails(Client c) {
        currentViewedClient = c;

        viewNameLabel.setText("NAME : " + nz(c.getName()));
        viewEmailLabel.setText("EMAIL : " + nz(c.getEmail()));
        viewPhoneLabel.setText("PHONE : " + nz(c.getPhone()));
        viewCompanyLabel.setText("COMPANY : " + nz(c.getCompany()));
        viewAddressLabel.setText("ADDRESS : " + nz(c.getAddress()));
        viewStatusLabel.setText("STATUS : " + nz(c.getStatus()));

        // Recent activities
        List<String> recent = clientService.getRecentActivities(c.getId(), 8);
        viewRecentActivitiesLabel.setText(recent.isEmpty() ? "No recent activity" : String.join("\n", recent));

        // Image
        setImage(viewImageshow, c.getImagePath());

        // pane visibility
        hidePane(ClientAddPane);
        showPane(viewDetailPane);
    }

    /* ===================== Edit pane logic ===================== */
    private void showEditFormWith(Client c) {
        // pre-fill
        addIdField.setText(String.valueOf(c.getId()));
        addNameField.setText(c.getName());
        addEmailField.setText(c.getEmail());
        addPhonField.setText(c.getPhone()); // FXML field kept as-is
        addCompanyField.setText(c.getCompany());
        addAddressField.setText(c.getAddress());
        addStatusField.setText(c.getStatus());
        pickedImagePath = c.getImagePath();
        setImage(addImageView, pickedImagePath);

        // pane visibility
        hidePane(viewDetailPane);
        showPane(ClientAddPane);
    }

    private void showBlankAddForm() {
        addIdField.clear();
        addNameField.clear();
        addEmailField.clear();
        addPhonField.clear();
        addCompanyField.clear();
        addAddressField.clear();
        addStatusField.clear();
        pickedImagePath = null;
        setImage(addImageView, null);

        hidePane(viewDetailPane);
        showPane(ClientAddPane);
    }

    /* ===================== FXML Handlers (names kept as-is) ===================== */

    @FXML
    void removeViewDetailsPane(MouseEvent event) {
        viewDetailPane.setVisible(false);
    }

    @FXML
    void offAddPaneEvent(MouseEvent event) {
        ClientAddPane.setVisible(false);
    }

    @FXML
    void showAddPaneEvent(ActionEvent event) {
        showBlankAddForm();
    }

    @FXML
    void goToEditEvent(ActionEvent event) {
        Client target = currentViewedClient != null
                ? currentViewedClient
                : clientTable.getSelectionModel().getSelectedItem();
        if (target == null) { alertWarn("Select a client first"); return; }
        showEditFormWith(target);
    }

    @FXML
    void deleteEvent(ActionEvent event) {
        Client target = currentViewedClient != null
                ? currentViewedClient
                : clientTable.getSelectionModel().getSelectedItem();
        if (target == null) { alertWarn("Select a client first"); return; }

        if (!confirm("Delete client \"" + target.getName() + "\"?")) return;

        boolean ok = clientService.delete(target.getId());
        if (ok) {
            alertInfo("Deleted");
            reloadTable();
            currentViewedClient = null;
            hidePane(viewDetailPane);
        } else {
            alertError("Delete failed");
        }
    }

    @FXML
    void addEvent(ActionEvent event) {
        // validate
        String name = safe(addNameField.getText());
        String email = safe(addEmailField.getText());
        if (name.isBlank()) { alertWarn("Name is required"); addNameField.requestFocus(); return; }
        if (!email.matches("^[\\w._%+-]+@[\\w.-]+\\.[A-Za-z]{2,}$")) { alertWarn("Valid email required"); addEmailField.requestFocus(); return; }

        // form -> model
        Client c = new Client();
        if (!safe(addIdField.getText()).isBlank()) {
            try { c.setId(Integer.parseInt(addIdField.getText().trim())); } catch (Exception ignore) {}
        }
        c.setName(name);
        c.setEmail(email.toLowerCase());
        c.setPhone(safe(addPhonField.getText()));   // FXML field kept
        c.setCompany(safe(addCompanyField.getText()));
        c.setAddress(safe(addAddressField.getText()));
        c.setStatus(safe(addStatusField.getText()).isBlank() ? "Client" : addStatusField.getText().trim());
        c.setImagePath(pickedImagePath);

        boolean ok = (c.getId() > 0) ? clientService.update(c) : clientService.insert(c);

        if (ok) {
            alertInfo("Saved");
            reloadTable();
            hidePane(ClientAddPane);
        } else {
            alertError("Save failed");
        }
    }

    @FXML
    void addUploadEvent(ActionEvent event) {
        FileChooser fc = new FileChooser();
        fc.setTitle("Choose Client Image");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif"));
        File f = fc.showOpenDialog(addImageView.getScene().getWindow());
        if (f != null) {
            pickedImagePath = f.getAbsolutePath();
            setImage(addImageView, pickedImagePath);
        }
    }

    @FXML
    void clientRefreshEvent(ActionEvent event) { reloadTable(); }

    @FXML
    void clientSearchEvent(KeyEvent event) { applyFilter(); }

    // Navigation stubs (kept as-is to match FXML if wired)

    @FXML void HomeEvent(ActionEvent e)     { HelloApplication.changeScene("admindashboard"); }
    @FXML void clientEvent(ActionEvent e)   { HelloApplication.changeScene("clientManagement"); }
    @FXML void employeeEvent(ActionEvent e) { HelloApplication.changeScene("employeemanagement"); }
    @FXML void projectEvent(ActionEvent e)  { HelloApplication.changeScene("projectManagement"); }
    @FXML void reportEvent(ActionEvent e)   { HelloApplication.changeScene("reportManagement"); }
    @FXML void settingEvent(ActionEvent e)  { HelloApplication.changeScene("adminSetting"); }
    @FXML void logOutEvent(ActionEvent e)   { HelloApplication.changeScene("login"); }


    /* ===================== Utils (refactored names) ===================== */
    private void hidePane(AnchorPane pane) {
        if (pane != null) { pane.setVisible(false); pane.setManaged(false); }
    }
    private void showPane(AnchorPane pane) {
        if (pane != null) { pane.setVisible(true); pane.setManaged(true); }
    }

    private void setImage(ImageView imageView, String path) {
        if (imageView == null) return;
        try {
            if (path == null || path.isBlank()) { imageView.setImage(null); return; }
            Image img = path.startsWith("file:")
                    ? new Image(path, true)
                    : new Image(new File(path).toURI().toString(), true);
            imageView.setImage(img);
        } catch (Exception ex) {
            imageView.setImage(null);
        }
    }

    private void alertInfo(String message){ new Alert(Alert.AlertType.INFORMATION, message).showAndWait(); }
    private void alertWarn(String message){ new Alert(Alert.AlertType.WARNING, message).showAndWait(); }
    private void alertError(String message){ new Alert(Alert.AlertType.ERROR, message).showAndWait(); }
    private boolean confirm(String message){
        return new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.OK, ButtonType.CANCEL)
                .showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    private static String safe(String s){ return s == null ? "" : s.trim(); }
    private static String nz(String s){ return s == null ? "" : s; }
}
