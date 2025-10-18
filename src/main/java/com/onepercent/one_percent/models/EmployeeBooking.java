package com.onepercent.one_percent.models;

import java.time.LocalDate;
import java.time.LocalTime;

public class EmployeeBooking {
    private int id;
    private int employeeId;        // যার বুকিং
    private String type;           // Meeting / Equipment / Room / Vehicle ...
    private String resource;       // e.g., "Meeting Room A"
    private LocalDate date;
    private LocalTime timeFrom;    // start time
    private LocalTime timeTo;      // end time
    private String status;         // Pending / Approved / Rejected / Cancelled
    private String purpose;        // short notes

    // getters & setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int employeeId) { this.employeeId = employeeId; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getResource() { return resource; }
    public void setResource(String resource) { this.resource = resource; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public LocalTime getTimeFrom() { return timeFrom; }
    public void setTimeFrom(LocalTime timeFrom) { this.timeFrom = timeFrom; }
    public LocalTime getTimeTo() { return timeTo; }
    public void setTimeTo(LocalTime timeTo) { this.timeTo = timeTo; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }
}