package com.example.Scripts;

public class SharkTooth {

    private static int nextId = 1;
    private int id;
    public String picture;
    public double size;
    public String location;
    public String date;
    public String type;
    public boolean isFavorite;

    public SharkTooth(String picture, double size, String location, String date, String type, boolean isFavorite) {
        this.id = nextId++;
        this.picture = picture;
        this.size = size;
        this.location = location;
        this.date = date;
        this.type = type;
        this.isFavorite = isFavorite;
    }

    public int getId() {
        return this.id;
    }

    public String printSharkTooth() {
       return "Size (mm): " + size +
       "Location found: " + location +
       "Data found: " + date +
       "Tooth type: ";
    }



}