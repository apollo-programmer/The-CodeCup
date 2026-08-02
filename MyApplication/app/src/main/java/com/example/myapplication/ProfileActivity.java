package com.example.myapplication;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatDelegate;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.database.AppRepository;
import com.example.myapplication.database.DatabaseHelper;
import com.example.myapplication.models.UserModel;

import java.util.Random;

public class ProfileActivity extends AppCompatActivity {

    private AppRepository repository;
    private int currentUserId = 1;

    private TextView tvName, tvPhone, tvEmail, tvAddress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        repository = new AppRepository(this);
        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        boolean isDarkMode = prefs.getBoolean("isDarkMode", false);
        if (isDarkMode) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }
        currentUserId = prefs.getInt("currentUserId", 1);

        tvName = findViewById(R.id.tvName);
        tvPhone = findViewById(R.id.tvPhone);
        tvEmail = findViewById(R.id.tvEmail);
        tvAddress = findViewById(R.id.tvAddress);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            // Hiển thị hộp thoại xác nhận trước khi đăng xuất
            new AlertDialog.Builder(this)
                    .setTitle("Log out")
                    .setMessage("Are you sure you want to log out?")
                    .setPositiveButton("Yes", (dialog, which) -> {

                        // 1. Xóa thông tin User hiện tại khỏi SharedPreferences
                        SharedPreferences.Editor editor = prefs.edit();
                        editor.putInt("currentUserId", -1); // Đặt lại thành -1 (chưa đăng nhập)
                        editor.apply();

                        // 2. Chuyển hướng về LoginActivity
                        android.content.Intent intent = new android.content.Intent(ProfileActivity.this, LoginActivity.class);

                        // Lệnh này cực kỳ quan trọng: Nó sẽ xóa toàn bộ các màn hình cũ (Home, Order...)
                        // Ngăn chặn việc người dùng bấm nút Back trên điện thoại để quay lại app khi đã log out
                        intent.setFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK | android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK);

                        startActivity(intent);
                        finish(); // Đóng hoàn toàn ProfileActivity
                    })
                    .setNegativeButton("No", null)
                    .show();
        });

        loadUserProfile();

        // Gắn sự kiện (Giữ nguyên như cũ)
        findViewById(R.id.btnEditName).setOnClickListener(v ->
                showEditDialog("Full name", DatabaseHelper.COLUMN_USER_NAME, tvName.getText().toString(), tvName));

        findViewById(R.id.btnEditPhone).setOnClickListener(v ->
                showEditDialog("Phone number", DatabaseHelper.COLUMN_USER_PHONE, tvPhone.getText().toString(), tvPhone));

        findViewById(R.id.btnEditEmail).setOnClickListener(v ->
                showEditDialog("Email", DatabaseHelper.COLUMN_USER_EMAIL, tvEmail.getText().toString(), tvEmail));

        findViewById(R.id.btnEditAddress).setOnClickListener(v ->
                showEditDialog("Address", DatabaseHelper.COLUMN_USER_ADDRESS, tvAddress.getText().toString(), tvAddress));
        android.widget.Switch switchTheme = findViewById(R.id.switchTheme);

        // Cập nhật trạng thái hiển thị của công tắc cho khớp với cài đặt
        switchTheme.setChecked(isDarkMode);

        // Lắng nghe sự kiện gạt công tắc
        switchTheme.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // Lưu lựa chọn vào SharedPreferences
            SharedPreferences.Editor editor = prefs.edit();
            editor.putBoolean("isDarkMode", isChecked);
            editor.apply();

            // Đổi Theme ngay lập tức
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        });
    }

    private void loadUserProfile() {
        UserModel user = repository.getUserProfile(currentUserId);
        if (user != null) {
            tvName.setText(user.getName());
            tvPhone.setText(user.getPhone());
            tvEmail.setText(user.getEmail());
            tvAddress.setText(user.getAddress());
        }
    }

    /**
     * BƯỚC 1: HỘP THOẠI NHẬP THÔNG TIN MỚI
     */
    private void showEditDialog(String title, String dbColumnName, String currentValue, TextView targetTextView) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Edit " + title);

        final EditText input = new EditText(this);
        input.setText(currentValue);
        input.setSelection(currentValue.length());
        builder.setView(input);

        // Nút Lưu thay vì lưu thẳng, sẽ gọi luồng OTP
        builder.setPositiveButton("Next", (dialog, which) -> {
            String newValue = input.getText().toString().trim();
            if (!newValue.isEmpty() && !newValue.equals(currentValue)) {

                // 1. Sinh mã OTP ngẫu nhiên 6 số
                String otpCode = generateOTP();

                // 2. Giả lập việc gửi email bằng cách hiện Toast cho Developer thấy mã để test
                Toast.makeText(this, "[SIMULATED EMAIL] Your OTP is: " + otpCode, Toast.LENGTH_LONG).show();

                // 3. Mở hộp thoại xác thực OTP
                showOTPVerificationDialog(title, dbColumnName, newValue, targetTextView, otpCode);

            } else {
                Toast.makeText(this, "Value is empty or unchanged!", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    /**
     * BƯỚC 2: HỘP THOẠI XÁC THỰC MÃ OTP
     */
    private void showOTPVerificationDialog(String title, String dbColumnName, String newValue, TextView targetTextView, String generatedOTP) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Verification Required");
        builder.setMessage("Please enter the 6-digit code sent to your email to update " + title + ".");

        final EditText inputOTP = new EditText(this);
        inputOTP.setInputType(InputType.TYPE_CLASS_NUMBER); // Chỉ cho nhập số
        inputOTP.setHint("Enter 6-digit OTP");
        builder.setView(inputOTP);

        builder.setPositiveButton("Verify & Save", (dialog, which) -> {
            String enteredOTP = inputOTP.getText().toString().trim();

            // KIỂM TRA MÃ OTP
            if (enteredOTP.equals(generatedOTP)) {
                // Nhập đúng -> Cập nhật Database
                boolean isSuccess = repository.updateUserField(currentUserId, dbColumnName, newValue);
                if (isSuccess) {
                    targetTextView.setText(newValue);
                    Toast.makeText(this, title + " updated successfully!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Failed to update Database", Toast.LENGTH_SHORT).show();
                }
            } else {
                // Nhập sai
                Toast.makeText(this, "Invalid OTP! Update failed.", Toast.LENGTH_LONG).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    /**
     * HÀM SINH MÃ OTP 6 CHỮ SỐ
     */
    private String generateOTP() {
        Random random = new Random();
        int otp = 100000 + random.nextInt(900000); // Sinh số ngẫu nhiên từ 100000 đến 999999
        return String.valueOf(otp);
    }
}