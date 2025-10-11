package com.onepercent.one_percent.Controllers;

import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;

import java.util.Objects;

@SuppressWarnings("unchecked")
public class ClientManagementController {

    // ---------- Panes / Cards ----------
    @FXML private AnchorPane ClientAddPane;
    @FXML private AnchorPane clientPane;

    // ---------- Inputs ----------
    @FXML private TextField idField, nameField, emailField, statusField, clientSearchField;
    @FXML private ComboBox<?> clientFilterBox;

    // ---------- Table ----------
    @FXML private TableView<?> clientTable;
    @FXML private TableColumn<?, ?> idclientColoum, nameClientColoum, emailClientColoum, statusClientColoum, clientActioncoloum;

    // ---------- Buttons / Icons ----------
    @FXML private Button addButton, editButton, deleteButton;
    @FXML private FontAwesomeIconView clientNotificationFont;

    // ---------- Stats labels ----------
    @FXML private Label clientTotalclientLabel, clientPendingLabel, clientActiveProjectLabel;

    // ---------- Nav (if wired in FXML) ----------
    @FXML private Button /*optional*/ reportEvent, settingEvent;

    // ---------- Data ----------
    private final ObservableList<Client> clients = FXCollections.observableArrayList();
    private FilteredList<Client> clientFiltered;

    // ---------- Model ----------
    public static class Client {
        public final String id, name, email, status;
        public Client(String id, String name, String email, String status) {
            this.id = ns(id); this.name = ns(name); this.email = ns(email); this.status = ns(status);
        }
        private static String ns(String s){ return s == null ? "" : s.trim(); }
    }

    // ================================= INIT =================================
    @FXML
    private void initialize() {
        // Table setup
        setupClientTable();

        // Filter combo
        setupClientFilterBox();

        // Seed demo data (remove in prod)
        clients.setAll(
                new Client("C-001", "Alice", "alice@mail.com", "Active"),
                new Client("C-002", "Bob", "bob@mail.com", "Pending"),
                new Client("C-003", "Charlie", "charlie@mail.com", "Blocked"),
                new Client("C-004", "Diana", "diana@mail.com", "Active")
        );
        refreshClientStats();
    }

    private void setupClientTable() {
        if (clientTable == null) return;
        TableView<Client> tv = (TableView<Client>) clientTable;

        TableColumn<Client, String> cId    = (TableColumn<Client, String>) idclientColoum;
        TableColumn<Client, String> cName  = (TableColumn<Client, String>) nameClientColoum;
        TableColumn<Client, String> cEmail = (TableColumn<Client, String>) emailClientColoum;
        TableColumn<Client, String> cStat  = (TableColumn<Client, String>) statusClientColoum;

        if (cId != null)    cId.setCellValueFactory(cd -> new ReadOnlyStringWrapper(cd.getValue().id));
        if (cName != null)  cName.setCellValueFactory(cd -> new ReadOnlyStringWrapper(cd.getValue().name));
        if (cEmail != null) cEmail.setCellValueFactory(cd -> new ReadOnlyStringWrapper(cd.getValue().email));
        if (cStat != null)  cStat.setCellValueFactory(cd -> new ReadOnlyStringWrapper(cd.getValue().status));

        // Filtering + sorting
        clientFiltered = new FilteredList<>(clients, x -> true);
        SortedList<Client> sorted = new SortedList<>(clientFiltered);
        sorted.comparatorProperty().bind(tv.comparatorProperty());
        tv.setItems(sorted);

        // Row selection -> form fill
        tv.getSelectionModel().selectedItemProperty().addListener((o, ov, nv) -> {
            Client sel = (Client) nv;
            if (sel != null) {
                set(idField, sel.id);
                set(nameField, sel.name);
                set(emailField, sel.email);
                set(statusField, sel.status);
            }
        });
    }

    private void setupClientFilterBox() {
        if (clientFilterBox == null) return;
        ComboBox<String> cb = (ComboBox<String>) clientFilterBox;
        cb.getItems().setAll("All", "Active", "Pending", "Blocked");
        cb.getSelectionModel().select("All");
        cb.valueProperty().addListener((o, ov, nv) -> applyClientFilter());
    }

    // ============================== EVENTS ==============================

    // ---- Nav (optional placeholders) ----
    @FXML void HomeEvent(ActionEvent event) { info("Navigate", "Home"); }
    @FXML void clientEvent(ActionEvent event) { info("Navigate", "Client"); }
    @FXML void employeeEvent(ActionEvent event) { info("Navigate", "Employee"); }
    @FXML void projectEvent(ActionEvent event) { info("Navigate", "Project"); }
    @FXML void reportEvent(ActionEvent event) { info("Reports", "Open reports (demo)."); }
    @FXML void settingEvent(ActionEvent event) { info("Settings", "Open settings (demo)."); }
    @FXML void logOutEvent(ActionEvent event) { info("Logout", "Implement scene change to login if needed."); }

