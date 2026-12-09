package com.renosmart.model;

public class Homeowner extends User {
    public Homeowner(int userId, String fullName, String email, String passwordHash) {
        super(userId, fullName, email, passwordHash, "HOMEOWNER");
    }

    @Override
    public String getDashboardTitle() {
        return "RenoSmart - Homeowner Projects (" + getFullName() + ")";
    }
}