package com.example.tokogamekeren;

public class Game {
    private int id;
    private String title;
    private int price;
    private String description;
    private String imageUrl;

    // Constructor dengan 5 parameter
    public Game(int id, String title, int price, String description, String imageUrl) {
        this.id = id;
        this.title = title;
        this.price = price;
        this.description = description;
        this.imageUrl = imageUrl;
    }

    // Getter methods
    public int getId() { return id; }
    public String getTitle() { return title; }
    public int getPrice() { return price; }
    public String getDescription() { return description; }
    public String getImageUrl() { return imageUrl; }
}