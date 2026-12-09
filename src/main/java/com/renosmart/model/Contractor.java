package com.renosmart.model;

public class Contractor extends User {
    public Contractor(int userId, String fullName, String email, String passwordHash) {
        super(userId, fullName, email, passwordHash, "CONTRACTOR");
    }

    @Override
    public String getDashboardTitle() {
        return "RenoSmart - Contractor Dashboard (" + getFullName() + ")";
    }
}