package com.example.tokogamekeren;

public class CartItem {
    public int cartId;
    public int gameId;
    public String title;
    public int price;
    public int qty;
    public String imageUrl; // BARU

    // Constructor lama untuk kompatibilitas
    public CartItem(int cartId, int gameId, String title, int price, int qty) {
        this.cartId = cartId;
        this.gameId = gameId;
        this.title = title;
        this.price = price;
        this.qty = qty;
        this.imageUrl = "";
    }

    // Constructor baru dengan imageUrl
    public CartItem(int cartId, int gameId, String title, int price, int qty, String imageUrl) {
        this.cartId = cartId;
        this.gameId = gameId;
        this.title = title;
        this.price = price;
        this.qty = qty;
        this.imageUrl = imageUrl;
    }
}