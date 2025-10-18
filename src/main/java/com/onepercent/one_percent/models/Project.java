package com.onepercent.one_percent.models;

import java.time.LocalDate;

public class Project {
    private int id;
    private String name;
    private int clientId;
    private int managerEmployeeId;
    private double budget;
    private String priority; // e.g. High/Medium/Low
    private String status;   // e.g. Planned/Ongoing/Completed/Hold
    private LocalDate startDate;
    private LocalDate dueDate;

    // Transient display fields (JOIN থেকে আসবে)
    private String clientName;
    private String clientCompany;
    private String managerName;
    private String managerDesignation;

    // getters/setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getClientId() { return clientId; }
    public void setClientId(int clientId) { this.clientId = clientId; }

    public int getManagerEmployeeId() { return managerEmployeeId; }
    public void setManagerEmployeeId(int managerEmployeeId) { this.managerEmployeeId = managerEmployeeId; }

    public double getBudget() { return budget; }
    public void setBudget(double budget) { this.budget = budget; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public String getClientName() { return clientName; }
    public void setClientName(String clientName) { this.clientName = clientName; }

    public String getClientCompany() { return clientCompany; }
    public void setClientCompany(String clientCompany) { this.clientCompany = clientCompany; }

    public String getManagerName() { return managerName; }
    public void setManagerName(String managerName) { this.managerName = managerName; }

    public String getManagerDesignation() { return managerDesignation; }
    public void setManagerDesignation(String managerDesignation) { this.managerDesignation = managerDesignation; }
}
