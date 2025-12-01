package com.example.tokogamekeren;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;

public class GameDetailActivity extends AppCompatActivity {
    private DatabaseHelper db;
    private Game game;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        setContentView(R.layout.activity_game_detail);

        initializeViews();
        loadGameDetails();
        setupClickListeners();
    }

    private void initializeViews() {
        db = new DatabaseHelper(this);

        // Get data dari intent
        Intent intent = getIntent();
        int gameId = intent.getIntExtra("gameId", -1);
        userId = intent.getIntExtra("userId", -1);

        // Get game dari database
        game = getGameById(gameId);
    }

    private void loadGameDetails() {
        if (game == null) {
            Toast.makeText(this, "Game tidak ditemukan", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        ImageView ivGameImage = findViewById(R.id.ivDetailGameImage);
        TextView tvTitle = findViewById(R.id.tvDetailTitle);
        TextView tvPrice = findViewById(R.id.tvDetailPrice);
        TextView tvDescription = findViewById(R.id.tvDetailDescription);

        // Set data game
        tvTitle.setText(game.getTitle());
        tvPrice.setText("Rp " + game.getPrice());
        tvDescription.setText(game.getDescription());

        // Load gambar
        if (game.getImageUrl() != null && !game.getImageUrl().isEmpty()) {
            Glide.with(this)
                    .load(game.getImageUrl())
                    .placeholder(R.drawable.ic_game_placeholder)
                    .error(R.drawable.ic_error_image)
                    .into(ivGameImage);
        } else {
            ivGameImage.setImageResource(R.drawable.ic_game_placeholder);
        }
    }

    private void setupClickListeners() {
        Button btnBack = findViewById(R.id.btnDetailBack);

        btnBack.setOnClickListener(v -> {
            finish();
        });
    }

    private Game getGameById(int gameId) {
        try (var cursor = db.getGameById(gameId)) {
            if (cursor.moveToFirst()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.GAME_ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.TITLE));
                int price = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.PRICE));
                String description = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.DESCRIPTION));
                String imageUrl = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.IMAGE_URL));

                return new Game(id, title, price, description, imageUrl);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (db != null) {
            db.close();
        }
    }
}