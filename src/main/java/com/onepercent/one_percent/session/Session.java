package com.onepercent.one_percent.session;

import com.onepercent.one_percent.models.Employee;

public final class Session {

    private static int employeeId = 0;
    private static String employeeName = "Employee";
    private static Employee currentEmployee;

    private Session() {}

    // ---------- Basic ----------
    public static void setCurrentEmployee(int id, String name) {
        employeeId = id;
        employeeName = (name == null || name.isBlank()) ? "Employee" : name;
    }

    public static int currentEmployeeId() {
        return employeeId;
    }

    public static String currentEmployeeName() {
        return employeeName;
    }

    public static void clear() {
        employeeId = 0;
        employeeName = "Employee";
        currentEmployee = null;
    }

    // ---------- Extended ----------
    public static void currentEmployee(Employee e) {
        currentEmployee = e;
        if (e != null) setCurrentEmployee(e.getId(), e.getName());
    }

    public static Employee currentEmployee() {
        return currentEmployee;
    }
}