package com.onepercent.one_percent.models;

/** Simple in-memory session holder for the logged-in employee */
public final class Session {
    private static int employeeId = 0;
    private static String employeeName = "Employee";

    private Session(){}

    public static int getEmployeeId() { return employeeId; }
    public static void setEmployeeId(int id) { employeeId = id; }

    public static String getEmployeeName() { return employeeName; }
    public static void setEmployeeName(String name) { employeeName = name; }
}
