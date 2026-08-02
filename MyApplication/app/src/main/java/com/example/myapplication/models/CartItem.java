package com.example.myapplication.models;

public class CartItem {
    private String name;
    private String options;
    private String price;
    private int quantity;
    private int imageResId;

    public CartItem(String name, String options, String price, int quantity, int imageResId) {
        this.name = name;
        this.options = options;
        this.price = price;
        this.quantity = quantity;
        this.imageResId = imageResId;
    }

    public String getName() { return name; }
    public String getOptions() { return options; }
    public String getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public int getImageResId() { return imageResId; }
}