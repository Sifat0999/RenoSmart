package com.renosmart.model;

import java.sql.Timestamp;

public class Quotation {
    private int quoteId;
    private String quoteCode;
    private int projectId;
    private String projectName;
    private String customerName;
    private double totalMaterialCost;
    private double totalLabourCost;
    private double grandTotal;
    private Timestamp createdAt;

    public Quotation(int quoteId, String quoteCode, int projectId, String projectName, String customerName,
                     double totalMaterialCost, double totalLabourCost, double grandTotal, Timestamp createdAt) {
        this.quoteId = quoteId;
        this.quoteCode = quoteCode;
        this.projectId = projectId;
        this.projectName = projectName;
        this.customerName = customerName;
        this.totalMaterialCost = totalMaterialCost;
        this.totalLabourCost = totalLabourCost;
        this.grandTotal = grandTotal;
        this.createdAt = createdAt;
    }

    public int getQuoteId() { return quoteId; }
    public String getQuoteCode() { return quoteCode; }
    public int getProjectId() { return projectId; }
    public String getProjectName() { return projectName; }
    public String getCustomerName() { return customerName; }
    public double getTotalMaterialCost() { return totalMaterialCost; }
    public double getTotalLabourCost() { return totalLabourCost; }
    public double getGrandTotal() { return grandTotal; }
    public Timestamp getCreatedAt() { return createdAt; }
}