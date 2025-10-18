package com.onepercent.one_percent.models;

import java.time.LocalDate;

public class EmployeeBookingFilter {
    public Integer employeeId;
    public String type;       // nullable
    public String status;     // nullable
    public String resource;   // nullable
    public LocalDate from;    // nullable
    public LocalDate to;      // nullable
    public String search;     // nullable
    public int page = 1;
    public int pageSize = 20;
}