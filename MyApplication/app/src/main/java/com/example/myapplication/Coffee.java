package com.example.myapplication;

public class Coffee {
    private String name;
    private String description;
    private double price;
    private int imageResId;
    private String id;

    public Coffee(String name, String description, double price, int imageResId) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.imageResId = imageResId;
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public double getPrice() { return price; }
    public int getImageResId() { return imageResId; }
    public String getId() {return id;}
    public void setId(String id){ this.id = id;}
}