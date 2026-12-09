package com.renosmart.model;

public class PaintingService extends RenovationService {
    private final int numberOfCoats;

    public PaintingService(int serviceId, Room room, Material material, double labourRatePerSqm, int numberOfCoats) {
        super(serviceId, "Wall Painting", room, material, labourRatePerSqm);
        this.numberOfCoats = Math.max(1, numberOfCoats);
    }

    @Override
    public double calculateNetArea() {
        double net = room.getGrossWallArea() - room.getDoorAreaSqm() - room.getWindowAreaSqm();
        return Math.max(0.0, net);
    }

    @Override
    public double calculateMaterialQuantity() {
        if (material.getCoverageRate() <= 0) {
            throw new IllegalArgumentException("Paint coverage rate must be greater than 0.");
        }
        double rawLitres = (calculateNetArea() * numberOfCoats) / material.getCoverageRate();
        return Math.ceil(rawLitres); // Whole litres rounded up
    }

    @Override
    public RenovationService withMaterial(Material alternativeMaterial) {
        return new PaintingService(serviceId, room, alternativeMaterial, labourRatePerSqm, numberOfCoats);
    }

    @Override
    public String getQuantityUnit() {
        return "L";
    }

    @Override
    public int getLayersOrCoats() {
        return numberOfCoats;
    }
}