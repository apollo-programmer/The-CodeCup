package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.database.AppRepository;
import com.example.myapplication.models.OrderModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;

public class MyOrdersActivity extends AppCompatActivity {

    private AppRepository repository;
    private RecyclerView rvOrders;
    private CartAdapter.OrderAdapter adapter;
    private boolean isOngoingTab = true;

    // Biến lưu trữ ID người dùng
    private int currentUserId = 1;

    private List<OrderModel> ongoingList = new ArrayList<>();
    private List<OrderModel> historyList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_order);

        // Khởi tạo DB và lấy ID người dùng hiện tại
        repository = new AppRepository(this);
        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        currentUserId = prefs.getInt("currentUserId", 1);

        rvOrders = findViewById(R.id.rvOrders);
        rvOrders.setLayoutManager(new LinearLayoutManager(this));

        // 1. Tải danh sách đơn hàng từ Database
        loadOrdersFromDatabase();

        // Khởi tạo Adapter với danh sách On going mặc định
        adapter = new CartAdapter.OrderAdapter(ongoingList);
        rvOrders.setAdapter(adapter);

        // 2. Xử lý chuyển Tab
        TabLayout tabLayout = findViewById(R.id.tabLayout);
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                isOngoingTab = (tab.getPosition() == 0);
                refreshAdapter();
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });

        // 3. Xử lý sự kiện vuốt để hoàn thành đơn
        setupSwipeToComplete();

        // 4. Setup thanh điều hướng Bottom Nav
        setupBottomNav();
    }

    private void loadOrdersFromDatabase() {
        // Truy vấn phân tách rõ ràng đơn hàng đang xử lý và đã hoàn thành từ SQLite[cite: 1]
        ongoingList = repository.getOrders(currentUserId, "ongoing");
        historyList = repository.getOrders(currentUserId, "history");
    }

    private void refreshAdapter() {
        // Cập nhật lại dữ liệu cho RecyclerView dựa trên tab đang chọn
        adapter.updateData(isOngoingTab ? ongoingList : historyList);
    }

    private void setupSwipeToComplete() {
        // Hỗ trợ vuốt sang cả 2 bên để tiện lợi hơn
        ItemTouchHelper.SimpleCallback swipeCallback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.RIGHT | ItemTouchHelper.LEFT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                if (isOngoingTab) {
                    int pos = viewHolder.getAdapterPosition();
                    OrderModel order = ongoingList.get(pos);

                    // Chuyển đổi trạng thái đơn hàng sang "history" trong Database[cite: 1]
                    repository.markOrderAsCompleted(order.getOrderId());

                    // Di chuyển item từ list On going sang list History trên RAM để UI mượt mà
                    ongoingList.remove(pos);
                    historyList.add(0, order); // Thêm lên đầu danh sách lịch sử

                    adapter.notifyItemRemoved(pos);
                    Toast.makeText(MyOrdersActivity.this, "Order marked as completed!", Toast.LENGTH_SHORT).show();
                } else {
                    // Nếu người dùng lỡ vuốt ở tab History, ta reset lại item (không cho xóa)
                    adapter.notifyItemChanged(viewHolder.getAdapterPosition());
                }
            }
        };
        new ItemTouchHelper(swipeCallback).attachToRecyclerView(rvOrders);
    }

    private void setupBottomNav() {
        BottomNavigationView bottomNav = findViewById(R.id.bottom_nav);
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(R.id.nav_orders);
            bottomNav.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.nav_rewards) {
                    startActivity(new Intent(MyOrdersActivity.this, RewardsActivity.class));
                    finish();
                    return true;
                } else if (id == R.id.nav_store) { // Quay về màn hình chính
                    Intent intent = new Intent(MyOrdersActivity.this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP); // Xóa các activity cũ
                    startActivity(intent);
                    finish();
                    return true;
                }
                return false;
            });
        }
    }

    // ==========================================
    // TÍNH NĂNG VUỐT (SWIPE) ĐỂ CHUYỂN TRANG & CHUYỂN TAB
    // ==========================================
    private float x1, x2, y1, y2;
    static final int MIN_DISTANCE = 150;

    // Thêm biến theo dõi trạng thái xem người dùng đang ở Tab nào
    // Mặc định khi vừa mở màn hình Order là tab Ongoing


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

                // Chỉ bắt sự kiện vuốt ngang, bỏ qua vuốt dọc
                if (Math.abs(deltaX) > Math.abs(deltaY) && Math.abs(deltaX) > MIN_DISTANCE) {

                    if (x1 > x2) {
                        // ==========================================
                        // 1. NGÓN TAY VUỐT SANG TRÁI (<--)
                        // ==========================================
                        if (isOngoingTab) {
                            // Nếu đang ở Ongoing -> Chuyển sang History
                            isOngoingTab = false;

                            // TODO: THÊM CODE ĐỔI GIAO DIỆN SANG HISTORY Ở ĐÂY
                            // Ví dụ: Nếu bạn có nút History, hãy giả lập việc bấm vào nó:
                            // findViewById(R.id.btnHistory).performClick();

                            android.widget.Toast.makeText(this, "Chuyển sang tab History", android.widget.Toast.LENGTH_SHORT).show();
                        }

                    } else if (x2 > x1) {
                        // ==========================================
                        // 2. NGÓN TAY VUỐT SANG PHẢI (-->)
                        // ==========================================
                        if (!isOngoingTab) {
                            // Trường hợp 2A: Đang ở History -> Chuyển về Ongoing
                            isOngoingTab = true;

                            // TODO: THÊM CODE ĐỔI GIAO DIỆN SANG ONGOING Ở ĐÂY
                            // Ví dụ: Giả lập việc bấm vào nút Ongoing:
                            // findViewById(R.id.btnOngoing).performClick();

                            android.widget.Toast.makeText(this, "Chuyển về tab Ongoing", android.widget.Toast.LENGTH_SHORT).show();

                        } else {
                            // Trường hợp 2B: Đang ở Ongoing -> Vuốt phát nữa để về Present (Rewards)
                            android.content.Intent intent = new android.content.Intent(MyOrdersActivity.this, RewardsActivity.class);
                            intent.setFlags(android.content.Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                            startActivity(intent);
                            overridePendingTransition(0, 0);
                        }
                    }
                }
                break;
        }
        return super.dispatchTouchEvent(event);
    }
}