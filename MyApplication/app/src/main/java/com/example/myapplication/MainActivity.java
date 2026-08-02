package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.imageview.ShapeableImageView;

import com.example.myapplication.database.AppRepository;
import com.example.myapplication.database.DatabaseHelper;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.Calendar;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private TextView tvGreeting, tvUserName, tvLoyaltyStatus;
    private RecyclerView rvCoffeeList;
    private AppRepository repository;

    // Biến lưu trữ ID của người dùng đang sử dụng app
    private int currentUserId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        repository = new AppRepository(this);
        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);

        // ==========================================
        // 1. KHỞI TẠO & LƯU CURRENT USER KHI CÀI APP LẦN ĐẦU
        // ==========================================
        boolean isFirstRun = prefs.getBoolean("isFirstRun", true);

        if (isFirstRun) {
            DatabaseHelper dbHelper = new DatabaseHelper(this);
            dbHelper.seedInitialData(); // Tạo User "Anderson" (Mặc định ID sẽ là 1 vì có AUTOINCREMENT)

            SharedPreferences.Editor editor = prefs.edit();
            editor.putBoolean("isFirstRun", false);
            editor.putInt("currentUserId", 1); // Đăng nhập ngầm định cho Anderson
            editor.apply();
        }

        // ==========================================
        // 2. LẤY ID NGƯỜI DÙNG HIỆN TẠI (CURRENT USER)
        // ==========================================
        // Lấy ID ra. Nếu không tìm thấy, trả về -1 (chưa đăng nhập)
        currentUserId = prefs.getInt("currentUserId", -1);

        if (currentUserId == -1) {
            // Xử lý nếu chưa đăng nhập (Ví dụ: Chuyển sang màn hình LoginActivity)
            // startActivity(new Intent(this, LoginActivity.class));
            // finish();
            // return;
        }

        // ==========================================
        // 3. ÁNH XẠ VIEW & THIẾT LẬP GIAO DIỆN
        // ==========================================
        tvGreeting = findViewById(R.id.tvGreeting);
        tvUserName = findViewById(R.id.tvUserName);
        tvLoyaltyStatus = findViewById(R.id.tvLoyaltyStatus);
        rvCoffeeList = findViewById(R.id.rvCoffeeList);
        ImageButton btnCart = findViewById(R.id.btnCart);

        ShapeableImageView ivAvatar = findViewById(R.id.ivAvatar);
        ivAvatar.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, ProfileActivity.class));
        });

        setupGreeting();

        // DÙNG CURRENT_USER_ID VÀO CÁC HÀM DATABASE:
        // Lấy tên User
        String userName = repository.getUserName(currentUserId);
        tvUserName.setText(userName);

        // Lấy số Tem
        int[] userRewards = repository.getUserRewardsStatus(currentUserId);
        tvLoyaltyStatus.setText(userRewards[0] + " / 8");

        btnCart.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, CartActivity.class)));
        loadCoffeeList();
        setupBottomNav();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Cập nhật lại số tem mỗi khi quay lại trang chủ
        if (currentUserId != -1) {
            int[] userRewards = repository.getUserRewardsStatus(currentUserId);
            tvLoyaltyStatus.setText(userRewards[0] + " / 8");
        }
    }

    private void setupGreeting() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (hour < 12) tvGreeting.setText("Good morning");
        else if (hour < 18) tvGreeting.setText("Good afternoon");
        else tvGreeting.setText("Good evening");
    }

    private void loadCoffeeList() {
        List<Coffee> list = repository.getAllProducts();
        CoffeeAdapter adapter = new CoffeeAdapter(list, coffee -> {
            Intent intent = new Intent(MainActivity.this, DetailsActivity.class);
            intent.putExtra("PRODUCT_ID", coffee.getId());
            startActivity(intent);
        });
        rvCoffeeList.setAdapter(adapter);
    }

    private void setupBottomNav() {
        BottomNavigationView bottomNav = findViewById(R.id.bottom_nav);
        if (bottomNav != null) {
            bottomNav.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.nav_rewards) {
                    startActivity(new Intent(MainActivity.this, RewardsActivity.class));
                    return true;
                } else if (id == R.id.nav_orders) {
                    startActivity(new Intent(MainActivity.this, MyOrdersActivity.class));
                    return true;
                }
                return false;
            });
        }
    }

    private float x1, x2, y1, y2;
    static final int MIN_DISTANCE = 150; // Độ dài vuốt tối thiểu

    @Override
    public boolean dispatchTouchEvent(android.view.MotionEvent event) {
        switch (event.getAction()) {
            case android.view.MotionEvent.ACTION_DOWN:
                x1 = event.getX();
                y1 = event.getY();
                break;
            case android.view.MotionEvent.ACTION_UP:
                x2 = event.getX();
                y2 = event.getY();
                float deltaX = x2 - x1;
                float deltaY = y2 - y1;

                // Chỉ xử lý vuốt ngang, bỏ qua vuốt dọc để không lỗi cuộn menu
                if (Math.abs(deltaX) > Math.abs(deltaY) && Math.abs(deltaX) > MIN_DISTANCE) {
                    if (x1 > x2) {
                        // Ngón tay vuốt sang TRÁI (<--) -> Kéo trang Present (Rewards) ra
                        android.content.Intent intent = new android.content.Intent(MainActivity.this, RewardsActivity.class);
                        intent.setFlags(android.content.Intent.FLAG_ACTIVITY_REORDER_TO_FRONT); // Chống kẹt bộ nhớ
                        startActivity(intent);
                        overridePendingTransition(0, 0); // Chuyển cảnh tức thì không bị chớp đen
                    }
                    // Đang ở Home (trang đầu tiên) nên vuốt phải sẽ không làm gì cả
                }
                break;
        }
        return super.dispatchTouchEvent(event);
    }
}