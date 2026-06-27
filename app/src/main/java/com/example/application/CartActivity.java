package com.example.application;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.application.adapters.CartAdapter;
import com.example.application.database.DatabaseHelper;
import com.example.application.databinding.ActivityCartBinding;
import com.example.application.models.CartItem;

import java.util.ArrayList;
import java.util.List;

public class CartActivity extends AppCompatActivity implements CartAdapter.OnCartItemInteractionListener {

    private ActivityCartBinding binding;
    private DatabaseHelper dbHelper;
    private CartAdapter cartAdapter;
    private List<CartItem> cartItems = new ArrayList<>();
    private int userId;
    private double totalAmount = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCartBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);

        // Get user session
        SharedPreferences sharedPref = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        userId = sharedPref.getInt("userId", -1);

        if (userId == -1) {
            Toast.makeText(this, "Vui lòng đăng nhập trước", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(CartActivity.this, LoginActivity.class));
            finish();
            return;
        }

        // Setup RecyclerView
        binding.rvCartItems.setLayoutManager(new LinearLayoutManager(this));
        cartAdapter = new CartAdapter(cartItems, this);
        binding.rvCartItems.setAdapter(cartAdapter);

        // Setup Navigation Tabs
        setupNavigation();

        // Load Cart Items from SQLite
        loadCartItems();

        binding.btnCheckout.setOnClickListener(v -> {
            if (cartItems.isEmpty()) {
                Toast.makeText(this, "Giỏ hàng của bạn đang trống", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(CartActivity.this, PaymentActivity.class);
            intent.putExtra("total_amount", totalAmount);
            startActivity(intent);
        });

        binding.btnShopNow.setOnClickListener(v -> {
            startActivity(new Intent(CartActivity.this, MainActivity.class));
            finish();
        });

        binding.btnCartBack.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCartItems();
    }

    private void setupNavigation() {
        binding.cartTabHome.setOnClickListener(v -> {
            startActivity(new Intent(CartActivity.this, MainActivity.class));
            finish();
        });

        binding.cartTabCart.setOnClickListener(v -> {
            // Already here
        });

        binding.cartTabProfile.setOnClickListener(v -> {
            startActivity(new Intent(CartActivity.this, ProfileActivity.class));
            finish();
        });
    }

    private void loadCartItems() {
        cartItems.clear();
        cartItems.addAll(dbHelper.getCartItems(userId));
        cartAdapter.notifyDataSetChanged();

        calculateTotal();

        if (cartItems.isEmpty()) {
            binding.rvCartItems.setVisibility(View.GONE);
            binding.checkoutBar.setVisibility(View.GONE);
            binding.layoutEmptyCart.setVisibility(View.VISIBLE);
        } else {
            binding.rvCartItems.setVisibility(View.VISIBLE);
            binding.checkoutBar.setVisibility(View.VISIBLE);
            binding.layoutEmptyCart.setVisibility(View.GONE);
        }
    }

    private void calculateTotal() {
        totalAmount = 0.0;
        for (CartItem item : cartItems) {
            totalAmount += item.getProductPrice() * item.getQuantity();
        }
        binding.txtCartTotal.setText(com.example.application.utils.CurrencyFormatter.formatVND(totalAmount));
    }

    @Override
    public void onQuantityChanged(CartItem item, int newQty) {
        dbHelper.updateCartQuantity(item.getId(), newQty);
        loadCartItems();
    }

    @Override
    public void onDeleteItem(CartItem item) {
        dbHelper.deleteCartItem(item.getId());
        loadCartItems();
        Toast.makeText(this, "Đã xóa sản phẩm khỏi giỏ hàng", Toast.LENGTH_SHORT).show();
    }
}
