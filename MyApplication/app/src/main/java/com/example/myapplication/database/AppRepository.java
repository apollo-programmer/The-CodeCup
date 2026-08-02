package com.example.myapplication.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.myapplication.models.CartItem;
import com.example.myapplication.Coffee;
import com.example.myapplication.models.OrderModel;
import com.example.myapplication.models.RewardHistoryModel;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import com.example.myapplication.models.UserModel;

public class AppRepository {
    private DatabaseHelper dbHelper;

    public AppRepository(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    // ==========================================
    // 1. QUẢN LÝ SẢN PHẨM (MENU)
    // ==========================================

    public List<Coffee> getAllProducts() {
        List<Coffee> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + DatabaseHelper.TABLE_PRODUCTS, null);

        if (cursor.moveToFirst()) {
            do {
                // 1. Lấy mã ID (P01, P02...) từ Database
                String id = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PRODUCT_ID));

                String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PRODUCT_NAME));
                double price = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_BASE_PRICE));
                int imageRes = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_IMAGE_RES));

                // 2. Khởi tạo đối tượng Coffee
                Coffee coffee = new Coffee(name, "Espresso", price, imageRes);

                // 3. Gán ID vào đối tượng trước khi thêm vào danh sách
                coffee.setId(id);

                list.add(coffee);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    // ==========================================
    // 2. QUẢN LÝ GIỎ HÀNG (CART)
    // ==========================================

    public long addToCart(int userId, String productId, String shot, String size, String ice, int quantity, double totalPrice) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_CART_USER_ID, userId);
        values.put(DatabaseHelper.COLUMN_CART_PRODUCT_ID, productId);
        values.put(DatabaseHelper.COLUMN_CART_SHOT, shot);
        values.put(DatabaseHelper.COLUMN_CART_SIZE, size);
        values.put(DatabaseHelper.COLUMN_CART_ICE, ice);
        values.put(DatabaseHelper.COLUMN_CART_QUANTITY, quantity);
        values.put(DatabaseHelper.COLUMN_CART_TOTAL_PRICE, totalPrice);

        long id = db.insert(DatabaseHelper.TABLE_CART_ITEMS, null, values);
        db.close();
        return id;
    }

    public List<CartItem> getCartItems(int userId) {
        List<CartItem> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        // JOIN 2 bảng Cart_Items và Products để lấy tên và hình ảnh
        String query = "SELECT c.*, p." + DatabaseHelper.COLUMN_PRODUCT_NAME + ", p." + DatabaseHelper.COLUMN_IMAGE_RES +
                " FROM " + DatabaseHelper.TABLE_CART_ITEMS + " c " +
                " INNER JOIN " + DatabaseHelper.TABLE_PRODUCTS + " p ON c." + DatabaseHelper.COLUMN_CART_PRODUCT_ID + " = p." + DatabaseHelper.COLUMN_PRODUCT_ID +
                " WHERE c." + DatabaseHelper.COLUMN_CART_USER_ID + " = ?";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});

        if (cursor.moveToFirst()) {
            do {
                String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PRODUCT_NAME));
                String shot = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CART_SHOT));
                String size = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CART_SIZE));
                String ice = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CART_ICE));
                int qty = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CART_QUANTITY));
                double price = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CART_TOTAL_PRICE));
                int imageRes = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_IMAGE_RES));

                String options = shot + " | " + size + " | " + ice;
                String priceStr = String.format(Locale.US, "$%.2f", price);

                list.add(new CartItem(name, options, priceStr, qty, imageRes));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public double getCartTotal(int userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String query = "SELECT SUM(" + DatabaseHelper.COLUMN_CART_TOTAL_PRICE + ") FROM " + DatabaseHelper.TABLE_CART_ITEMS +
                " WHERE " + DatabaseHelper.COLUMN_CART_USER_ID + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});

        double total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        db.close();
        return total;
    }

    // ==========================================
    // 3. QUẢN LÝ ĐƠN HÀNG (ORDERS & CHECKOUT)
    // ==========================================

    public boolean placeOrder(int userId, double totalAmount) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction(); // Bắt đầu Transaction để bảo vệ dữ liệu
        try {
            // 1. Lấy thời gian hiện tại
            String currentDate = new SimpleDateFormat("dd MMM | hh:mm a", Locale.ENGLISH).format(new Date());

            // Giả lập điểm thưởng: 1 đô la = 10 điểm
            int earnedPoints = (int) (totalAmount * 10);

            // 2. Tạo record trong bảng Orders với trạng thái "ongoing"
            ContentValues orderValues = new ContentValues();
            orderValues.put(DatabaseHelper.COLUMN_ORDER_USER_ID, userId);
            orderValues.put(DatabaseHelper.COLUMN_ORDER_DATE, currentDate);
            orderValues.put(DatabaseHelper.COLUMN_ORDER_TOTAL_AMOUNT, totalAmount);
            orderValues.put(DatabaseHelper.COLUMN_ORDER_STATUS, "ongoing"); // Mặc định là ongoing
            orderValues.put(DatabaseHelper.COLUMN_ORDER_EARNED_POINTS, earnedPoints);

            long orderId = db.insert(DatabaseHelper.TABLE_ORDERS, null, orderValues);

            if (orderId == -1) return false;

            // 3. Sao chép các món từ Cart_Items sang Order_Items
            Cursor cartCursor = db.query(DatabaseHelper.TABLE_CART_ITEMS, null,
                    DatabaseHelper.COLUMN_CART_USER_ID + "=?", new String[]{String.valueOf(userId)},
                    null, null, null);

            while (cartCursor.moveToNext()) {
                String productId = cartCursor.getString(cartCursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CART_PRODUCT_ID));
                int quantity = cartCursor.getInt(cartCursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CART_QUANTITY));
                double price = cartCursor.getDouble(cartCursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CART_TOTAL_PRICE));

                // Nối chuỗi cấu hình (VD: "Single | M | Regular")
                String shot = cartCursor.getString(cartCursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CART_SHOT));
                String size = cartCursor.getString(cartCursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CART_SIZE));
                String ice = cartCursor.getString(cartCursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CART_ICE));
                String customizations = shot + " | " + size + " | " + ice;

                ContentValues oiValues = new ContentValues();
                oiValues.put(DatabaseHelper.COLUMN_OI_ORDER_ID, orderId);
                oiValues.put(DatabaseHelper.COLUMN_OI_PRODUCT_ID, productId);
                oiValues.put(DatabaseHelper.COLUMN_OI_CUSTOMIZATIONS, customizations);
                oiValues.put(DatabaseHelper.COLUMN_OI_QUANTITY, quantity);
                oiValues.put(DatabaseHelper.COLUMN_OI_PRICE, price);

                db.insert(DatabaseHelper.TABLE_ORDER_ITEMS, null, oiValues);
            }
            cartCursor.close();

            // 4. Xóa sạch giỏ hàng của user này sau khi đã tạo đơn xong
            db.delete(DatabaseHelper.TABLE_CART_ITEMS, DatabaseHelper.COLUMN_CART_USER_ID + "=?", new String[]{String.valueOf(userId)});

            // (Tùy chọn) Bổ sung code cộng điểm và tem vào bảng Users ở đây nếu cần

            db.setTransactionSuccessful(); // Xác nhận giao dịch thành công
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            db.endTransaction(); // Kết thúc Transaction
            db.close();
        }
    }

    public List<OrderModel> getOrders(int userId, String status) {
        List<OrderModel> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        // Câu lệnh SQL lấy thông tin Đơn hàng + Địa chỉ User + Tên 1 món đại diện trong đơn
        String query = "SELECT o." + DatabaseHelper.COLUMN_ORDER_ID + ", " +
                "o." + DatabaseHelper.COLUMN_ORDER_DATE + ", " +
                "o." + DatabaseHelper.COLUMN_ORDER_TOTAL_AMOUNT + ", " +
                "u." + DatabaseHelper.COLUMN_USER_ADDRESS + ", " +
                "(SELECT p." + DatabaseHelper.COLUMN_PRODUCT_NAME + " " +
                " FROM " + DatabaseHelper.TABLE_ORDER_ITEMS + " oi " +
                " JOIN " + DatabaseHelper.TABLE_PRODUCTS + " p ON oi." + DatabaseHelper.COLUMN_OI_PRODUCT_ID + " = p." + DatabaseHelper.COLUMN_PRODUCT_ID +
                " WHERE oi." + DatabaseHelper.COLUMN_OI_ORDER_ID + " = o." + DatabaseHelper.COLUMN_ORDER_ID + " LIMIT 1) AS first_item_name " +
                "FROM " + DatabaseHelper.TABLE_ORDERS + " o " +
                "JOIN " + DatabaseHelper.TABLE_USERS + " u ON o." + DatabaseHelper.COLUMN_ORDER_USER_ID + " = u." + DatabaseHelper.COLUMN_USER_ID + " " +
                "WHERE o." + DatabaseHelper.COLUMN_ORDER_USER_ID + "=? AND o." + DatabaseHelper.COLUMN_ORDER_STATUS + "=? " +
                "ORDER BY o." + DatabaseHelper.COLUMN_ORDER_ID + " DESC"; // Xếp đơn mới nhất lên đầu

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId), status});

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String date = cursor.getString(1);
                double total = cursor.getDouble(2);
                String address = cursor.getString(3);
                String itemName = cursor.getString(4);

                // Nếu đơn hàng có nhiều món, bạn có thể nối thêm chữ "... và các món khác"
                if (itemName == null) itemName = "Coffee Order";

                String priceStr = String.format(Locale.ENGLISH, "$%.2f", total);

                list.add(new OrderModel(id, date, priceStr, itemName, address));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public void markOrderAsCompleted(int orderId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_ORDER_STATUS, "history");

        db.update(DatabaseHelper.TABLE_ORDERS, values,
                DatabaseHelper.COLUMN_ORDER_ID + "=?",
                new String[]{String.valueOf(orderId)});
        db.close();
    }

    // ==========================================
    // 4. QUẢN LÝ LOYALTY & REWARDS (ĐIỂM THƯỞNG)
    // ==========================================

    private void updateUserRewards(SQLiteDatabase db, int userId, int pointsToAdd) {
        Cursor cursor = db.query(DatabaseHelper.TABLE_USERS,
                new String[]{DatabaseHelper.COLUMN_LOYALTY_STAMPS, DatabaseHelper.COLUMN_TOTAL_POINTS},
                DatabaseHelper.COLUMN_USER_ID + "=?", new String[]{String.valueOf(userId)}, null, null, null);

        if (cursor.moveToFirst()) {
            int currentStamps = cursor.getInt(0);
            int currentPoints = cursor.getInt(1);

            int newStamps = currentStamps + 1;
            if (newStamps > 8) newStamps = 1; // Đạt 8 ly thì reset lại

            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.COLUMN_LOYALTY_STAMPS, newStamps);
            values.put(DatabaseHelper.COLUMN_TOTAL_POINTS, currentPoints + pointsToAdd);

            db.update(DatabaseHelper.TABLE_USERS, values, DatabaseHelper.COLUMN_USER_ID + "=?", new String[]{String.valueOf(userId)});
        }
        cursor.close();
    }

    public int[] getUserRewardsStatus(int userId) {
        // Trả về mảng 2 phần tử: [0] là số tem (stamps), [1] là tổng điểm (points)
        int[] status = new int[]{0, 0};
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_USERS,
                new String[]{DatabaseHelper.COLUMN_LOYALTY_STAMPS, DatabaseHelper.COLUMN_TOTAL_POINTS},
                DatabaseHelper.COLUMN_USER_ID + "=?", new String[]{String.valueOf(userId)}, null, null, null);

        if (cursor.moveToFirst()) {
            status[0] = cursor.getInt(0);
            status[1] = cursor.getInt(1);
        }
        cursor.close();
        db.close();
        return status;
    }

    public boolean redeemPoints(int userId, int pointsToDeduct, String drinkName) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        boolean isSuccess = false;

        Cursor cursor = db.query(DatabaseHelper.TABLE_USERS,
                new String[]{DatabaseHelper.COLUMN_TOTAL_POINTS},
                DatabaseHelper.COLUMN_USER_ID + "=?", new String[]{String.valueOf(userId)}, null, null, null);

        if (cursor.moveToFirst()) {
            int currentPoints = cursor.getInt(0);

            if (currentPoints >= pointsToDeduct) {
                ContentValues values = new ContentValues();
                values.put(DatabaseHelper.COLUMN_TOTAL_POINTS, currentPoints - pointsToDeduct);
                db.update(DatabaseHelper.TABLE_USERS, values, DatabaseHelper.COLUMN_USER_ID + "=?", new String[]{String.valueOf(userId)});

                String currentDate = new SimpleDateFormat("dd MMM | hh:mm a", Locale.getDefault()).format(new Date());
                ContentValues historyValues = new ContentValues();
                historyValues.put(DatabaseHelper.COLUMN_HISTORY_USER_ID, userId);
                historyValues.put(DatabaseHelper.COLUMN_HISTORY_TITLE, "Redeemed " + drinkName);
                historyValues.put(DatabaseHelper.COLUMN_HISTORY_POINTS, -pointsToDeduct);
                historyValues.put(DatabaseHelper.COLUMN_HISTORY_CREATED_AT, currentDate);
                db.insert(DatabaseHelper.TABLE_REWARD_HISTORY, null, historyValues);

                isSuccess = true;
            }
        }
        cursor.close();
        db.close();
        return isSuccess;
    }

    public List<RewardHistoryModel> getRewardHistory(int userId) {
        List<RewardHistoryModel> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_REWARD_HISTORY, null,
                DatabaseHelper.COLUMN_HISTORY_USER_ID + "=?", new String[]{String.valueOf(userId)},
                null, null, DatabaseHelper.COLUMN_HISTORY_ID + " DESC"); // DESC để lấy mới nhất lên đầu

        if (cursor.moveToFirst()) {
            do {
                String title = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_HISTORY_TITLE));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_HISTORY_CREATED_AT));
                int points = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_HISTORY_POINTS));

                String pointsStr = (points > 0 ? "+ " : "- ") + Math.abs(points) + " Pts";
                list.add(new RewardHistoryModel(title, date, pointsStr));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }
    public String getUserName(int userId) {
        String name = "Guest"; // Tên mặc định nếu không tìm thấy
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(DatabaseHelper.TABLE_USERS,
                new String[]{DatabaseHelper.COLUMN_USER_NAME},
                DatabaseHelper.COLUMN_USER_ID + "=?",
                new String[]{String.valueOf(userId)},
                null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            name = cursor.getString(0);
            cursor.close();
        }
        db.close();
        return name;
    }

    public Coffee getProductById(String productId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_PRODUCTS, null,
                DatabaseHelper.COLUMN_PRODUCT_ID + "=?", new String[]{productId},
                null, null, null);

        Coffee coffee = null;
        if (cursor != null && cursor.moveToFirst()) {
            String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PRODUCT_NAME));
            double price = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_BASE_PRICE));
            int imageRes = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_IMAGE_RES));

            // Khởi tạo đối tượng Coffee (Lưu ý: class Coffee của bạn cần có thêm thuộc tính String id)
            coffee = new Coffee(name, "Espresso", price, imageRes);
            cursor.close();
        }
        db.close();
        return coffee;
    }

    public void removeCartItem(int userId, String productName) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        // Dùng câu lệnh IN kết hợp SELECT để tra cứu product_id từ tên sản phẩm
        String whereClause = DatabaseHelper.COLUMN_CART_USER_ID + "=? AND " +
                DatabaseHelper.COLUMN_CART_PRODUCT_ID + " IN (SELECT " +
                DatabaseHelper.COLUMN_PRODUCT_ID + " FROM " +
                DatabaseHelper.TABLE_PRODUCTS + " WHERE " +
                DatabaseHelper.COLUMN_PRODUCT_NAME + "=?)";

        db.delete(DatabaseHelper.TABLE_CART_ITEMS, whereClause, new String[]{String.valueOf(userId), productName});
        db.close();
    }

    public void resetLoyaltyStamps(int userId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        android.content.ContentValues values = new android.content.ContentValues();
        values.put(DatabaseHelper.COLUMN_LOYALTY_STAMPS, 0);
        db.update(DatabaseHelper.TABLE_USERS, values, DatabaseHelper.COLUMN_USER_ID + "=?", new String[]{String.valueOf(userId)});
        db.close();
    }

    public UserModel getUserProfile(int userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        UserModel user = null;

        Cursor cursor = db.query(DatabaseHelper.TABLE_USERS, null,
                DatabaseHelper.COLUMN_USER_ID + "=?", new String[]{String.valueOf(userId)},
                null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_NAME));
            String phone = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_PHONE));
            String email = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_EMAIL));
            String address = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_ADDRESS));

            user = new UserModel(name, phone, email, address);
            cursor.close();
        }
        db.close();
        return user;
    }

    // 2. Hàm cập nhật 1 trường thông tin duy nhất (VD: chỉ đổi tên, hoặc chỉ đổi sđt)
    public boolean updateUserField(int userId, String columnName, String newValue) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        android.content.ContentValues values = new android.content.ContentValues();
        values.put(columnName, newValue);

        int rows = db.update(DatabaseHelper.TABLE_USERS, values,
                DatabaseHelper.COLUMN_USER_ID + "=?", new String[]{String.valueOf(userId)});
        db.close();
        return rows > 0;
    }

    public int checkUserLogin(String email, String password) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        int userId = -1;

        Cursor cursor = db.query(DatabaseHelper.TABLE_USERS,
                new String[]{DatabaseHelper.COLUMN_USER_ID},
                DatabaseHelper.COLUMN_USER_EMAIL + "=? AND " + DatabaseHelper.COLUMN_USER_PASSWORD + "=?",
                new String[]{email, password}, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            userId = cursor.getInt(0); // Lấy được ID nếu tìm thấy user
            cursor.close();
        }
        db.close();
        return userId;
    }

}