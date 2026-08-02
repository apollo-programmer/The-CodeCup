package com.example.myapplication;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.database.AppRepository;
import com.example.myapplication.models.RedeemItem;

import java.util.ArrayList;
import java.util.List;

public class RedeemActivity extends AppCompatActivity {

    private AppRepository repository;
    private int currentUserId = 1;

    private TextView tvCurrentPoints;
    private RecyclerView rvRedeemList;
    private RedeemAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_redeem); // Đảm bảo file XML của bạn tên là activity_redeem.xml

        repository = new AppRepository(this);

        // Lấy User ID đang đăng nhập
        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        currentUserId = prefs.getInt("currentUserId", 1);

        tvCurrentPoints = findViewById(R.id.tvCurrentPoints);
        rvRedeemList = findViewById(R.id.rvRedeemList);
        rvRedeemList.setLayoutManager(new LinearLayoutManager(this));

        // Nút Back
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        loadCurrentPoints();
        loadRedeemProducts();
    }

    private void loadCurrentPoints() {
        // Lấy tổng điểm hiện hành từ Database để hiển thị trên Header
        int[] userRewards = repository.getUserRewardsStatus(currentUserId);
        int currentPoints = userRewards[1];
        tvCurrentPoints.setText("My Points: " + currentPoints);
    }

    private void loadRedeemProducts() {
        // Tạo danh sách các món quà có thể đổi (Mock data dựa theo thiết kế)
        List<RedeemItem> items = new ArrayList<>();
        items.add(new RedeemItem("Cafe Latte", "Valid until 04.07.21", 1340, R.drawable.ic_launcher_background));
        items.add(new RedeemItem("Flat White", "Valid until 04.07.21", 1340, R.drawable.ic_launcher_background));
        items.add(new RedeemItem("Cappuccino", "Valid until 04.07.21", 1340, R.drawable.ic_launcher_background));

        // Khởi tạo Adapter và xử lý logic đổi điểm
        adapter = new RedeemAdapter(items, item -> {

            // Thực thi việc đổi điểm qua Database. Hàm này sẽ tự động kiểm tra xem
            // người dùng có đủ điểm hay không, nếu đủ sẽ trừ điểm và ghi lịch sử.
            boolean isSuccess = repository.redeemPoints(currentUserId, item.getPointsRequired(), item.getName());

            if (isSuccess) {
                Toast.makeText(this, "Redeemed " + item.getName() + " successfully!", Toast.LENGTH_SHORT).show();

                // Cập nhật lại số điểm hiển thị trên UI ngay lập tức.
                loadCurrentPoints();
            } else {
                Toast.makeText(this, "Not enough points to redeem this item!", Toast.LENGTH_SHORT).show();
            }
        });

        rvRedeemList.setAdapter(adapter);
    }
}