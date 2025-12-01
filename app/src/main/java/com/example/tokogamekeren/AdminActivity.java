package com.example.tokogamekeren;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class AdminActivity extends AppCompatActivity implements OnItemAction {
    private DatabaseHelper db;
    private RecyclerView rvGames;
    private GameAdapter adapter;
    private List<Game> games = new ArrayList<>();
    private Button btnAddGame, btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        // Hide action bar - BARIS YANG DITAMBAHKAN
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
        rvGames = findViewById(R.id.rvGamesAdmin);
        btnAddGame = findViewById(R.id.btnAddGame);
        btnLogout = findViewById(R.id.btnAdminLogout);
    }

    private void setupRecyclerView() {
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        rvGames.setLayoutManager(layoutManager);

        adapter = new GameAdapter(this, games, this, true);
        rvGames.setAdapter(adapter);
    }

    private void setupClickListeners() {
        btnAddGame.setOnClickListener(v -> showAddEditDialog(null));

        btnLogout.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Logout")
                    .setMessage("Yakin ingin logout?")
                    .setPositiveButton("Ya", (dialog, which) -> {
                        Intent intent = new Intent(AdminActivity.this, LoginActivity.class);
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

    private void showAddEditDialog(Game game) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = LayoutInflater.from(this);
        View dialogView = inflater.inflate(R.layout.dialog_add_edit_game, null);

        EditText etTitle = dialogView.findViewById(R.id.etGameTitle);
        EditText etPrice = dialogView.findViewById(R.id.etGamePrice);
        EditText etDesc = dialogView.findViewById(R.id.etGameDesc);
        EditText etImageUrl = dialogView.findViewById(R.id.etImageUrl);

        if (game != null) {
            etTitle.setText(game.getTitle());
            etPrice.setText(String.valueOf(game.getPrice()));
            etDesc.setText(game.getDescription());
            etImageUrl.setText(game.getImageUrl());
            builder.setTitle("Edit Game");
        } else {
            builder.setTitle("Tambah Game");
        }

        builder.setView(dialogView);
        builder.setPositiveButton("Simpan", (dialog, which) -> {
            String title = etTitle.getText().toString().trim();
            String priceStr = etPrice.getText().toString().trim();
            String description = etDesc.getText().toString().trim();
            String imageUrl = etImageUrl.getText().toString().trim();

            if (title.isEmpty() || priceStr.isEmpty()) {
                Toast.makeText(this, "Isi title & price", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                int price = Integer.parseInt(priceStr);
                boolean success;

                if (game == null) {
                    success = db.addGame(title, price, description, imageUrl);
                } else {
                    success = db.updateGame(game.getId(), title, price, description, imageUrl);
                }

                if (success) {
                    Toast.makeText(this, "Sukses", Toast.LENGTH_SHORT).show();
                    loadGames();
                } else {
                    Toast.makeText(this, "Gagal", Toast.LENGTH_SHORT).show();
                }
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Harga harus angka", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Batal", null);
        builder.show();
    }

    @Override
    public void onEdit(Game game) {
        showAddEditDialog(game);
    }

    @Override
    public void onDelete(Game game) {
        new AlertDialog.Builder(this)
                .setTitle("Hapus Game")
                .setMessage("Yakin hapus " + game.getTitle() + "?")
                .setPositiveButton("Ya", (dialog, which) -> {
                    if (db.deleteGame(game.getId())) {
                        Toast.makeText(this, "Terhapus", Toast.LENGTH_SHORT).show();
                        loadGames();
                    } else {
                        Toast.makeText(this, "Gagal menghapus", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Tidak", null)
                .show();
    }

    @Override
    public void onAddToCart(Game game) {
        // Tidak digunakan untuk admin
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (db != null) {
            db.close();
        }
    }
}