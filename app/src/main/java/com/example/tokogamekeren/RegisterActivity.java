package com.example.tokogamekeren;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {
    private DatabaseHelper db;
    private EditText etRegUser, etRegPass;
    private Button btnRegister, btnToLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        initializeViews();
        setupClickListeners();
    }

    private void initializeViews() {
        db = new DatabaseHelper(this);
        etRegUser = findViewById(R.id.etRegUser);
        etRegPass = findViewById(R.id.etRegPass);
        btnRegister = findViewById(R.id.btnRegister);
        btnToLogin = findViewById(R.id.btnToLogin);
    }

    private void setupClickListeners() {
        btnRegister.setOnClickListener(v -> registerUser());

        btnToLogin.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void registerUser() {
        String username = etRegUser.getText().toString().trim();
        String password = etRegPass.getText().toString().trim();

        // Validasi input
        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Isi username dan password", Toast.LENGTH_SHORT).show();
            return;
        }

        if (username.length() < 3) {
            Toast.makeText(this, "Username minimal 3 karakter", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 3) {
            Toast.makeText(this, "Password minimal 3 karakter", Toast.LENGTH_SHORT).show();
            return;
        }

        // Cek apakah username sudah ada
        if (db.isUsernameExists(username)) {
            Toast.makeText(this, "Username sudah digunakan", Toast.LENGTH_SHORT).show();
            return;
        }

        // Tambah user baru
        boolean success = db.addUser(username, password);
        if (success) {
            Toast.makeText(this, "Registrasi berhasil! Silakan login", Toast.LENGTH_SHORT).show();

            // Kembali ke login
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Registrasi gagal", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (db != null) {
            db.close();
        }
    }
}