package com.example.myapplication.models;

public class RedeemItem {
    private String name;
    private String validity;
    private int pointsRequired;
    private int imageRes;

    public RedeemItem(String name, String validity, int pointsRequired, int imageRes) {
        this.name = name;
        this.validity = validity;
        this.pointsRequired = pointsRequired;
        this.imageRes = imageRes;
    }

    public String getName() { return name; }
    public String getValidity() { return validity; }
    public int getPointsRequired() { return pointsRequired; }
    public int getImageRes() { return imageRes; }
}