    // ---- Client CRUD ----
    @FXML
    void addEvent(ActionEvent event) {
        Client c = readClientFromForm();
        if (!validateClient(c)) return;
        clients.add(c);
        clearClientForm();
        refreshClientStats();
    }

    @FXML
    void editEvent(ActionEvent event) {
        Client selected = getSelectedClient();
        if (selected == null) { info("Client", "একটি Client সিলেক্ট করুন (টেবিল থেকে)।"); return; }
        // Replace selected with form values
        Client updated = readClientFromForm();
        if (!validateClient(updated)) return;

        clients.remove(selected);
        clients.add(updated);
        clearClientForm();
        refreshClientStats();
    }

    @FXML
    void deleteEvent(ActionEvent event) {
        Client selected = getSelectedClient();
        if (selected == null) { info("Client", "একটি Client সিলেক্ট করুন (টেবিল থেকে)।"); return; }
        clients.remove(selected);
        clearClientForm();
        refreshClientStats();
    }

    @FXML
    void clientRefreshEvent(ActionEvent event) {
        if (clientTable != null) ((TableView<Client>)clientTable).refresh();
        refreshClientStats();
    }

    @FXML
    void clientSearchEvent(KeyEvent event) {
        applyClientFilter();
    }

    @FXML
    void clientNotificationEvent(MouseEvent event) {
        info("Notifications", "ডেমো: এখানে ক্লায়েন্ট নোটিফিকেশন দেখানো হবে।");
    }

    @FXML
    void clientNotificationClearEvent(ActionEvent event) {
        info("Notifications", "ডেমো: সব নোটিফিকেশন ক্লিয়ার করা হলো।");
    }

    @FXML
    void crossClientnotification(MouseEvent event) {
        // TODO: যদি কোনো overlay/popup দেখাও, এখানে hide করো
    }

    // ============================== FILTER & STATS ==============================

    private void applyClientFilter() {
        if (clientFiltered == null) return;
        String q = t(clientSearchField).toLowerCase();
        String statusFilter = "All";
        if (clientFilterBox != null) {
            statusFilter = Objects.toString(((ComboBox<String>) clientFilterBox).getValue(), "All");
        }
        final String sf = statusFilter;

        clientFiltered.setPredicate(c ->
                (q.isBlank() ||
                        c.id.toLowerCase().contains(q) ||
                        c.name.toLowerCase().contains(q) ||
                        c.email.toLowerCase().contains(q) ||
                        c.status.toLowerCase().contains(q))
                        &&
                        ("All".equalsIgnoreCase(sf) || c.status.equalsIgnoreCase(sf))
        );
        refreshClientStats();
    }

    private void refreshClientStats() {
        int total = clients.size();
        long active = clients.stream().filter(c -> c.status.equalsIgnoreCase("Active")).count();
        long pending = clients.stream().filter(c -> c.status.equalsIgnoreCase("Pending")).count();

        set(clientTotalclientLabel, "Total: " + total);
        set(clientActiveProjectLabel, "Active: " + active);
        set(clientPendingLabel, "Pending: " + pending);
    }

    // ============================== HELPERS ==============================

    private Client getSelectedClient() {
        TableView<Client> tv = (TableView<Client>) clientTable;
        return tv == null ? null : tv.getSelectionModel().getSelectedItem();
    }

    private Client readClientFromForm() {
        return new Client(t(idField), t(nameField), t(emailField), t(statusField));
    }

    private boolean validateClient(Client c) {
        if (c.id.isEmpty())  { info("Validation", "Client ID দরকার।"); return false; }
        if (c.name.isEmpty()){ info("Validation", "Client Name দরকার।"); return false; }
        // চাইলে ইমেইল regex / status whitelist যোগ করতে পারো
        return true;
    }

    private void clearClientForm() {
        set(idField, ""); set(nameField, ""); set(emailField, ""); set(statusField, "");
        if (clientTable != null) ((TableView<Client>)clientTable).getSelectionModel().clearSelection();
    }

    private String t(TextField tf) { return tf == null || tf.getText() == null ? "" : tf.getText().trim(); }
    private void set(TextField tf, String v) { if (tf != null) tf.setText(v == null ? "" : v); }
    private void set(Label l, String v) { if (l != null) l.setText(v == null ? "" : v); }

    private void info(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, msg);
        a.setTitle(title);
        a.setHeaderText(null);
        a.showAndWait();
    }
}
