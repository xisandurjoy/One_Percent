package com.onepercent.one_percent.models;

import java.time.LocalDate;

public class Employee {
    private int id;
    private String name;
    private String email;
    private String phone;
    private String dept;
    private String designation;
    private double salary;
    private LocalDate joinDate;
    private String status;
    private String imagePath;

    public Employee() {}

    public Employee(int id, String name, String email, String phone, String dept,
                    String designation, double salary, LocalDate joinDate,
                    String status, String imagePath) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.dept = dept;
        this.designation = designation;
        this.salary = salary;
        this.joinDate = joinDate;
        this.status = status;
        this.imagePath = imagePath;
    }

    // Getters / Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getDept() { return dept; }
    public void setDept(String dept) { this.dept = dept; }

    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }

    public double getSalary() { return salary; }
    public void setSalary(double salary) { this.salary = salary; }

    public LocalDate getJoinDate() { return joinDate; }
    public void setJoinDate(LocalDate joinDate) { this.joinDate = joinDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    @Override
    public String toString() {
        return name + " (" + dept + ")";
    }
}
