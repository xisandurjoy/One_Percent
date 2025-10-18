package com.onepercent.one_percent.models;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Task {
    private int id;
    private String title;
    private int projectId;
    private String projectName;
    private int assigneeEmployeeId;
    private String status; // Todo, In Progress, Done
    private LocalDate dueDate;
    private LocalDateTime completedAt;

    // getters/setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public int getProjectId() { return projectId; }
    public void setProjectId(int projectId) { this.projectId = projectId; }

    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }

    public int getAssigneeEmployeeId() { return assigneeEmployeeId; }
    public void setAssigneeEmployeeId(int assigneeEmployeeId) { this.assigneeEmployeeId = assigneeEmployeeId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
}