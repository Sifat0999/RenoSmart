package com.renosmart.model;

public class Customer {
    private int customerId;
    private int contractorId;
    private String customerName;
    private String phone;
    private String email;
    private String address;

    public Customer(int customerId, int contractorId, String customerName, String phone, String email, String address) {
        this.customerId = customerId;
        this.contractorId = contractorId;
        this.customerName = customerName;
        this.phone = phone;
        this.email = email;
        this.address = address;
    }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public int getContractorId() { return contractorId; }
    public void setContractorId(int contractorId) { this.contractorId = contractorId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    @Override
    public String toString() {
        return customerName + (phone != null && !phone.isBlank() ? " (" + phone + ")" : "");
    }
}