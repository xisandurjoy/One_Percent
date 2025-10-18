package com.onepercent.one_percent.utility;

import com.onepercent.one_percent.models.Employee;
import com.onepercent.one_percent.models.User;

public final class Session {
    public static int getEmployeeId() {
        return employeeId;
    }

    public static void setEmployeeId(int employeeId) {
        Session.employeeId = employeeId;
    }

    public static String getEmployeeName() {
        return employeeName;
    }

    public static void setEmployeeName(String employeeName) {
        Session.employeeName = employeeName;
    }

    private static User currentUser;
    private static Employee currentEmployee;

    private static int employeeId = 0;
    private static String employeeName = "Employee";

    private Session() {}

    /* ================== USER ================== */
    public static void setCurrentUser(User u) {
        currentUser = u;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static boolean isAdmin() {
        return currentUser != null &&
                "ADMIN".equalsIgnoreCase(currentUser.getUserType());
    }

    public static boolean isEmployee() {
        return currentUser != null &&
                "EMPLOYEE".equalsIgnoreCase(currentUser.getUserType());
    }

    public static boolean isClient() {
        return currentUser != null &&
                "CLIENT".equalsIgnoreCase(currentUser.getUserType());
    }

    /* ================== EMPLOYEE ================== */
    public static void setCurrentEmployee(int id, String name) {
        employeeId = id;
        employeeName = (name == null || name.isBlank()) ? "Employee" : name;
    }

    public static int getCurrentEmployeeId() {
        return employeeId;
    }

    public static String getCurrentEmployeeName() {
        return employeeName;
    }

    public static void setCurrentEmployee(Employee e) {
        currentEmployee = e;
        if (e != null) setCurrentEmployee(e.getId(), e.getName());
    }

    public static Employee getCurrentEmployee() {
        return currentEmployee;
    }

    /* ================== COMMON ================== */
    public static void clear() {
        currentUser = null;
        currentEmployee = null;
        employeeId = 0;
        employeeName = "Employee";
    }
}