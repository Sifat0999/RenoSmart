package com.renosmart.model;

public class TilingService extends RenovationService {
    public TilingService(int serviceId, Room room, Material material, double labourRatePerSqm) {
        super(serviceId, "Floor Tiling", room, material, labourRatePerSqm);
    }

    @Override
    public double calculateNetArea() {
        return Math.max(0.0, room.getFloorArea());
    }

    @Override
    public double calculateMaterialQuantity() {
        if (material.getTileAreaSqm() <= 0) {
            throw new IllegalArgumentException("Tile area must be greater than 0.");
        }
        double baseTiles = calculateNetArea() / material.getTileAreaSqm();
        double withWastage = baseTiles * (1.0 + (material.getWastagePercent() / 100.0));
        return Math.ceil(withWastage); // Whole tiles rounded up
    }

    @Override
    public RenovationService withMaterial(Material alternativeMaterial) {
        return new TilingService(serviceId, room, alternativeMaterial, labourRatePerSqm);
    }

    @Override
    public String getQuantityUnit() {
        return "tiles";
    }

    @Override
    public int getLayersOrCoats() {
        return 1;
    }
}