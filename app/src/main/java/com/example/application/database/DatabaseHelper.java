package com.example.application.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.example.application.models.CartItem;
import com.example.application.models.Order;
import com.example.application.models.OrderDetail;
import com.example.application.models.Product;
import com.example.application.models.User;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "ShopDB.db";
    private static final int DATABASE_VERSION = 2;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create Users table
        db.execSQL("CREATE TABLE Users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "email TEXT UNIQUE NOT NULL, " +
                "phone TEXT, " +
                "password TEXT NOT NULL, " +
                "avatar TEXT)");

        // Create Products table (to cache FakeStoreAPI products for offline/search support)
        db.execSQL("CREATE TABLE Products (" +
                "id INTEGER PRIMARY KEY, " +
                "title TEXT NOT NULL, " +
                "price REAL NOT NULL, " +
                "image TEXT, " +
                "description TEXT, " +
                "category TEXT)");

        // Create Cart table
        db.execSQL("CREATE TABLE Cart (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "userId INTEGER, " +
                "productId INTEGER, " +
                "productTitle TEXT, " +
                "productPrice REAL, " +
                "productImage TEXT, " +
                "quantity INTEGER DEFAULT 1)");

        // Create Orders table
        db.execSQL("CREATE TABLE Orders (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "userId INTEGER, " +
                "date TEXT, " +
                "totalAmount REAL, " +
                "status TEXT, " +
                "address TEXT, " +
                "paymentMethod TEXT)");

        // Create OrderDetails table
        db.execSQL("CREATE TABLE OrderDetails (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "orderId INTEGER, " +
                "productId INTEGER, " +
                "productTitle TEXT, " +
                "quantity INTEGER, " +
                "price REAL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS OrderDetails");
        db.execSQL("DROP TABLE IF EXISTS Orders");
        db.execSQL("DROP TABLE IF EXISTS Cart");
        db.execSQL("DROP TABLE IF EXISTS Products");
        db.execSQL("DROP TABLE IF EXISTS Users");
        onCreate(db);
    }

    // ==========================================
    // USER OPERATIONS
    // ==========================================

    public boolean registerUser(String name, String email, String phone, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("email", email);
        cv.put("phone", phone);
        cv.put("password", password);
        cv.put("avatar", "https://fakestoreapi.com/img/81fPKd-2AYL._AC_SL1500_.jpg"); // default mock avatar
        
        long result = db.insert("Users", null, cv);
        return result != -1;
    }

    public boolean checkEmailExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id FROM Users WHERE email = ?", new String[]{email});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public User checkLogin(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM Users WHERE email = ? AND password = ?", new String[]{email, password});
        User user = null;
        if (cursor.moveToFirst()) {
            user = new User(
                    cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                    cursor.getString(cursor.getColumnIndexOrThrow("name")),
                    cursor.getString(cursor.getColumnIndexOrThrow("email")),
                    cursor.getString(cursor.getColumnIndexOrThrow("phone")),
                    cursor.getString(cursor.getColumnIndexOrThrow("password")),
                    cursor.getString(cursor.getColumnIndexOrThrow("avatar"))
            );
        }
        cursor.close();
        return user;
    }

    public User getUserById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM Users WHERE id = ?", new String[]{String.valueOf(id)});
        User user = null;
        if (cursor.moveToFirst()) {
            user = new User(
                    cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                    cursor.getString(cursor.getColumnIndexOrThrow("name")),
                    cursor.getString(cursor.getColumnIndexOrThrow("email")),
                    cursor.getString(cursor.getColumnIndexOrThrow("phone")),
                    cursor.getString(cursor.getColumnIndexOrThrow("password")),
                    cursor.getString(cursor.getColumnIndexOrThrow("avatar"))
            );
        }
        cursor.close();
        return user;
    }

    public boolean updateUserProfile(int id, String name, String phone) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("phone", phone);
        int rows = db.update("Users", cv, "id = ?", new String[]{String.valueOf(id)});
        return rows > 0;
    }

    public boolean resetPassword(String email, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("password", newPassword);
        int rows = db.update("Users", cv, "email = ?", new String[]{email});
        return rows > 0;
    }

    // ==========================================
    // PRODUCT CACHE OPERATIONS
    // ==========================================

    public void cacheProducts(List<Product> products) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            for (Product product : products) {
                ContentValues cv = new ContentValues();
                cv.put("id", product.getId());
                cv.put("title", product.getTitle());
                cv.put("price", product.getPrice());
                cv.put("image", product.getImage());
                cv.put("description", product.getDescription());
                cv.put("category", product.getCategory());
                // Insert or replace in case product details change
                db.insertWithOnConflict("Products", null, cv, SQLiteDatabase.CONFLICT_REPLACE);
            }
            db.setTransactionSuccessful();
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error caching products: " + e.getMessage());
        } finally {
            db.endTransaction();
        }
    }

    public List<Product> getCachedProducts() {
        List<Product> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM Products", null);
        if (cursor.moveToFirst()) {
            do {
                Product p = new Product();
                p.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
                p.setTitle(cursor.getString(cursor.getColumnIndexOrThrow("title")));
                p.setPrice(cursor.getDouble(cursor.getColumnIndexOrThrow("price")));
                p.setImage(cursor.getString(cursor.getColumnIndexOrThrow("image")));
                p.setDescription(cursor.getString(cursor.getColumnIndexOrThrow("description")));
                p.setCategory(cursor.getString(cursor.getColumnIndexOrThrow("category")));
                list.add(p);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public List<Product> searchProducts(String query) {
        List<Product> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM Products WHERE title LIKE ? OR description LIKE ?", 
                new String[]{"%" + query + "%", "%" + query + "%"});
        if (cursor.moveToFirst()) {
            do {
                Product p = new Product();
                p.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
                p.setTitle(cursor.getString(cursor.getColumnIndexOrThrow("title")));
                p.setPrice(cursor.getDouble(cursor.getColumnIndexOrThrow("price")));
                p.setImage(cursor.getString(cursor.getColumnIndexOrThrow("image")));
                p.setDescription(cursor.getString(cursor.getColumnIndexOrThrow("description")));
                p.setCategory(cursor.getString(cursor.getColumnIndexOrThrow("category")));
                list.add(p);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public List<Product> getCachedProductsByCategory(String category) {
        List<Product> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM Products WHERE category = ?", new String[]{category});
        if (cursor.moveToFirst()) {
            do {
                Product p = new Product();
                p.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
                p.setTitle(cursor.getString(cursor.getColumnIndexOrThrow("title")));
                p.setPrice(cursor.getDouble(cursor.getColumnIndexOrThrow("price")));
                p.setImage(cursor.getString(cursor.getColumnIndexOrThrow("image")));
                p.setDescription(cursor.getString(cursor.getColumnIndexOrThrow("description")));
                p.setCategory(cursor.getString(cursor.getColumnIndexOrThrow("category")));
                list.add(p);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    // ==========================================
    // CART OPERATIONS
    // ==========================================

    public boolean addToCart(int userId, int productId, String title, double price, String image, int quantity) {
        SQLiteDatabase db = this.getWritableDatabase();
        
        // Check if item already exists in cart for this user
        Cursor cursor = db.rawQuery("SELECT id, quantity FROM Cart WHERE userId = ? AND productId = ?",
                new String[]{String.valueOf(userId), String.valueOf(productId)});
        
        long result;
        if (cursor.moveToFirst()) {
            int cartId = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
            int currentQty = cursor.getInt(cursor.getColumnIndexOrThrow("quantity"));
            ContentValues cv = new ContentValues();
            cv.put("quantity", currentQty + quantity);
            result = db.update("Cart", cv, "id = ?", new String[]{String.valueOf(cartId)});
        } else {
            ContentValues cv = new ContentValues();
            cv.put("userId", userId);
            cv.put("productId", productId);
            cv.put("productTitle", title);
            cv.put("productPrice", price);
            cv.put("productImage", image);
            cv.put("quantity", quantity);
            result = db.insert("Cart", null, cv);
        }
        cursor.close();
        return result != -1;
    }

    public List<CartItem> getCartItems(int userId) {
        List<CartItem> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM Cart WHERE userId = ?", new String[]{String.valueOf(userId)});
        if (cursor.moveToFirst()) {
            do {
                CartItem item = new CartItem(
                        cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("userId")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("productId")),
                        cursor.getString(cursor.getColumnIndexOrThrow("productTitle")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("productPrice")),
                        cursor.getString(cursor.getColumnIndexOrThrow("productImage")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("quantity"))
                );
                list.add(item);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public boolean updateCartQuantity(int cartId, int quantity) {
        SQLiteDatabase db = this.getWritableDatabase();
        if (quantity <= 0) {
            return db.delete("Cart", "id = ?", new String[]{String.valueOf(cartId)}) > 0;
        }
        ContentValues cv = new ContentValues();
        cv.put("quantity", quantity);
        return db.update("Cart", cv, "id = ?", new String[]{String.valueOf(cartId)}) > 0;
    }

    public boolean deleteCartItem(int cartId) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete("Cart", "id = ?", new String[]{String.valueOf(cartId)}) > 0;
    }

    public void clearCart(int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("Cart", "userId = ?", new String[]{String.valueOf(userId)});
    }

    // ==========================================
    // ORDER OPERATIONS
    // ==========================================

    public boolean checkout(int userId, String address, String paymentMethod, List<CartItem> items, double totalAmount) {
        if (items == null || items.isEmpty()) return false;
        
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            // 1. Insert into Orders table
            ContentValues orderCv = new ContentValues();
            orderCv.put("userId", userId);
            
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            String currentDate = sdf.format(new Date());
            orderCv.put("date", currentDate);
            
            orderCv.put("totalAmount", totalAmount);
            orderCv.put("status", "Completed");
            orderCv.put("address", address);
            orderCv.put("paymentMethod", paymentMethod);
            
            long orderId = db.insert("Orders", null, orderCv);
            if (orderId == -1) {
                return false;
            }

            // 2. Insert into OrderDetails table
            for (CartItem item : items) {
                ContentValues detailCv = new ContentValues();
                detailCv.put("orderId", orderId);
                detailCv.put("productId", item.getProductId());
                detailCv.put("productTitle", item.getProductTitle());
                detailCv.put("quantity", item.getQuantity());
                detailCv.put("price", item.getProductPrice());
                
                long detailId = db.insert("OrderDetails", null, detailCv);
                if (detailId == -1) {
                    return false;
                }
            }

            // 3. Clear shopping cart
            db.delete("Cart", "userId = ?", new String[]{String.valueOf(userId)});

            db.setTransactionSuccessful();
            return true;
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Checkout transaction failed: " + e.getMessage());
            return false;
        } finally {
            db.endTransaction();
        }
    }

    public List<Order> getOrderHistory(int userId) {
        List<Order> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM Orders WHERE userId = ? ORDER BY id DESC", new String[]{String.valueOf(userId)});
        if (cursor.moveToFirst()) {
            do {
                Order order = new Order();
                order.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
                order.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow("userId")));
                order.setStringDate(cursor.getString(cursor.getColumnIndexOrThrow("date")));
                order.setTotalAmount(cursor.getDouble(cursor.getColumnIndexOrThrow("totalAmount")));
                order.setStatus(cursor.getString(cursor.getColumnIndexOrThrow("status")));
                order.setAddress(cursor.getString(cursor.getColumnIndexOrThrow("address")));
                order.setPaymentMethod(cursor.getString(cursor.getColumnIndexOrThrow("paymentMethod")));
                list.add(order);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }
}
