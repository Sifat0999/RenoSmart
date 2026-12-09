package com.renosmart.model;

public class Material {
    private int materialId;
    private String category; // "WALL_PAINT" or "FLOOR_TILE"
    private String materialName;
    private double unitPrice;
    private double coverageRate;   // m2 per litre (paint)
    private double tileAreaSqm;    // m2 per tile (tiling)
    private double wastagePercent; // e.g., 10.0 for 10%

    public Material(int materialId, String category, String materialName, double unitPrice,
                    double coverageRate, double tileAreaSqm, double wastagePercent) {
        this.materialId = materialId;
        this.category = category;
        this.materialName = materialName;
        this.unitPrice = unitPrice;
        this.coverageRate = coverageRate;
        this.tileAreaSqm = tileAreaSqm;
        this.wastagePercent = wastagePercent;
    }

    public int getMaterialId() { return materialId; }
    public void setMaterialId(int materialId) { this.materialId = materialId; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getMaterialName() { return materialName; }
    public void setMaterialName(String materialName) { this.materialName = materialName; }

    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }

    public double getCoverageRate() { return coverageRate; }
    public void setCoverageRate(double coverageRate) { this.coverageRate = coverageRate; }

    public double getTileAreaSqm() { return tileAreaSqm; }
    public void setTileAreaSqm(double tileAreaSqm) { this.tileAreaSqm = tileAreaSqm; }

    public double getWastagePercent() { return wastagePercent; }
    public void setWastagePercent(double wastagePercent) { this.wastagePercent = wastagePercent; }

    @Override
    public String toString() {
        return materialName + " (RM " + String.format("%.2f", unitPrice) + ")";
    }
}