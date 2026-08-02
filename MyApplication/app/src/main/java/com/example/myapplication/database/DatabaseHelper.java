package com.example.myapplication.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.myapplication.R; // Đảm bảo import R để lấy được icon mặc định

public class DatabaseHelper extends SQLiteOpenHelper {

    // 1. Cấu hình Database
    private static final String DATABASE_NAME = "TheCodeCup.db";
    private static final int DATABASE_VERSION = 2; // Tăng version lên 2 vì ta thay đổi cấu trúc bảng

    // 2. Định nghĩa Bảng Users
    public static final String TABLE_USERS = "Users";
    public static final String COLUMN_USER_ID = "user_id";
    public static final String COLUMN_USER_NAME = "name";
    public static final String COLUMN_USER_PHONE = "phone";
    public static final String COLUMN_USER_EMAIL = "email";
    public static final String COLUMN_USER_PASSWORD = "password";
    public static final String COLUMN_USER_ADDRESS = "address";
    public static final String COLUMN_LOYALTY_STAMPS = "loyalty_stamps";
    public static final String COLUMN_TOTAL_POINTS = "total_points";

    // 3. Định nghĩa Bảng Products (Global - không gắn user_id)
    public static final String TABLE_PRODUCTS = "Products";
    public static final String COLUMN_PRODUCT_ID = "product_id";
    public static final String COLUMN_PRODUCT_NAME = "name";
    public static final String COLUMN_BASE_PRICE = "base_price";
    public static final String COLUMN_IMAGE_RES = "image_res";

    // 4. Định nghĩa Bảng Cart_Items (Có user_id)
    public static final String TABLE_CART_ITEMS = "Cart_Items";
    public static final String COLUMN_CART_ID = "cart_id";
    public static final String COLUMN_CART_USER_ID = "user_id"; // Khóa ngoại
    public static final String COLUMN_CART_PRODUCT_ID = "product_id"; // Khóa ngoại
    public static final String COLUMN_CART_SHOT = "shot";
    public static final String COLUMN_CART_SIZE = "size";
    public static final String COLUMN_CART_ICE = "ice";
    public static final String COLUMN_CART_QUANTITY = "quantity";
    public static final String COLUMN_CART_TOTAL_PRICE = "total_price";

    // 5. Định nghĩa Bảng Orders (Có user_id)
    public static final String TABLE_ORDERS = "Orders";
    public static final String COLUMN_ORDER_ID = "order_id";
    public static final String COLUMN_ORDER_USER_ID = "user_id"; // Khóa ngoại
    public static final String COLUMN_ORDER_DATE = "order_date";
    public static final String COLUMN_ORDER_TOTAL_AMOUNT = "total_amount";
    public static final String COLUMN_ORDER_STATUS = "status";
    public static final String COLUMN_ORDER_EARNED_POINTS = "earned_points";

    // 6. Định nghĩa Bảng Order_Items (Chi tiết của đơn hàng)
    public static final String TABLE_ORDER_ITEMS = "Order_Items";
    public static final String COLUMN_OI_ID = "order_item_id";
    public static final String COLUMN_OI_ORDER_ID = "order_id"; // Khóa ngoại
    public static final String COLUMN_OI_PRODUCT_ID = "product_id"; // Khóa ngoại
    public static final String COLUMN_OI_CUSTOMIZATIONS = "customizations";
    public static final String COLUMN_OI_QUANTITY = "quantity";
    public static final String COLUMN_OI_PRICE = "price_at_purchase";

