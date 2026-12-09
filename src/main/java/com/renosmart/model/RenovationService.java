package com.renosmart.model;

public abstract class RenovationService implements CostCalculable {
    protected int serviceId;
    protected String serviceName;
    protected Room room;
    protected Material material;
    protected double labourRatePerSqm;

    public RenovationService(int serviceId, String serviceName, Room room, Material material, double labourRatePerSqm) {
        this.serviceId = serviceId;
        this.serviceName = serviceName;
        this.room = room;
        this.material = material;
        this.labourRatePerSqm = labourRatePerSqm;
    }

    @Override
    public double calculateMaterialCost() {
        return calculateMaterialQuantity() * material.getUnitPrice();
    }

    @Override
    public double calculateLabourCost() {
        return calculateNetArea() * labourRatePerSqm;
    }

    @Override
    public double calculateTotalCost() {
        return calculateMaterialCost() + calculateLabourCost();
    }

    // Allows RecommendationService to swap materials polymorphically
    public abstract RenovationService withMaterial(Material alternativeMaterial);
    public abstract String getQuantityUnit();
    public abstract int getLayersOrCoats();

    public int getServiceId() { return serviceId; }
    public String getServiceName() { return serviceName; }
    public Room getRoom() { return room; }
    public Material getMaterial() { return material; }
    public double getLabourRatePerSqm() { return labourRatePerSqm; }
}