package com.example.tokogamekeren;

public interface OnItemAction {
    void onEdit(Game game);
    void onDelete(Game game);
    void onAddToCart(Game game);
}