    // 7. Định nghĩa Bảng Reward_History (Có user_id)
    public static final String TABLE_REWARD_HISTORY = "Reward_History";
    public static final String COLUMN_HISTORY_ID = "history_id";
    public static final String COLUMN_HISTORY_USER_ID = "user_id"; // Khóa ngoại
    public static final String COLUMN_HISTORY_TITLE = "title";
    public static final String COLUMN_HISTORY_POINTS = "points";
    public static final String COLUMN_HISTORY_CREATED_AT = "created_at";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // TẠO BẢNG USERS
        String createTableUsers = "CREATE TABLE " + TABLE_USERS + " (" +
                COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_USER_NAME + " TEXT NOT NULL, " +
                COLUMN_USER_PHONE + " TEXT, " +
                COLUMN_USER_EMAIL + " TEXT, " +
                COLUMN_USER_PASSWORD + " TEXT, " +
                COLUMN_USER_ADDRESS + " TEXT, " +
                COLUMN_LOYALTY_STAMPS + " INTEGER DEFAULT 0, " +
                COLUMN_TOTAL_POINTS + " INTEGER DEFAULT 0)";

        // TẠO BẢNG PRODUCTS
        String createTableProducts = "CREATE TABLE " + TABLE_PRODUCTS + " (" +
                COLUMN_PRODUCT_ID + " TEXT PRIMARY KEY, " +
                COLUMN_PRODUCT_NAME + " TEXT NOT NULL, " +
                COLUMN_BASE_PRICE + " REAL NOT NULL, " +
                COLUMN_IMAGE_RES + " INTEGER)";

        // TẠO BẢNG CART_ITEMS
        String createTableCartItems = "CREATE TABLE " + TABLE_CART_ITEMS + " (" +
                COLUMN_CART_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_CART_USER_ID + " INTEGER, " +
                COLUMN_CART_PRODUCT_ID + " TEXT, " +
                COLUMN_CART_SHOT + " TEXT, " +
                COLUMN_CART_SIZE + " TEXT, " +
                COLUMN_CART_ICE + " TEXT, " +
                COLUMN_CART_QUANTITY + " INTEGER DEFAULT 1, " +
                COLUMN_CART_TOTAL_PRICE + " REAL NOT NULL, " +
                "FOREIGN KEY(" + COLUMN_CART_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + "), " +
                "FOREIGN KEY(" + COLUMN_CART_PRODUCT_ID + ") REFERENCES " + TABLE_PRODUCTS + "(" + COLUMN_PRODUCT_ID + "))";

        // TẠO BẢNG ORDERS
        String createTableOrders = "CREATE TABLE " + TABLE_ORDERS + " (" +
                COLUMN_ORDER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_ORDER_USER_ID + " INTEGER, " +
                COLUMN_ORDER_DATE + " TEXT NOT NULL, " +
                COLUMN_ORDER_TOTAL_AMOUNT + " REAL NOT NULL, " +
                COLUMN_ORDER_STATUS + " TEXT NOT NULL, " +
                COLUMN_ORDER_EARNED_POINTS + " INTEGER NOT NULL, " +
                "FOREIGN KEY(" + COLUMN_ORDER_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + "))";

        // TẠO BẢNG ORDER_ITEMS
        String createTableOrderItems = "CREATE TABLE " + TABLE_ORDER_ITEMS + " (" +
                COLUMN_OI_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_OI_ORDER_ID + " INTEGER, " +
                COLUMN_OI_PRODUCT_ID + " TEXT, " +
                COLUMN_OI_CUSTOMIZATIONS + " TEXT, " +
                COLUMN_OI_QUANTITY + " INTEGER NOT NULL, " +
                COLUMN_OI_PRICE + " REAL NOT NULL, " +
                "FOREIGN KEY(" + COLUMN_OI_ORDER_ID + ") REFERENCES " + TABLE_ORDERS + "(" + COLUMN_ORDER_ID + "), " +
                "FOREIGN KEY(" + COLUMN_OI_PRODUCT_ID + ") REFERENCES " + TABLE_PRODUCTS + "(" + COLUMN_PRODUCT_ID + "))";

        // TẠO BẢNG REWARD_HISTORY
        String createTableRewardHistory = "CREATE TABLE " + TABLE_REWARD_HISTORY + " (" +
                COLUMN_HISTORY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_HISTORY_USER_ID + " INTEGER, " +
                COLUMN_HISTORY_TITLE + " TEXT NOT NULL, " +
                COLUMN_HISTORY_POINTS + " INTEGER NOT NULL, " +
                COLUMN_HISTORY_CREATED_AT + " TEXT NOT NULL, " +
                "FOREIGN KEY(" + COLUMN_HISTORY_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + "))";

