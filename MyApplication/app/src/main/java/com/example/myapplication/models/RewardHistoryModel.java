package com.example.myapplication.models;

public class RewardHistoryModel {
    private String name;
    private String date;
    private String points;

    public RewardHistoryModel(String name, String date, String points) {
        this.name = name;
        this.date = date;
        this.points = points;
    }

    public String getName() { return name; }
    public String getDate() { return date; }
    public String getPoints() { return points; }
}