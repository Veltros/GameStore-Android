package com.example.tokogamekeren;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class UserActivity extends AppCompatActivity implements OnItemAction {
    private DatabaseHelper db;
    private RecyclerView rvGames;
    private GameAdapter adapter;
    private List<Game> games = new ArrayList<>();
    private int userId;
    private Button btnCart, btnLogout;
    private TextView tvWelcome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user);

        // Hide action bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        initializeViews();
        setupRecyclerView();
        setupClickListeners();
        loadGames();
    }

    private void initializeViews() {
        db = new DatabaseHelper(this);
        rvGames = findViewById(R.id.rvGamesUser);
        btnCart = findViewById(R.id.btnUserCart);
        btnLogout = findViewById(R.id.btnUserLogout);
        tvWelcome = findViewById(R.id.tvUserWelcome);

        userId = getIntent().getIntExtra("userId", -1);

        // Set welcome message
        String username = getUsername(userId);
        tvWelcome.setText("Welcome, " + username);
    }

    private void setupRecyclerView() {
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        rvGames.setLayoutManager(layoutManager);

        adapter = new GameAdapter(this, games, this, false);
        rvGames.setAdapter(adapter);
    }

    private void setupClickListeners() {
        btnCart.setOnClickListener(v -> {
            Intent intent = new Intent(UserActivity.this, CartActivity.class);
            intent.putExtra("userId", userId);
            startActivity(intent);
        });

        btnLogout.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Logout")
                    .setMessage("Yakin ingin logout?")
                    .setPositiveButton("Ya", (dialog, which) -> {
                        Intent intent = new Intent(UserActivity.this, LoginActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                        finish();
                    })
                    .setNegativeButton("Tidak", null)
                    .show();
        });
    }

    private void loadGames() {
        games.clear();
        try (Cursor cursor = db.getAllGames()) {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.GAME_ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.TITLE));
                int price = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.PRICE));
                String description = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.DESCRIPTION));
                String imageUrl = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.IMAGE_URL));

                games.add(new Game(id, title, price, description, imageUrl));
            }
            adapter.notifyDataSetChanged();
        } catch (Exception e) {
            Toast.makeText(this, "Error loading games", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    private String getUsername(int userId) {
        try (Cursor cursor = db.getUserById(userId)) {
            if (cursor.moveToFirst()) {
                return cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.USERNAME));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "User";
    }

    @Override
    public void onAddToCart(Game game) {
        boolean success = db.addToCart(userId, game.getId(), 1);
        if (success) {
            Toast.makeText(this, game.getTitle() + " added to cart", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Failed to add to cart", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onEdit(Game game) {
        // Tidak digunakan untuk user
    }

    @Override
    public void onDelete(Game game) {
        // Tidak digunakan untuk user
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (db != null) {
            db.close();
        }
    }
}