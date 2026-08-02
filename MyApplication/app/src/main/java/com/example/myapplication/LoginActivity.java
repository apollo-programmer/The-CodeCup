package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.example.myapplication.database.AppRepository;
import com.example.myapplication.database.DatabaseHelper;

public class LoginActivity extends AppCompatActivity {

    private AppRepository repository;
    private EditText etEmail, etPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        boolean isDarkMode = prefs.getBoolean("isDarkMode", false);
        if (isDarkMode) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

        DatabaseHelper dbHelper = new DatabaseHelper(this);
        dbHelper.seedInitialData();
        // ========================================================

        // Kiểm tra xem user đã đăng nhập trước đó chưa, nếu rồi thì chuyển thẳng vào MainActivity

        if (prefs.getInt("currentUserId", -1) != -1) {
            startActivity(new Intent(LoginActivity.this, MainActivity.class));
            finish();
            return;
        }


        if (prefs.getInt("currentUserId", -1) != -1) {
            startActivity(new Intent(LoginActivity.this, MainActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_login);

        repository = new AppRepository(this);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        Button btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show();
                return;
            }

            // Gọi Database kiểm tra
            int userId = repository.checkUserLogin(email, password);

            if (userId != -1) {
                // Thành công: Lưu ID vào két sắt (SharedPreferences)
                SharedPreferences.Editor editor = prefs.edit();
                editor.putInt("currentUserId", userId);
                editor.apply();

                Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show();

                // Chuyển sang màn hình chính
                startActivity(new Intent(LoginActivity.this, MainActivity.class));
                finish(); // Đóng màn hình Login
            } else {
                // Thất bại
                Toast.makeText(this, "Invalid email or password", Toast.LENGTH_SHORT).show();
            }
        });
    }
}