package com.example.myapplication.models;

public class OrderModel {
    private int orderId;
    private String date;
    private String price;
    private String name;
    private String address;

    public OrderModel(int orderId, String date, String price, String name, String address) {
        this.orderId = orderId;
        this.date = date;
        this.price = price;
        this.name = name;
        this.address = address;
    }

    public int getOrderId() { return orderId; }
    public String getDate() { return date; }
    public String getPrice() { return price; }
    public String getName() { return name; }
    public String getAddress() { return address; }
}