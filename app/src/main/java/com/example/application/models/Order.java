package com.example.application.models;

public class Order {
    private int id;
    private int userId;
    private String date;
    private double totalAmount;
    private String status;
    private String address;
    private String paymentMethod;

    public Order() {}

    public Order(int id, int userId, String date, double totalAmount, String status, String address, String paymentMethod) {
        this.id = id;
        this.userId = userId;
        this.date = date;
        this.totalAmount = totalAmount;
        this.status = status;
        this.address = address;
        this.paymentMethod = paymentMethod;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getDate() {
        return date;
    }

    public void setStringDate(String date) {
        this.date = date;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
}
