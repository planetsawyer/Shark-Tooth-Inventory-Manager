package com.example.Scripts;

/* Class that creates the shark tooth object. */
public class SharkTooth {

    private static int nextId = 1;
    private int id;
    public String picture;  // String representing image file.
    public double size;     // String representing tooth size (mm).
    public String location; // String representing location found.
    public String date;     // String representing date found.
    public String type;     // String representing the type of shark the tooth belonged to.
    public boolean isFavorite;  // String representing whether or not a tooth is marked as a favorite.

    public SharkTooth(String picture, double size, String location, String date, String type, boolean isFavorite) {
        this.id = nextId++; // assigns unique, incremental ids to objects.
        this.picture = picture;
        this.size = size;
        this.location = location;
        this.date = date;
        this.type = type;
        this.isFavorite = isFavorite;
    }

    // Accessor method for returning a tooth's id.
    public int getId() {
        return this.id;
    }

    // Prints shark teeth information, used for testing purposes.
    public void printSharkTooth() {
       System.out.println(
        "Size (mm): " + size +
        "\nLocation found: " + location +
        "\nData found: " + date +
        "\nTooth type: " + type +
        "\nIs Favorited: " + isFavorite);
    }



}