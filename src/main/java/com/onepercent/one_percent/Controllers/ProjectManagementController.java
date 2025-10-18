package com.onepercent.one_percent.Controllers;

import com.onepercent.one_percent.HelloApplication;
import com.onepercent.one_percent.models.Project;
import com.onepercent.one_percent.models.Client;
import com.onepercent.one_percent.models.Employee;
import com.onepercent.one_percent.services.ProjectService;
import com.onepercent.one_percent.services.ClientService;
import com.onepercent.one_percent.services.EmployeeService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class ProjectManagementController {

    // region FXML
    @FXML private TextField addBudgetField;
    @FXML private TextField addClientFiled;
    @FXML private DatePicker addDueDate;
    @FXML private TextField addManagerField;
    @FXML private TextField addNameField;
    @FXML private AnchorPane addPane;
    @FXML private ComboBox<String> addPriorityBox;
    @FXML private DatePicker addStartDate;
    @FXML private ComboBox<String> addStatusBox;

    @FXML private TableColumn<Project, String> clientColoum;
    @FXML private TableColumn<Client,  String> clientCompany;
    @FXML private TableColumn<Client,  Integer> clientId;
    @FXML private TableColumn<Client,  String> clientName;
    @FXML private TableView<Client> clientPickTable;
    @FXML private AnchorPane clientPickerPane;

    @FXML private Label completedProjectLabel;

    @FXML private TableColumn<Project, LocalDate> dueDateColoum;
    @FXML private ComboBox<String> filterBox;

    @FXML private TableColumn<Project, Integer> idColoum;

    @FXML private TableColumn<Project, String> managerColoum;
    @FXML private TableColumn<Employee, Integer> managerEmployeId;
    @FXML private TableColumn<Employee, String> managerEmployeeDesignation;
    @FXML private TableColumn<Employee, String> managerEmployeeName;
    @FXML private TableView<Employee> managerPickerEmployeeTableView;
    @FXML private AnchorPane managerPickerPane;

    @FXML private TableColumn<Project, String> nameColoum;

    @FXML private Label onGoingProjectLabel;
    @FXML private AnchorPane projectPane;

    @FXML private Label renectActivityLabel;
    @FXML private TextField searchField;

    @FXML private TableColumn<Project, LocalDate> startDateColoum;
    @FXML private TableView<Project> tableView;

    @FXML private Label totalProjectLabel;

    @FXML private Label viewBudgetLabel;
    @FXML private Label viewClientLabel;
    @FXML private AnchorPane viewDetailsPane;
    @FXML private Label viewDueDateLabel;
    @FXML private Label viewManagerLabel;
    @FXML private Label viewNameLabel;
    @FXML private Label viewPriorityLabel;
    @FXML private Label viewStartDateLabel;
    @FXML private Label viewStatusLabel;
    // endregion

    private final ProjectService projectService   = new ProjectService();
    private final ClientService clientService     = new ClientService();
    private final EmployeeService employeeService = new EmployeeService();

    private final ObservableList<Project> projects = FXCollections.observableArrayList();
    private final ObservableList<Client>  clients  = FXCollections.observableArrayList();
    private final ObservableList<Employee> employees = FXCollections.observableArrayList();

    private Integer editingProjectId = null; // null => create

    // temp selections from picker
    private Integer pickedClientId = null;
    private Integer pickedManagerId = null;

    @FXML
    public void initialize() {
        // hide panes initially
        addPane.setVisible(false);
        viewDetailsPane.setVisible(false);
        clientPickerPane.setVisible(false);
        managerPickerPane.setVisible(false);

        // combos
        addPriorityBox.setItems(FXCollections.observableArrayList("High","Medium","Low"));
        addStatusBox.setItems(FXCollections.observableArrayList("Planned","Ongoing","Completed","Hold"));

        // main table columns
        idColoum.setCellValueFactory(c -> new javafx.beans.property.SimpleIntegerProperty(c.getValue().getId()).asObject());
        nameColoum.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getName()));
        clientColoum.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                safe(c.getValue().getClientName())
        ));
        managerColoum.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                safe(c.getValue().getManagerName())
        ));
        startDateColoum.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getStartDate()));
        dueDateColoum.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getDueDate()));

        tableView.setItems(projects);

        // row click -> view details
        tableView.setRowFactory(tv -> {
            TableRow<Project> row = new TableRow<>();
            row.setOnMouseClicked(e -> {
                if (!row.isEmpty()) showDetails(row.getItem());
            });
            return row;
        });

        // picker tables
        clientId.setCellValueFactory(c -> new javafx.beans.property.SimpleIntegerProperty(c.getValue().getId()).asObject());
        clientName.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getName()));
        clientCompany.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(safe(c.getValue().getCompany())));
        clientPickTable.setItems(clients);
        clientPickTable.setRowFactory(tv -> {
            TableRow<Client> r = new TableRow<>();
            r.setOnMouseClicked(e -> {
                if (!r.isEmpty()) {
                    Client cl = r.getItem();
                    pickedClientId = cl.getId();
                    addClientFiled.setText(cl.getName());
                    clientPickerPane.setVisible(false);
                }
            });
            return r;
        });

        managerEmployeId.setCellValueFactory(c -> new javafx.beans.property.SimpleIntegerProperty(c.getValue().getId()).asObject());
        managerEmployeeName.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getName()));
        managerEmployeeDesignation.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(safe(c.getValue().getDesignation())));
        managerPickerEmployeeTableView.setItems(employees);
        managerPickerEmployeeTableView.setRowFactory(tv -> {
            TableRow<Employee> r = new TableRow<>();
            r.setOnMouseClicked(e -> {
                if (!r.isEmpty()) {
                    Employee em = r.getItem();
                    pickedManagerId = em.getId();
                    addManagerField.setText(em.getName());
                    managerPickerPane.setVisible(false);
                }
            });
            return r;
        });

        refreshAll();
    }

    private void refreshAll(){
        projects.setAll(projectService.listAll());
        totalProjectLabel.setText(String.valueOf(projectService.total()));
        onGoingProjectLabel.setText(String.valueOf(projectService.totalOngoing()));
        completedProjectLabel.setText(String.valueOf(projectService.totalCompleted()));
    }

    private static String safe(String s){ return s==null? "" : s; }

    private void showDetails(Project p){
        if (p==null) return;
        viewNameLabel.setText(safe(p.getName()));
        viewClientLabel.setText(safe(p.getClientName()) + (safe(p.getClientCompany()).isEmpty() ? "" : " ("+p.getClientCompany()+")"));
        viewManagerLabel.setText(safe(p.getManagerName()) + (safe(p.getManagerDesignation()).isEmpty() ? "" : " • "+p.getManagerDesignation()));
        viewBudgetLabel.setText(String.valueOf(p.getBudget()));
        viewPriorityLabel.setText(safe(p.getPriority()));
        viewStatusLabel.setText(safe(p.getStatus()));
        viewStartDateLabel.setText(p.getStartDate()==null? "-" : p.getStartDate().toString());
        viewDueDateLabel.setText(p.getDueDate()==null? "-" : p.getDueDate().toString());

        List<String> acts = projectService.recentActivities(p.getId(), 5);
        renectActivityLabel.setText(acts.isEmpty()? "No recent activity" :
                acts.stream().collect(Collectors.joining("\n")));

        viewDetailsPane.setVisible(true);
        addPane.setVisible(false);
        clientPickerPane.setVisible(false);
        managerPickerPane.setVisible(false);
        editingProjectId = null;
    }

    private void fillForm(Project p){
        editingProjectId = p.getId();
        addNameField.setText(p.getName());
        pickedClientId  = p.getClientId();
        pickedManagerId = p.getManagerEmployeeId();
        addClientFiled.setText(safe(p.getClientName()));
        addManagerField.setText(safe(p.getManagerName()));
        addBudgetField.setText(String.valueOf(p.getBudget()));
        addPriorityBox.getSelectionModel().select(p.getPriority());
        addStatusBox.getSelectionModel().select(p.getStatus());
        addStartDate.setValue(p.getStartDate());
        addDueDate.setValue(p.getDueDate());
    }

    private void clearForm(){
        editingProjectId = null;
        addNameField.clear();
        addClientFiled.clear();
        addManagerField.clear();
        addBudgetField.clear();
        addPriorityBox.getSelectionModel().clearSelection();
        addStatusBox.getSelectionModel().clearSelection();
        addStartDate.setValue(null);
        addDueDate.setValue(null);
        pickedClientId = null;
        pickedManagerId = null;
    }

    // ============== FXML Events ==============

    @FXML void showAddPaneEvent(ActionEvent e){
        clearForm();
        addPane.setVisible(true);
        viewDetailsPane.setVisible(false);
        clientPickerPane.setVisible(false);
        managerPickerPane.setVisible(false);
    }

    @FXML void addCancelEvent(ActionEvent e){
        addPane.setVisible(false);
    }

    @FXML void addSaveEvent(ActionEvent e){
        String name = addNameField.getText()==null? "" : addNameField.getText().trim();
        if (name.isEmpty()){
            alert("Name is required"); return;
        }
        if (pickedClientId==null){
            alert("Pick a client"); return;
        }
        if (pickedManagerId==null){
            alert("Pick a manager"); return;
        }

        double budget=0;
        try { if (!isBlank(addBudgetField.getText())) budget = Double.parseDouble(addBudgetField.getText().trim()); }
        catch (NumberFormatException ex){ alert("Invalid budget"); return; }

        Project p = new Project();
        p.setName(name);
        p.setClientId(pickedClientId);
        p.setManagerEmployeeId(pickedManagerId);
        p.setBudget(budget);
        p.setPriority(valueOf(addPriorityBox));
        p.setStatus(valueOf(addStatusBox));
        p.setStartDate(addStartDate.getValue());
        p.setDueDate(addDueDate.getValue());

        boolean ok;
        if (editingProjectId==null){
            ok = projectService.insert(p);
        } else {
            p.setId(editingProjectId);
            ok = projectService.update(p);
        }

        if (ok){
            refreshAll();
            addPane.setVisible(false);
            info("Saved");
        } else {
            alert("Save failed");
        }
    }

    @FXML void deleteEvent(ActionEvent e){
        Project sel = tableView.getSelectionModel().getSelectedItem();
        if (sel==null){ alert("Select a project"); return; }
        if (confirm("Delete project: "+sel.getName()+" ?")){
            if (projectService.delete(sel.getId())){
                refreshAll();
                viewDetailsPane.setVisible(false);
                info("Deleted");
            } else alert("Delete failed");
        }
    }

    @FXML void editEventGo(ActionEvent e){
        Project sel = tableView.getSelectionModel().getSelectedItem();
        if (sel==null){ alert("Select a project"); return; }
        fillForm(sel);
        addPane.setVisible(true);
        viewDetailsPane.setVisible(false);
    }

    @FXML void addClientPick(MouseEvent e){
        clients.setAll(clientService.findAll()); // তোমার ClientService-এ findAll আছে
        clientPickerPane.setVisible(true);
        managerPickerPane.setVisible(false);
    }

    @FXML void addManagerPick(MouseEvent e){
        employees.setAll(employeeService.listAll());
        managerPickerPane.setVisible(true);
        clientPickerPane.setVisible(false);
    }

    @FXML void searchEvent(KeyEvent e){
        String q = searchField.getText()==null? "" : searchField.getText().trim();
        if (q.isEmpty()) projects.setAll(projectService.listAll());
        else projects.setAll(projectService.search(q));
    }

    @FXML void backFromViewEvent(MouseEvent e){
        viewDetailsPane.setVisible(false);
    }

    // left nav (opt.)
    @FXML void HomeEvent(ActionEvent e)     { HelloApplication.changeScene("admindashboard"); }
    @FXML void clientEvent(ActionEvent e)   { HelloApplication.changeScene("clientManagement"); }
    @FXML void employeeEvent(ActionEvent e) { HelloApplication.changeScene("employeemanagement"); }
    @FXML void projectEvent(ActionEvent e)  { HelloApplication.changeScene("projectManagement"); }
    @FXML void reportEvent(ActionEvent e)   { HelloApplication.changeScene("reportManagement"); }
    @FXML void settingEvent(ActionEvent e)  { HelloApplication.changeScene("adminSetting"); }
    @FXML void logOutEvent(ActionEvent e)   { HelloApplication.changeScene("login"); }

    // helpers
    private static boolean isBlank(String s){ return s==null || s.trim().isEmpty(); }
    private static String valueOf(ComboBox<String> box){
        return box.getSelectionModel().getSelectedItem()==null? "" : box.getSelectionModel().getSelectedItem();
    }
    private static void alert(String m){ new Alert(Alert.AlertType.ERROR, m, ButtonType.OK).showAndWait(); }
    private static void info(String m){ new Alert(Alert.AlertType.INFORMATION, m, ButtonType.OK).showAndWait(); }
    private static boolean confirm(String m){
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, m, ButtonType.OK, ButtonType.CANCEL);
        return a.showAndWait().orElse(ButtonType.CANCEL)==ButtonType.OK;
    }
}
