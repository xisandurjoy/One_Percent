//src/main/java/com/onepercent/one_percent/Controllers/EmployeeTaskController.java
        package com.onepercent.one_percent.Controllers;

import com.onepercent.one_percent.HelloApplication;
import com.onepercent.one_percent.models.EmployeeBooking;
import com.onepercent.one_percent.models.EmployeeBookingFilter;
import com.onepercent.one_percent.services.EmployeeBookingService;
import com.onepercent.one_percent.session.Session; // নিচে দিলাম
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class EmployeeTaskController {

    @FXML private TableView<EmployeeBooking> bookingsTable;
    @FXML private Button btnCancel, btnEdit, btnNewBooking, btnNext, btnPrev, btnRefresh;
    @FXML private ComboBox<String> cmbResource, cmbStatus, cmbType;
    @FXML private TableColumn<EmployeeBooking, Integer> colId;
    @FXML private TableColumn<EmployeeBooking, String> colType, colResource, colStatus;
    @FXML private TableColumn<EmployeeBooking, LocalDate> colDate;
    @FXML private TableColumn<EmployeeBooking, String> colTime;
    @FXML private AnchorPane detailsPane;
    @FXML private DatePicker dpFrom, dpTo;
    @FXML private Label employeeNameLabel, headerStatusLabel, lblPage, lblRows;
    @FXML private AnchorPane navigation, taskPane;
    @FXML private ListView<String> recentActivityList;
    @FXML private Label strip1;
    @FXML private TextField txtSearch;
    @FXML private Label viewDate, viewId, viewResource, viewStatus, viewTime, viewType;
    @FXML private TextArea viewPurpose;

    private final EmployeeBookingService bookingService = new EmployeeBookingService();
    private final EmployeeBookingFilter filter = new EmployeeBookingFilter();
    private int totalRows = 0;

    @FXML
    public void initialize(){
        // Session থেকে বর্তমান কর্মীর তথ্য
        employeeNameLabel.setText(Session.currentEmployeeName());
        filter.employeeId = Session.currentEmployeeId();
        filter.page = 1;
        filter.pageSize = 15;

        // টেবিল কলাম বাইন্ডিং
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colResource.setCellValueFactory(new PropertyValueFactory<>("resource"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colTime.setCellValueFactory(cell -> {
            var b = cell.getValue();
            LocalTime f = b.getTimeFrom(), t = b.getTimeTo();
            String s = (f==null? "" : f.toString()) + (t==null? "" : " - " + t.toString());
            return new SimpleObjectProperty<>(s);
        });

        // সিলেকশন লিসেনার
        bookingsTable.getSelectionModel().selectedItemProperty().addListener((obs, old, cur) -> {
            if (cur!=null) showDetails(cur); else hideDetails();
        });

        // ফিল্টার ড্রপডাউন ডেটা
        cmbType.setItems(FXCollections.observableArrayList(bookingService.distinctTypes(filter.employeeId)));
        cmbStatus.setItems(FXCollections.observableArrayList(bookingService.distinctStatuses(filter.employeeId)));
        cmbResource.setItems(FXCollections.observableArrayList(bookingService.distinctResources(filter.employeeId)));

        // ডিফল্ট ডেটা লোড
        reload();
    }

    /* --------- navigation (simple scene switch) --------- */
    @FXML void goDashboard(ActionEvent e){ HelloApplication.changeScene("employeedashboard.fxml"); }
    @FXML void goMyTasks(ActionEvent e){ /* already here */ }
    @FXML void goTimesheet(ActionEvent e){ HelloApplication.changeScene("employeeTimesheet.fxml"); }
    @FXML void goLeaves(ActionEvent e){ HelloApplication.changeScene("employeeLeaves.fxml"); }
    @FXML void goProjects(ActionEvent e){ HelloApplication.changeScene("employeeProjects.fxml"); }
    @FXML void goNotices(ActionEvent e){ HelloApplication.changeScene("employeeNotices.fxml"); }
    @FXML void goProfile(ActionEvent e){ HelloApplication.changeScene("employeeProfile.fxml"); }
    @FXML void goSettings(ActionEvent e){ HelloApplication.changeScene("employeeSettings.fxml"); }
    @FXML void logOutEvent(ActionEvent e){ HelloApplication.changeScene("login.fxml"); }

    /* --------- header actions --------- */
    @FXML
    void newTaskEvent(ActionEvent e){
        headerStatusLabel.setText("New booking creation not implemented (stub).");
        // চাইলে এখানে ডায়ালগ খুলে insert() কল করতে পারো।
    }

    @FXML
    void openAllNoticesEvent(ActionEvent e){
        // Refresh হিসেবে ব্যবহার করছি
        reload();
    }

    @FXML
    void openKanbanEvent(ActionEvent e){
        // details close
        hideDetails();
    }

    @FXML
    void quickSearchEvent(ActionEvent e){
        filter.search = nullIfBlank(txtSearch.getText());
        filter.page = 1;
        reload();
    }

    /* --------- filter state helpers --------- */
    private void collectFilters(){
        filter.type = nullIfBlank(cmbType.getSelectionModel().getSelectedItem());
        filter.status = nullIfBlank(cmbStatus.getSelectionModel().getSelectedItem());
        filter.resource = nullIfBlank(cmbResource.getSelectionModel().getSelectedItem());
        filter.from = dpFrom.getValue();
        filter.to = dpTo.getValue();
    }

    private static String nullIfBlank(String s){ return (s==null || s.isBlank())? null : s.trim(); }

    /* --------- paging --------- */
    @FXML
    void onNextPage(ActionEvent e){
        int pages = Math.max(1, (int)Math.ceil((double)totalRows / filter.pageSize));
        if (filter.page < pages){ filter.page++; reloadPage(); }
    }

    @FXML
    void onPrevPage(ActionEvent e){
        if (filter.page > 1){ filter.page--; reloadPage(); }
    }

    /* --------- cancel/edit --------- */
    @FXML
    void onCancelBooking(ActionEvent e){
        var cur = bookingsTable.getSelectionModel().getSelectedItem();
        if (cur==null){ headerStatusLabel.setText("Select a booking to cancel."); return; }
        boolean ok = bookingService.cancel(cur.getId(), filter.employeeId);
        headerStatusLabel.setText(ok? "Booking cancelled." : "Cancel failed.");
        reloadPage();
    }

    @FXML
    void onEditBooking(ActionEvent e){
        var cur = bookingsTable.getSelectionModel().getSelectedItem();
        if (cur==null){ headerStatusLabel.setText("Select a booking to edit."); return; }
        // এখানে UI ডায়ালগ খুলে তথ্য এডিট করে bookingService.update(cur) কল করতে পারো।
        headerStatusLabel.setText("Edit dialog not implemented (stub).");
    }

    /* --------- core reload --------- */
    @FXML
    void onRefresh(ActionEvent e){ reload(); }

    private void reload(){
        collectFilters();
        totalRows = bookingService.count(filter);
        List<EmployeeBooking> data = bookingService.list(filter);
        bookingsTable.setItems(FXCollections.observableArrayList(data));
        lblRows.setText("Rows: " + totalRows);
        int pages = Math.max(1, (int)Math.ceil((double)totalRows / filter.pageSize));
        lblPage.setText("Page " + filter.page + "/" + pages);
        strip1.setText("Last refresh OK • " + data.size() + " loaded.");
        if (data.isEmpty()) hideDetails();
    }

    private void reloadPage(){
        List<EmployeeBooking> data = bookingService.list(filter);
        bookingsTable.setItems(FXCollections.observableArrayList(data));
        int pages = Math.max(1, (int)Math.ceil((double)totalRows / filter.pageSize));
        lblPage.setText("Page " + filter.page + "/" + pages);
        strip1.setText("Page changed • " + data.size() + " loaded.");
        if (data.isEmpty()) hideDetails();
    }

    /* --------- details drawer --------- */
    private void showDetails(EmployeeBooking b){
        viewId.setText(String.valueOf(b.getId()));
        viewType.setText(nullToDash(b.getType()));
        viewResource.setText(nullToDash(b.getResource()));
        viewDate.setText(b.getDate()==null? "-" : b.getDate().toString());
        String time = (b.getTimeFrom()==null? "" : b.getTimeFrom().toString())
                + (b.getTimeTo()==null? "" : " - "+b.getTimeTo());
        viewTime.setText(time.isBlank()? "-" : time);
        viewStatus.setText(nullToDash(b.getStatus()));
        viewPurpose.setText(nullToDash(b.getPurpose()));
        recentActivityList.setItems(FXCollections.observableArrayList(
                bookingService.recentActivities(b.getId(), 20)
        ));
        detailsPane.setVisible(true);
    }

    private void hideDetails(){
        detailsPane.setVisible(false);
        bookingsTable.getSelectionModel().clearSelection();
    }

    private static String nullToDash(String s){ return (s==null || s.isBlank())? "-" : s; }
}
