package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.database.AppRepository;
import com.google.android.material.card.MaterialCardView;


public class DetailsActivity extends AppCompatActivity {

    private AppRepository repository;
    private int currentUserId = 1;
    private String productId = "P01";

    private int quantity = 1;
    private double basePrice = 3.00;

    // Các biến lưu trữ cấu hình khách hàng chọn (Mặc định ban đầu)
    private String selectedShot = "Single";
    private String selectedTemp = "Iced";
    private String selectedSize = "M";
    private String selectedIce = "Regular";

    // Khai báo View
    private TextView tvQuantity, tvTotalPrice, tvProductName;
    private ImageView ivProductImage;
    private LinearLayout layoutIceSection;

    // Khai báo các nút (CardView)
    private MaterialCardView cardShotSingle, cardShotDouble;
    private MaterialCardView cardTempHot, cardTempIced;
    private MaterialCardView cardSizeS, cardSizeM, cardSizeL;
    private MaterialCardView cardIceNone, cardIceLess, cardIceRegular;

    // Khai báo Icon (để đổi màu khi được chọn)
    private ImageView ivTempHot, ivTempIced;
    private ImageView ivSizeS, ivSizeM, ivSizeL;
    private TextView tvShotSingle, tvShotDouble;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details);

        repository = new AppRepository(this);
        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        currentUserId = prefs.getInt("currentUserId", 1);

        initViews();
        loadProductData();
        setupClickListeners();

        // Cập nhật giao diện mặc định ban đầu
        updatePrice();
        setShotUI("Single");
        setTempUI("Iced");
        setSizeUI("M");
        setIceUI("Regular");
    }

    private void initViews() {
        tvProductName = findViewById(R.id.tvProductName);
        ivProductImage = findViewById(R.id.ivProductImage);
        tvQuantity = findViewById(R.id.tvQuantity);
        tvTotalPrice = findViewById(R.id.tvTotalPrice);
        layoutIceSection = findViewById(R.id.layoutIceSection);

        // Shot
        cardShotSingle = findViewById(R.id.cardShotSingle);
        cardShotDouble = findViewById(R.id.cardShotDouble);
        tvShotSingle = findViewById(R.id.tvShotSingle);
        tvShotDouble = findViewById(R.id.tvShotDouble);

        // Temperature
        cardTempHot = findViewById(R.id.cardTempHot);
        cardTempIced = findViewById(R.id.cardTempIced);
        ivTempHot = findViewById(R.id.ivTempHot);
        ivTempIced = findViewById(R.id.ivTempIced);

        // Size
        cardSizeS = findViewById(R.id.cardSizeS);
        cardSizeM = findViewById(R.id.cardSizeM);
        cardSizeL = findViewById(R.id.cardSizeL);
        ivSizeS = findViewById(R.id.ivSizeS);
        ivSizeM = findViewById(R.id.ivSizeM);
        ivSizeL = findViewById(R.id.ivSizeL);

        // Ice
        cardIceNone = findViewById(R.id.cardIceNone);
        cardIceLess = findViewById(R.id.cardIceLess);
        cardIceRegular = findViewById(R.id.cardIceRegular);

        ImageButton btnCartHeader = findViewById(R.id.btnCartHeader);
    }

    private void loadProductData() {
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("PRODUCT_ID")) {
            productId = intent.getStringExtra("PRODUCT_ID");
            Coffee coffee = repository.getProductById(productId);

            if (coffee != null) {
                basePrice = coffee.getPrice();
                tvProductName.setText(coffee.getName());
                ivProductImage.setImageResource(coffee.getImageResId());
            }
        }
    }

    private void setupClickListeners() {
        findViewById(R.id.btnPlus).setOnClickListener(v -> updateQuantity(1));
        findViewById(R.id.btnMinus).setOnClickListener(v -> updateQuantity(-1));
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        findViewById(R.id.btnCartHeader).setOnClickListener(v -> {
            startActivity(new Intent(DetailsActivity.this, CartActivity.class));
        });

        // Lắng nghe sự kiện chọn cấu hình
        cardShotSingle.setOnClickListener(v -> setShotUI("Single"));
        cardShotDouble.setOnClickListener(v -> setShotUI("Double"));

        cardTempHot.setOnClickListener(v -> setTempUI("Hot"));
        cardTempIced.setOnClickListener(v -> setTempUI("Iced"));

        cardSizeS.setOnClickListener(v -> setSizeUI("S"));
        cardSizeM.setOnClickListener(v -> setSizeUI("M"));
        cardSizeL.setOnClickListener(v -> setSizeUI("L"));

        cardIceNone.setOnClickListener(v -> setIceUI("None"));
        cardIceLess.setOnClickListener(v -> setIceUI("Less"));
        cardIceRegular.setOnClickListener(v -> setIceUI("Regular"));

        // Lắng nghe nút Add To Cart[cite: 1]
        findViewById(R.id.btnAddToCart).setOnClickListener(v -> {
            double total = basePrice * quantity;

            // Đã lưu đầy đủ cấu hình khách hàng chọn
            long result = repository.addToCart(currentUserId, productId, selectedShot, selectedSize, selectedIce, quantity, total);

            if (result != -1) {
                Toast.makeText(this, "Added to cart!", Toast.LENGTH_SHORT).show();
                finish(); // Đóng trang Details
            } else {
                Toast.makeText(this, "Failed to add to cart", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateQuantity(int change) {
        if (quantity + change > 0) {
            quantity += change;
            tvQuantity.setText(String.valueOf(quantity));
            updatePrice();
        }
    }

    private void updatePrice() {
        tvTotalPrice.setText(String.format("$%.2f", basePrice * quantity));
    }

    // ==========================================
    // CÁC HÀM XỬ LÝ GIAO DIỆN KHI CHỌN OPTIONS
    // ==========================================

    private void setShotUI(String shot) {
        selectedShot = shot;
        boolean isSingle = shot.equals("Single");

        cardShotSingle.setCardBackgroundColor(Color.parseColor(isSingle ? "#263C4C" : "#00000000")); // 00000000 là trong suốt
        tvShotSingle.setTextColor(Color.parseColor(isSingle ? "#FFFFFF" : "#5B5F61"));

        cardShotDouble.setCardBackgroundColor(Color.parseColor(!isSingle ? "#263C4C" : "#00000000"));
        tvShotDouble.setTextColor(Color.parseColor(!isSingle ? "#FFFFFF" : "#5B5F61"));
    }

    private void setTempUI(String temp) {
        selectedTemp = temp;
        boolean isHot = temp.equals("Hot");

        cardTempHot.setCardBackgroundColor(Color.parseColor(isHot ? "#263C4C" : "#F4F3F8"));
        ivTempHot.setColorFilter(Color.parseColor(isHot ? "#FFFFFF" : "#43474C"));

        cardTempIced.setCardBackgroundColor(Color.parseColor(!isHot ? "#263C4C" : "#F4F3F8"));
        ivTempIced.setColorFilter(Color.parseColor(!isHot ? "#FFFFFF" : "#43474C"));

        // Xử lý logic hiển thị khu vực chọn Đá[cite: 1]
        if (isHot) {
            layoutIceSection.setAlpha(0.4f);
            cardIceNone.setEnabled(false);
            cardIceLess.setEnabled(false);
            cardIceRegular.setEnabled(false);
            setIceUI("None"); // Đồ nóng tự động chuyển đá về None
        } else {
            layoutIceSection.setAlpha(1.0f);
            cardIceNone.setEnabled(true);
            cardIceLess.setEnabled(true);
            cardIceRegular.setEnabled(true);
            setIceUI("Regular"); // Mặc định đá khi chọn lạnh
        }
    }

    private void setSizeUI(String size) {
        selectedSize = size;

        cardSizeS.setCardBackgroundColor(Color.parseColor(size.equals("S") ? "#263C4C" : "#F4F3F8"));
        ivSizeS.setColorFilter(Color.parseColor(size.equals("S") ? "#FFFFFF" : "#43474C"));

        cardSizeM.setCardBackgroundColor(Color.parseColor(size.equals("M") ? "#263C4C" : "#F4F3F8"));
        ivSizeM.setColorFilter(Color.parseColor(size.equals("M") ? "#FFFFFF" : "#43474C"));

        cardSizeL.setCardBackgroundColor(Color.parseColor(size.equals("L") ? "#263C4C" : "#F4F3F8"));
        ivSizeL.setColorFilter(Color.parseColor(size.equals("L") ? "#FFFFFF" : "#43474C"));
    }

    private void setIceUI(String ice) {
        selectedIce = ice;

        cardIceNone.setCardBackgroundColor(Color.parseColor(ice.equals("None") ? "#263C4C" : "#F4F3F8"));
        cardIceLess.setCardBackgroundColor(Color.parseColor(ice.equals("Less") ? "#263C4C" : "#F4F3F8"));
        cardIceRegular.setCardBackgroundColor(Color.parseColor(ice.equals("Regular") ? "#263C4C" : "#F4F3F8"));

        // (Tùy chọn) Đổi màu icon đá bên trong nếu bạn có ánh xạ ImageView của nó
    }
}