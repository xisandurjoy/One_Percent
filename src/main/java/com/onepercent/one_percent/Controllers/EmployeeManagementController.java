package com.onepercent.one_percent.Controllers;

import com.onepercent.one_percent.HelloApplication;
import com.onepercent.one_percent.models.Employee;
import com.onepercent.one_percent.services.EmployeeService;
import com.onepercent.one_percent.services.ActivityService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.stage.FileChooser;

import java.io.File;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class EmployeeManagementController {

    /* ---------- FXML: Add pane ---------- */
    @FXML private TextField adIdField;
    @FXML private DatePicker addDatePicker;
    @FXML private TextField addDeptField;
    @FXML private TextField addDesignationField;
    @FXML private TextField addEmailField;
    @FXML private ImageView addImage;
    @FXML private TextField addNameField;
    @FXML private AnchorPane addPane;
    @FXML private TextField addPhoneField;
    @FXML private TextField addSalaryField;
    @FXML private TextField addStatusField;
    @FXML private Button addUploadPhoto;

    /* ---------- FXML: Table & top widgets ---------- */
    @FXML private TableColumn<Employee,Integer> idColoum;
    @FXML private TableColumn<Employee,String>  nameColoum;
    @FXML private TableColumn<Employee,String>  emailColoum;
    @FXML private TableColumn<Employee,String>  phoneColoum;
    @FXML private TableColumn<Employee,String>  deptColoum;
    @FXML private TableColumn<Employee,String>  employeeStatusColoum;
    @FXML private TableColumn<Employee,Double>  salaryColoum;
    @FXML private TableView<Employee>          employeeTableView;

    @FXML private ComboBox<String> filterBox;
    @FXML private TextField        searchField;

    /* ---------- FXML: Summary counters ---------- */
    @FXML private Label totalEmployeeLabel;
    @FXML private Label totalActiveEmployeeLabel;
    @FXML private Label totalSuspendEmployeeLabel;

    /* ---------- FXML: View Details pane ---------- */
    @FXML private AnchorPane viewDetailsPane;
    @FXML private Label viewNamePane;
    @FXML private Label viewEmailPane;
    @FXML private Label viewPhonePane;
    @FXML private Label viewDeptPane;
    @FXML private Label viewDesignationPane;
    @FXML private Label viewSalaryFieldPane;
    @FXML private Label viewJoinningDatePane;
    @FXML private Label viewStatusFieldPane;
    @FXML private ImageView viewImage;
    @FXML private Label renectActivityLabel; // (টাইপো 그대로 রেখেছি)

    /* ---------- Services & State ---------- */
    private final EmployeeService service   = new EmployeeService();
    private final ActivityService activity  = new ActivityService();
    private final ObservableList<Employee> data = FXCollections.observableArrayList();

    private Integer editingId = null;     // null = ADD mode, not null = EDIT
    private String  pickedImagePath = null;

    /* ======================== INIT ======================== */
    @FXML
    private void initialize() {
        // Table columns
        idColoum.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColoum.setCellValueFactory(new PropertyValueFactory<>("name"));
        emailColoum.setCellValueFactory(new PropertyValueFactory<>("email"));
        phoneColoum.setCellValueFactory(new PropertyValueFactory<>("phone"));
        deptColoum.setCellValueFactory(new PropertyValueFactory<>("dept"));
        employeeStatusColoum.setCellValueFactory(new PropertyValueFactory<>("status"));
        salaryColoum.setCellValueFactory(new PropertyValueFactory<>("salary"));

        employeeTableView.setItems(data);

        // Row select -> details pane
        employeeTableView.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            if (sel != null) showDetails(sel);
        });

        // UI defaults
        addPane.setVisible(false);
        viewDetailsPane.setVisible(false);

        // Filter
        filterBox.setItems(FXCollections.observableArrayList("All","Active","Suspended"));
        filterBox.getSelectionModel().select("All");
        filterBox.valueProperty().addListener((o,ov,nv) -> applyFilter());

        reloadTable();
    }

    /* ===================== UI HELPERS ===================== */
    private void reloadTable() {
        List<Employee> list = service.listAll();
        data.setAll(list);
        updateCounters();
    }

    private void updateCounters() {
        totalEmployeeLabel.setText(String.valueOf(service.total()));
        totalActiveEmployeeLabel.setText(String.valueOf(service.totalActive()));
        totalSuspendEmployeeLabel.setText(String.valueOf(service.totalSuspended()));
    }

    private static String nv(String s){ return s==null? "" : s; }
    private static void setImg(ImageView iv, String path, double w, double h){
        if (path!=null && !path.isBlank()) {
            File f = new File(path);
            if (f.exists()) {
                iv.setPreserveRatio(true);
                if (w>0) iv.setFitWidth(w);
                if (h>0) iv.setFitHeight(h);
                iv.setImage(new Image(f.toURI().toString(), true));
                return;
            }
        }
        iv.setImage(null);
    }

    private void alert(String title, String msg, Alert.AlertType type) {
        Alert a = new Alert(type);
        a.setTitle(title);
        a.setHeaderText(title);
        a.setContentText(msg);
        a.showAndWait();
    }
    private void alertInfo(String m){ alert("Info", m, Alert.AlertType.INFORMATION); }
    private void alertWarn(String m){ alert("Warning", m, Alert.AlertType.WARNING); }
    private void alertErr (String m){ alert("Error", m, Alert.AlertType.ERROR); }

    /* =================== VIEW DETAILS ===================== */
    private void showDetails(Employee e) {
        viewNamePane.setText("NAME : "+nv(e.getName()));
        viewEmailPane.setText("EMAIL : "+nv(e.getEmail()));
        viewPhonePane.setText("PHONE : "+nv(e.getPhone()));
        viewDeptPane.setText("DEPARTMENT : "+nv(e.getDept()));
        viewDesignationPane.setText("DESIGNATION : "+nv(e.getDesignation()));
        viewSalaryFieldPane.setText("SALARY : "+String.format("%.2f", e.getSalary()));
        viewJoinningDatePane.setText("JOINNING DATE : "+e.getJoinDate()==null? "-" : e.getJoinDate().toString());
        viewStatusFieldPane.setText("STATUS : "+nv(e.getStatus()));
        setImg(viewImage, e.getImagePath(), 180, 180);

        viewDetailsPane.setVisible(true);
        addPane.setVisible(false);

        refreshRecent(e.getId());
    }

    private void refreshRecent(int empId){
        var lines = activity.recentForEmployee(empId, 8);
        renectActivityLabel.setText(lines.isEmpty() ? "No recent activity." : String.join("\n", lines));
    }

    private void clearAddForm() {
        adIdField.setText("");
        addNameField.clear();
        addEmailField.clear();
        addPhoneField.clear();
        addDeptField.clear();
        addDesignationField.clear();
        addSalaryField.clear();
        addStatusField.setText("Active");
        addDatePicker.setValue(null);
        pickedImagePath = null;
        addImage.setImage(null);
    }

    /* =================== EVENTS: ADD/EDIT ================= */
    // “+ Add” বোতাম
    @FXML
    void showAddAnchorEvent(ActionEvent event) {
        editingId = null;              // ADD mode
        clearAddForm();
        viewDetailsPane.setVisible(false);
        addPane.setVisible(true);
    }

    // View pane → Edit
    @FXML
    void editEventGo(ActionEvent event) {
        Employee sel = employeeTableView.getSelectionModel().getSelectedItem();
        if (sel == null) { alertWarn("Select a row first"); return; }
        fillFormFrom(sel);
    }

    private void fillFormFrom(Employee e) {
        editingId = e.getId(); // EDIT mode
        adIdField.setText(String.valueOf(e.getId()));
        addNameField.setText(nv(e.getName()));
        addEmailField.setText(nv(e.getEmail()));
        addPhoneField.setText(nv(e.getPhone()));
        addDeptField.setText(nv(e.getDept()));
        addDesignationField.setText(nv(e.getDesignation()));
        addSalaryField.setText(String.valueOf(e.getSalary()));
        addDatePicker.setValue(e.getJoinDate());
        addStatusField.setText(nv(e.getStatus()));
        pickedImagePath = e.getImagePath();
        setImg(addImage, pickedImagePath, 180, 180);

        addPane.setVisible(true);
        viewDetailsPane.setVisible(false);
    }

    // Upload photo
    @FXML
    void addUploadPhoto(ActionEvent e) {
        try {
            FileChooser fc = new FileChooser();
            fc.setTitle("Choose employee photo");
            fc.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Images", "*.png","*.jpg","*.jpeg","*.gif")
            );
            File chosen = fc.showOpenDialog(addPane.getScene().getWindow());
            if (chosen == null) return;

            // app storage এ কপি করি (user.home/.onepercent/uploads)
            File store = new File(System.getProperty("user.home"), ".onepercent/uploads");
            if (!store.exists()) store.mkdirs();

            String name = chosen.getName();
            String ext  = "";
            int dot = name.lastIndexOf('.');
            if (dot>=0) ext = name.substring(dot);
            String unique = "emp_" + System.currentTimeMillis() + ext;

            File dest = new File(store, unique);
            try (var in = new java.io.FileInputStream(chosen);
                 var out = new java.io.FileOutputStream(dest)) {
                in.transferTo(out);
            }

            pickedImagePath = dest.getAbsolutePath();
            setImg(addImage, pickedImagePath, 180, 180);

        } catch (Exception ex) {
            alertErr("Image upload failed:\n" + ex.getMessage());
            ex.printStackTrace();
        }
    }

    // Save (Add/Update)
    @FXML
    void addSaveEvent(ActionEvent event) {
        String name  = nv(addNameField.getText()).trim();
        String email = nv(addEmailField.getText()).trim().toLowerCase();

        if (name.isBlank())  { alertWarn("Name is required"); return; }
        if (email.isBlank()) { alertWarn("Email is required"); return; }

        boolean isUpdate = (editingId != null);
        if (!isUpdate && service.emailExists(email)) {
            alertErr("Email already exists.");
            return;
        }

        double salary = 0;
        String s = nv(addSalaryField.getText());
        if (!s.isBlank()) {
            try { salary = Double.parseDouble(s); }
            catch (NumberFormatException ex) { alertWarn("Salary must be numeric"); return; }
        }

        LocalDate jd = addDatePicker.getValue();

        Employee e = new Employee();
        if (isUpdate) e.setId(editingId);
        e.setName(name);
        e.setEmail(email);
        e.setPhone(nv(addPhoneField.getText()));
        e.setDept(nv(addDeptField.getText()));
        e.setDesignation(nv(addDesignationField.getText()));
        e.setSalary(salary);
        e.setJoinDate(jd);
        e.setStatus(nv(addStatusField.getText()).isBlank()? "Active" : addStatusField.getText().trim());
        e.setImagePath(pickedImagePath);

        try {
            boolean ok;
            if (isUpdate) {
                ok = service.update(e);
                if (ok) activity.add("EMPLOYEE", e.getId(), "UPDATE", "Updated: " + e.getName());
            } else {
                // যদি তোমার EmployeeService-এ insertReturnId থাকে তাহলে ওটা ইউজ করো:
                // int newId = service.insertReturnId(e);
                // ok = newId > 0; if (ok) activity.add("EMPLOYEE", newId, "CREATE","Created: "+e.getName());
                ok = service.insert(e);
                if (ok) {
                    // নতুন id জানার সহজ উপায়: listAll DESC ধরে 0 index (নিরাপদ করার জন্য চাইলে শেষ ইনসার্টেড আইডি বের করো)
                    int newId = service.listAll().isEmpty()? 0 : service.listAll().get(0).getId();
                    activity.add("EMPLOYEE", newId, "CREATE", "Created: " + e.getName());
                }
            }

            if (ok) {
                alertInfo("Saved");
                addPane.setVisible(false);
                editingId = null;
                reloadTable();

                // যদি view pane খোলা থাকে/সিলেকশন থাকে, recent refresh
                Employee sel = employeeTableView.getSelectionModel().getSelectedItem();
                if (sel != null) refreshRecent(sel.getId());
            } else {
                alertErr("Save failed (no rows affected)");
            }
        } catch (Exception ex) {
            alertErr("Save failed:\n" + ex.getMessage());
            ex.printStackTrace();
        }
    }

    @FXML
    void addCancelEvent(ActionEvent event) {
        addPane.setVisible(false);
        editingId = null;
    }

    /* ================== VIEW / DELETE ===================== */
    @FXML
    void backFromViewEvent(MouseEvent event) {
        viewDetailsPane.setVisible(false);
        employeeTableView.getSelectionModel().clearSelection();
    }

    @FXML
    void employeeDeleteEvent(ActionEvent event) {
        Employee sel = employeeTableView.getSelectionModel().getSelectedItem();
        if (sel == null) { alertWarn("Select a row first"); return; }

        Alert a = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete " + sel.getName() + "?", ButtonType.OK, ButtonType.CANCEL);
        a.setHeaderText("Confirm Delete");
        a.showAndWait();

        if (a.getResult() == ButtonType.OK) {
            try {
                if (service.delete(sel.getId())) {
                    activity.add("EMPLOYEE", sel.getId(), "DELETE", "Deleted: " + sel.getName());
                    alertInfo("Deleted");
                    viewDetailsPane.setVisible(false);
                    reloadTable();
                } else alertErr("Delete failed");
            } catch (Exception ex) {
                alertErr("Delete failed:\n" + ex.getMessage());
            }
        }
    }

    /* ================= SEARCH / FILTER ==================== */
    @FXML
    void searchEvent(KeyEvent event) {
        String q = nv(searchField.getText());
        if (q.isBlank()) data.setAll(service.listAll());
        else             data.setAll(service.search(q));
        applyFilter();   // filter+search একসাথে
    }

    private void applyFilter() {
        String f = filterBox.getValue();
        if (f == null || Objects.equals(f, "All")) {
            // আগেই data-set হয়েছে
        } else {
            data.setAll(data.stream().filter(e -> f.equalsIgnoreCase(e.getStatus())).toList());
        }
        updateCounters();
    }

    /* ============= SIDE MENU (placeholders) ============== */
    @FXML void HomeEvent(ActionEvent e)     { HelloApplication.changeScene("admindashboard"); }
    @FXML void clientEvent(ActionEvent e)   { HelloApplication.changeScene("clientManagement"); }
    @FXML void employeeEvent(ActionEvent e) { HelloApplication.changeScene("employeemanagement"); }
    @FXML void projectEvent(ActionEvent e)  { HelloApplication.changeScene("projectManagement"); }
    @FXML void reportEvent(ActionEvent e)   { HelloApplication.changeScene("reportManagement"); }
    @FXML void settingEvent(ActionEvent e)  { HelloApplication.changeScene("adminSetting"); }
    @FXML void logOutEvent(ActionEvent e)   { HelloApplication.changeScene("login"); }

    /* ====== Legacy aliases to avoid FXML handler errors ==== */
    @FXML void deleteEvent(ActionEvent e) { employeeDeleteEvent(e); }
    @FXML void employeeEditEvent(ActionEvent e) { editEventGo(e); }
    }