        // Thực thi tạo các bảng
        db.execSQL(createTableUsers);
        db.execSQL(createTableProducts);
        db.execSQL(createTableCartItems);
        db.execSQL(createTableOrders);
        db.execSQL(createTableOrderItems);
        db.execSQL(createTableRewardHistory);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Xóa bảng cũ nếu tồn tại (xóa từ con đến cha để không lỗi Khóa ngoại)
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDER_ITEMS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_REWARD_HISTORY);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CART_ITEMS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);

        // Tạo lại cấu trúc mới
        onCreate(db);
    }

    /**
     * Hàm này tạo dữ liệu mẫu (1 User tên Anderson và Danh sách Cà phê).
     * Chỉ được gọi khi bảng đang trống.
     */
    public void seedInitialData() {
        SQLiteDatabase db = this.getWritableDatabase();

        // 1. Khởi tạo User mặc định nếu chưa có
        Cursor cursorUser = db.rawQuery("SELECT count(*) FROM " + TABLE_USERS, null);
        cursorUser.moveToFirst();
        if (cursorUser.getInt(0) == 0) {
            ContentValues userValues = new ContentValues();
            userValues.put(COLUMN_USER_NAME, "Nguyen Hong Tan Tai");
            userValues.put(COLUMN_USER_PHONE, "0398181698");
            userValues.put(COLUMN_USER_EMAIL, "nhttai@email.com");
            userValues.put(COLUMN_USER_PASSWORD, "123456");
            userValues.put(COLUMN_USER_ADDRESS, "60/24 Nguyen Trai, TPHCM");
            userValues.put(COLUMN_LOYALTY_STAMPS, 4);
            userValues.put(COLUMN_TOTAL_POINTS, 2750);
            db.insert(TABLE_USERS, null, userValues);
            ContentValues userValues1 = new ContentValues();
            userValues1.put(COLUMN_USER_NAME, "Le Dang My Loan");
            userValues1.put(COLUMN_USER_PHONE, "0934757099");
            userValues1.put(COLUMN_USER_EMAIL, "myloan1406@email.com");
            userValues1.put(COLUMN_USER_PASSWORD, "140606");
            userValues1.put(COLUMN_USER_ADDRESS, "3 Addersion Court, Chino Hills, HO56824, United State");
            userValues1.put(COLUMN_LOYALTY_STAMPS, 7);
            userValues1.put(COLUMN_TOTAL_POINTS, 3000);
            db.insert(TABLE_USERS, null, userValues1);
        }
        cursorUser.close();

        // 2. Khởi tạo Menu Sản phẩm nếu chưa có
        Cursor cursorProduct = db.rawQuery("SELECT count(*) FROM " + TABLE_PRODUCTS, null);
        cursorProduct.moveToFirst();
        if (cursorProduct.getInt(0) == 0) {
            insertProduct(db, "P01", "Americano", 3.00, R.drawable.cf_americano);
            insertProduct(db, "P02", "Cappuccino", 6.00, R.drawable.cappuccino);
            insertProduct(db, "P03", "Mocha", 5.12, R.drawable.mocha);
            insertProduct(db, "P04", "Flat White", 4.10, R.drawable.flat_white);
            insertProduct(db, "P05", "Cafe Latte", 7.00, R.drawable.cafe_latte);
        }
        cursorProduct.close();
    }

    private void insertProduct(SQLiteDatabase db, String id, String name, double price, int imageRes) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_PRODUCT_ID, id);
        values.put(COLUMN_PRODUCT_NAME, name);
        values.put(COLUMN_BASE_PRICE, price);
        values.put(COLUMN_IMAGE_RES, imageRes);
        db.insert(TABLE_PRODUCTS, null, values);
    }
}