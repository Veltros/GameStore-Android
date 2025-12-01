package com.example.tokogamekeren;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "tokogame.db";
    private static final int DB_VERSION = 2; // UPDATE VERSION

    // users
    public static final String TABLE_USER = "users";
    public static final String USER_ID = "id";
    public static final String USERNAME = "username";
    public static final String PASSWORD = "password";
    public static final String ROLE = "role";

    // games
    public static final String TABLE_GAME = "games";
    public static final String GAME_ID = "id";
    public static final String TITLE = "title";
    public static final String PRICE = "price";
    public static final String DESCRIPTION = "description";
    public static final String IMAGE_URL = "image_url"; // BARU

    // cart
    public static final String TABLE_CART = "cart";
    public static final String CART_ID = "id";
    public static final String CART_USER_ID = "user_id";
    public static final String CART_GAME_ID = "game_id";
    public static final String CART_QTY = "qty";

    // orders
    public static final String TABLE_ORDER = "orders";
    public static final String ORDER_ID = "id";
    public static final String ORDER_USER_ID = "user_id";
    public static final String ORDER_TOTAL = "total";
    public static final String ORDER_DATE = "date";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_USER = "CREATE TABLE " + TABLE_USER + " (" +
                USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                USERNAME + " TEXT UNIQUE, " +
                PASSWORD + " TEXT, " +
                ROLE + " TEXT)";
        db.execSQL(CREATE_USER);

        String CREATE_GAME = "CREATE TABLE " + TABLE_GAME + " (" +
                GAME_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                TITLE + " TEXT, " +
                PRICE + " INTEGER, " +
                DESCRIPTION + " TEXT, " +
                IMAGE_URL + " TEXT)"; // BARU
        db.execSQL(CREATE_GAME);

        String CREATE_CART = "CREATE TABLE " + TABLE_CART + " (" +
                CART_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                CART_USER_ID + " INTEGER, " +
                CART_GAME_ID + " INTEGER, " +
                CART_QTY + " INTEGER)";
        db.execSQL(CREATE_CART);

        String CREATE_ORDER = "CREATE TABLE " + TABLE_ORDER + " (" +
                ORDER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                ORDER_USER_ID + " INTEGER, " +
                ORDER_TOTAL + " INTEGER, " +
                ORDER_DATE + " TEXT)";
        db.execSQL(CREATE_ORDER);

        // default admin
        ContentValues cv = new ContentValues();
        cv.put(USERNAME, "admin");
        cv.put(PASSWORD, "admin123");
        cv.put(ROLE, "admin");
        db.insert(TABLE_USER, null, cv);

        // sample games
        cv = new ContentValues();
        cv.put(TITLE, "Space Adventure");
        cv.put(PRICE, 50000);
        cv.put(DESCRIPTION, "RPG sci-fi adventure");
        cv.put(IMAGE_URL, "https://via.placeholder.com/150/0000FF/808080?text=Space+Game");
        db.insert(TABLE_GAME, null, cv);

        cv = new ContentValues();
        cv.put(TITLE, "Racing Max");
        cv.put(PRICE, 75000);
        cv.put(DESCRIPTION, "High speed racing");
        cv.put(IMAGE_URL, "https://via.placeholder.com/150/FF0000/FFFFFF?text=Racing+Game");
        db.insert(TABLE_GAME, null, cv);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + TABLE_GAME + " ADD COLUMN " + IMAGE_URL + " TEXT");
        }
    }

    // --- USER ---
    public boolean addUser(String username, String password) {
        return registerUser(username, password);
    }

    public boolean isUsernameExists(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USER,
                new String[]{USER_ID},
                USERNAME + " = ?",
                new String[]{username},
                null, null, null);

        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public boolean registerUser(String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(USERNAME, username);
        cv.put(PASSWORD, password);
        cv.put(ROLE, "user");
        long r = db.insert(TABLE_USER, null, cv);
        return r != -1;
    }

    public Cursor loginUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_USER + " WHERE username=? AND password=?",
                new String[]{username, password});
    }

    public Cursor getUserById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_USER + " WHERE id=?", new String[]{String.valueOf(id)});
    }

    // --- GAMES ---
    public Cursor getAllGames() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_GAME + " ORDER BY id DESC", null);
    }

    public boolean addGame(String title, int price, String description, String imageUrl) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(TITLE, title);
        cv.put(PRICE, price);
        cv.put(DESCRIPTION, description);
        cv.put(IMAGE_URL, imageUrl);
        long r = db.insert(TABLE_GAME, null, cv);
        return r != -1;
    }

    public boolean addGame(String title, int price, String description) {
        return addGame(title, price, description, "");
    }

    public boolean updateGame(int id, String title, int price, String description, String imageUrl) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(TITLE, title);
        cv.put(PRICE, price);
        cv.put(DESCRIPTION, description);
        cv.put(IMAGE_URL, imageUrl);
        int r = db.update(TABLE_GAME, cv, GAME_ID + "=?", new String[]{String.valueOf(id)});
        return r > 0;
    }

    public boolean updateGame(int id, String title, int price, String description) {
        return updateGame(id, title, price, description, "");
    }

    public boolean deleteGame(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int r = db.delete(TABLE_GAME, GAME_ID + "=?", new String[]{String.valueOf(id)});
        return r > 0;
    }

    public Cursor getGameById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_GAME + " WHERE id=?", new String[]{String.valueOf(id)});
    }

    // --- CART ---
    public boolean addToCart(int userId, int gameId, int qty) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_CART + " WHERE " + CART_USER_ID + "=? AND " + CART_GAME_ID + "=?",
                new String[]{String.valueOf(userId), String.valueOf(gameId)});
        if (c.moveToFirst()) {
            int oldQty = c.getInt(c.getColumnIndexOrThrow(CART_QTY));
            ContentValues cv = new ContentValues();
            cv.put(CART_QTY, oldQty + qty);
            int r = db.update(TABLE_CART, cv, CART_USER_ID + "=? AND " + CART_GAME_ID + "=?",
                    new String[]{String.valueOf(userId), String.valueOf(gameId)});
            c.close();
            return r > 0;
        } else {
            ContentValues cv = new ContentValues();
            cv.put(CART_USER_ID, userId);
            cv.put(CART_GAME_ID, gameId);
            cv.put(CART_QTY, qty);
            long r = db.insert(TABLE_CART, null, cv);
            c.close();
            return r != -1;
        }
    }

    public Cursor getCartByUser(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT c." + CART_ID + ", c." + CART_QTY + ", g." + GAME_ID + ", g." + TITLE + ", g." + PRICE + ", g." + IMAGE_URL +
                " FROM " + TABLE_CART + " c JOIN " + TABLE_GAME + " g ON c." + CART_GAME_ID + "=g." + GAME_ID +
                " WHERE c." + CART_USER_ID + "=?", new String[]{String.valueOf(userId)});
    }

    public boolean updateCartQty(int cartId, int qty) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(CART_QTY, qty);
        int r = db.update(TABLE_CART, cv, CART_ID + "=?", new String[]{String.valueOf(cartId)});
        return r > 0;
    }

    public boolean deleteCartItem(int cartId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int r = db.delete(TABLE_CART, CART_ID + "=?", new String[]{String.valueOf(cartId)});
        return r > 0;
    }

    public boolean clearCart(int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int r = db.delete(TABLE_CART, CART_USER_ID + "=?", new String[]{String.valueOf(userId)});
        return r >= 0;
    }

    // --- ORDERS ---
    public boolean createOrder(int userId, int total, String date) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(ORDER_USER_ID, userId);
        cv.put(ORDER_TOTAL, total);
        cv.put(ORDER_DATE, date);
        long r = db.insert(TABLE_ORDER, null, cv);
        return r != -1;
    }

    public String getUserRole(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USER,
                new String[]{ROLE},
                USER_ID + " = ?",
                new String[]{String.valueOf(userId)},
                null, null, null);

        String role = "user";
        if (cursor.moveToFirst()) {
            role = cursor.getString(cursor.getColumnIndexOrThrow(ROLE));
        }
        cursor.close();
        return role;
    }
}