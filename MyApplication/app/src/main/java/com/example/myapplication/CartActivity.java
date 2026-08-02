package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.database.AppRepository;
import com.example.myapplication.models.CartItem;

import java.util.List;

public class CartActivity extends AppCompatActivity {

    private AppRepository repository;
    private TextView tvTotalPrice;
    private RecyclerView rvCartItems;
    private CartAdapter adapter;

    private List<CartItem> cartList;
    private int currentUserId = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        // Khởi tạo Repository và lấy ID người dùng hiện tại
        repository = new AppRepository(this);
        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        currentUserId = prefs.getInt("currentUserId", 1);

        // Ánh xạ View
        tvTotalPrice = findViewById(R.id.tvTotalPrice);
        rvCartItems = findViewById(R.id.rvCartItems);
        rvCartItems.setLayoutManager(new LinearLayoutManager(this));

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        // 1. Tải danh sách giỏ hàng thực tế từ Database
        loadCartData();

        // 2. Kích hoạt tính năng vuốt trái để xóa (Gesture-Based Item Removal)
        setupSwipeToDelete();

        // 3. Xử lý sự kiện Checkout
        findViewById(R.id.btnCheckout).setOnClickListener(v -> {
            double total = repository.getCartTotal(currentUserId);
            if (total <= 0) {
                Toast.makeText(this, "Cart is empty", Toast.LENGTH_SHORT).show();
                return;
            }

            // Tiến hành đặt hàng và chuyển trang
            if (repository.placeOrder(currentUserId, total)) {
                startActivity(new Intent(CartActivity.this, OrderSuccessActivity.class));
                finish(); // Đóng trang giỏ hàng
            } else {
                Toast.makeText(this, "Checkout failed", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadCartData() {
        // Lấy danh sách phản ánh đúng cấu hình (customizations) từ DB
        cartList = repository.getCartItems(currentUserId);

        adapter = new CartAdapter(cartList);
        rvCartItems.setAdapter(adapter);

        updateTotalPriceUI();
    }

    private void updateTotalPriceUI() {
        // Cập nhật tổng tiền động dựa trên các món còn lại trong giỏ
        double total = repository.getCartTotal(currentUserId);
        tvTotalPrice.setText(String.format("$%.2f", total));
    }

    private void setupSwipeToDelete() {
        // Cấu hình nhận diện thao tác vuốt sang trái (LEFT)
        ItemTouchHelper.SimpleCallback simpleItemTouchCallback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false; // Không hỗ trợ kéo thả đổi vị trí
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                CartItem itemToRemove = cartList.get(position);

                // 1. Xóa khỏi Database Local
                repository.removeCartItem(currentUserId, itemToRemove.getName());

                // 2. Xóa khỏi danh sách đang hiển thị và thông báo cho Adapter
                cartList.remove(position);
                adapter.notifyItemRemoved(position);

                // 3. Tính toán và hiển thị lại tổng tiền
                updateTotalPriceUI();
            }
        };

        // Gắn bộ lắng nghe thao tác vuốt vào RecyclerView
        new ItemTouchHelper(simpleItemTouchCallback).attachToRecyclerView(rvCartItems);
    }
}