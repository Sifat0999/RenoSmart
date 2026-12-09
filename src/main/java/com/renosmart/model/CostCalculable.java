package com.renosmart.model;

public interface CostCalculable {
    double calculateNetArea();
    double calculateMaterialQuantity();
    double calculateMaterialCost();
    double calculateLabourCost();
    double calculateTotalCost();
}