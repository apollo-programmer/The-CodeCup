package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.database.AppRepository;
import com.example.myapplication.models.RewardHistoryModel; // Đảm bảo import đúng đường dẫn Model của bạn
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class RewardsActivity extends AppCompatActivity {

    private AppRepository repository;
    private int currentUserId = 1;
    private int currentStamps = 0; // Biến lưu số tem hiện tại để xử lý logic reset

    private TextView tvLoyaltyStatus, tvTotalPoints;
    private LinearLayout llStampsContainer;
    private MaterialCardView cardLoyalty;
    private RecyclerView rvHistoryRewards;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rewards);

        // Khởi tạo DB và lấy ID người dùng hiện tại
        repository = new AppRepository(this);
        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        currentUserId = prefs.getInt("currentUserId", 1);

        // Ánh xạ View
        tvLoyaltyStatus = findViewById(R.id.tvLoyaltyStatus);
        tvTotalPoints = findViewById(R.id.tvTotalPoints);
        llStampsContainer = findViewById(R.id.llStampsContainer);
        cardLoyalty = findViewById(R.id.cardLoyalty);
        rvHistoryRewards = findViewById(R.id.rvHistoryRewards);

        // Cài đặt RecyclerView cho lịch sử điểm thưởng
        rvHistoryRewards.setLayoutManager(new LinearLayoutManager(this));

        // Nút Redeem Drinks
        findViewById(R.id.btnRedeemDrinks).setOnClickListener(v ->
                startActivity(new Intent(RewardsActivity.this, RedeemActivity.class))
        );

        // YÊU CẦU: Loyalty Card Reset - Bấm vào thẻ để đổi/reset khi đủ 8 tem
        cardLoyalty.setOnClickListener(v -> {
            if (currentStamps >= 8) {
                repository.resetLoyaltyStamps(currentUserId);
                Toast.makeText(this, "Loyalty card redeemed & reset to 0!", Toast.LENGTH_SHORT).show();
                loadRewardData(); // Tải lại giao diện ngay lập tức
            } else {
                Toast.makeText(this, "You need 8 stamps to redeem!", Toast.LENGTH_SHORT).show();
            }
        });

        setupBottomNav();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Load lại dữ liệu mỗi khi quay lại trang này (đề phòng vừa mua hàng hoặc đổi điểm xong)
        loadRewardData();
    }

    private void loadRewardData() {
        // 1. Lấy dữ liệu Tem và Tổng Điểm từ Database
        int[] userRewards = repository.getUserRewardsStatus(currentUserId);
        currentStamps = userRewards[0];
        int points = userRewards[1];

        // Cập nhật text hiển thị
        tvLoyaltyStatus.setText(currentStamps + " / 8");
        tvTotalPoints.setText(String.valueOf(points));

        // Cập nhật giao diện 8 ly cà phê (Thay đổi icon tùy theo số tem)
        if (llStampsContainer != null) {
            for (int i = 0; i < llStampsContainer.getChildCount(); i++) {
                ImageView img = (ImageView) llStampsContainer.getChildAt(i);
                // Nếu i < currentStamps thì hiện ly vàng (sáng), ngược lại ly xám (mờ)
                img.setImageResource(i < currentStamps ? R.drawable.ic_cf_star : R.drawable.ic_cf_gr);
            }
        }

        // 2. Load danh sách History Rewards từ Database
        List<RewardHistoryModel> historyList = repository.getRewardHistory(currentUserId);

        // (Giả sử bạn đã có file RewardHistoryAdapter, hãy truyền dữ liệu vào)
         RewardHistoryAdapter historyAdapter = new RewardHistoryAdapter(historyList);
         rvHistoryRewards.setAdapter(historyAdapter);
    }

    private void setupBottomNav() {
        BottomNavigationView bottomNav = findViewById(R.id.bottom_nav);
        if (bottomNav != null) {
            // Highlight đúng menu hiện tại
            bottomNav.setSelectedItemId(R.id.nav_rewards);

            bottomNav.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.nav_store) {
                    Intent intent = new Intent(RewardsActivity.this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                    finish();
                    return true;
                } else if (id == R.id.nav_orders) {
                    startActivity(new Intent(RewardsActivity.this, MyOrdersActivity.class));
                    finish();
                    return true;
                }
                return false;
            });
        }
    }

    private float x1, x2, y1, y2;
    static final int MIN_DISTANCE = 150;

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

                if (Math.abs(deltaX) > Math.abs(deltaY) && Math.abs(deltaX) > MIN_DISTANCE) {
                    if (x1 > x2) {
                        // Ngón tay vuốt sang TRÁI (<--) -> Đi tiếp qua Orders
                        android.content.Intent intent = new android.content.Intent(RewardsActivity.this, MyOrdersActivity.class);
                        intent.setFlags(android.content.Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                        startActivity(intent);
                        overridePendingTransition(0, 0);
                    } else if (x2 > x1) {
                        // Ngón tay vuốt sang PHẢI (-->) -> Về lại Home
                        android.content.Intent intent = new android.content.Intent(RewardsActivity.this, MainActivity.class);
                        intent.setFlags(android.content.Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                        startActivity(intent);
                        overridePendingTransition(0, 0);
                    }
                }
                break;
        }
        return super.dispatchTouchEvent(event);
    }
}