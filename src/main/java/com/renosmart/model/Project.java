package com.renosmart.model;

public class Project {
    private int projectId;
    private int userId;
    private Integer customerId;
    private String projectName;
    private double budget;
    private String status;

    public Project(int projectId, int userId, Integer customerId, String projectName, double budget, String status) {
        this.projectId = projectId;
        this.userId = userId;
        this.customerId = customerId;
        this.projectName = projectName;
        this.budget = budget;
        this.status = status;
    }

    public int getProjectId() { return projectId; }
    public void setProjectId(int projectId) { this.projectId = projectId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public Integer getCustomerId() { return customerId; }
    public void setCustomerId(Integer customerId) { this.customerId = customerId; }

    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }

    public double getBudget() { return budget; }
    public void setBudget(double budget) { this.budget = budget; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return projectName + " (Budget: RM " + String.format("%.2f", budget) + ")";
    }
}