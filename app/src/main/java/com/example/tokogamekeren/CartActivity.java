package com.example.tokogamekeren;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CartActivity extends AppCompatActivity implements CartAdapter.OnCartAction {
    private DatabaseHelper db;
    private RecyclerView rvCart;
    private CartAdapter adapter;
    private List<CartItem> items = new ArrayList<>();
    private int userId;
    private Button btnCheckout, btnBack;
    private TextView tvTotal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        // Hide action bar - BARIS YANG DITAMBAHKAN
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        initializeViews();
        setupRecyclerView();
        setupClickListeners();
        loadCart();
    }

    private void initializeViews() {
        db = new DatabaseHelper(this);
        rvCart = findViewById(R.id.rvCart);
        btnCheckout = findViewById(R.id.btnCheckout);
        btnBack = findViewById(R.id.btnBack);
        tvTotal = findViewById(R.id.tvCartTotal);
        userId = getIntent().getIntExtra("userId", -1);
    }

    private void setupRecyclerView() {
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        rvCart.setLayoutManager(layoutManager);

        adapter = new CartAdapter(this, items, this);
        rvCart.setAdapter(adapter);
    }

    private void setupClickListeners() {
        btnCheckout.setOnClickListener(v -> checkout());

        btnBack.setOnClickListener(v -> {
            finish(); // Kembali ke UserActivity
        });
    }

    private void checkout() {
        if (items.isEmpty()) {
            Toast.makeText(this, "Keranjang kosong", Toast.LENGTH_SHORT).show();
            return;
        }

        int total = 0;
        for (CartItem item : items) {
            total += item.price * item.qty;
        }

        String date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
        boolean success = db.createOrder(userId, total, date);

        if (success) {
            db.clearCart(userId);
            Toast.makeText(this, "Checkout sukses. Total: Rp " + total, Toast.LENGTH_LONG).show();
            loadCart();
        } else {
            Toast.makeText(this, "Checkout gagal", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadCart() {
        items.clear();
        try (Cursor cursor = db.getCartByUser(userId)) {
            int total = 0;
            while (cursor.moveToNext()) {
                int cartId = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.CART_ID));
                int qty = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.CART_QTY));
                int gameId = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.GAME_ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.TITLE));
                int price = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.PRICE));
                String imageUrl = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.IMAGE_URL));

                CartItem item = new CartItem(cartId, gameId, title, price, qty, imageUrl);
                items.add(item);
                total += price * qty;
            }
            adapter.notifyDataSetChanged();
            tvTotal.setText("Total: Rp " + total);
        } catch (Exception e) {
            Toast.makeText(this, "Error loading cart: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRemove(CartItem item) {
        db.deleteCartItem(item.cartId);
        loadCart();
    }

    @Override
    public void onQtyChange(CartItem item, int newQty) {
        db.updateCartQty(item.cartId, newQty);
        loadCart();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (db != null) {
            db.close();
        }
    }
}