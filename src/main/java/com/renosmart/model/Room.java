package com.renosmart.model;

public class Room {
    private int roomId;
    private int projectId;
    private String roomName;
    private double lengthM;
    private double widthM;
    private double heightM;
    private double doorAreaSqm;
    private double windowAreaSqm;

    public Room(int roomId, int projectId, String roomName, double lengthM, double widthM, double heightM,
                double doorAreaSqm, double windowAreaSqm) {
        this.roomId = roomId;
        this.projectId = projectId;
        this.roomName = roomName;
        this.lengthM = lengthM;
        this.widthM = widthM;
        this.heightM = heightM;
        this.doorAreaSqm = doorAreaSqm;
        this.windowAreaSqm = windowAreaSqm;
    }

    public double getGrossWallArea() {
        return 2.0 * (lengthM + widthM) * heightM;
    }

    public double getFloorArea() {
        return lengthM * widthM;
    }

    public int getRoomId() { return roomId; }
    public void setRoomId(int roomId) { this.roomId = roomId; }

    public int getProjectId() { return projectId; }
    public void setProjectId(int projectId) { this.projectId = projectId; }

    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }

    public double getLengthM() { return lengthM; }
    public void setLengthM(double lengthM) { this.lengthM = lengthM; }

    public double getWidthM() { return widthM; }
    public void setWidthM(double widthM) { this.widthM = widthM; }

    public double getHeightM() { return heightM; }
    public void setHeightM(double heightM) { this.heightM = heightM; }

    public double getDoorAreaSqm() { return doorAreaSqm; }
    public void setDoorAreaSqm(double doorAreaSqm) { this.doorAreaSqm = doorAreaSqm; }

    public double getWindowAreaSqm() { return windowAreaSqm; }
    public void setWindowAreaSqm(double windowAreaSqm) { this.windowAreaSqm = windowAreaSqm; }
}