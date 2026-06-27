package com.example.application;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;
import com.example.application.adapters.OrderAdapter;
import com.example.application.database.DatabaseHelper;
import com.example.application.databinding.ActivityProfileBinding;
import com.example.application.models.Order;
import com.example.application.models.User;

import java.util.ArrayList;
import java.util.List;

public class ProfileActivity extends AppCompatActivity {

    private ActivityProfileBinding binding;
    private DatabaseHelper dbHelper;
    private OrderAdapter orderAdapter;
    private List<Order> orders = new ArrayList<>();
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);

        // Get user session
        SharedPreferences sharedPref = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        userId = sharedPref.getInt("userId", -1);

        if (userId == -1) {
            Toast.makeText(this, "Vui lòng đăng nhập trước", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(ProfileActivity.this, LoginActivity.class));
            finish();
            return;
        }

        // Setup bottom navigation tabs
        setupNavigation();

        // Load profile data
        loadProfileData();

        // Setup RecyclerView for Order History
        binding.rvOrderHistory.setLayoutManager(new LinearLayoutManager(this));
        orderAdapter = new OrderAdapter(orders);
        binding.rvOrderHistory.setAdapter(orderAdapter);

        // Load Order History
        loadOrderHistory();

        // Listeners
        binding.btnSaveProfile.setOnClickListener(v -> handleSaveProfile());
        binding.btnLogout.setOnClickListener(v -> handleLogout());
        binding.btnProfileBack.setOnClickListener(v -> finish());
    }

    private void setupNavigation() {
        binding.profileTabHome.setOnClickListener(v -> {
            startActivity(new Intent(ProfileActivity.this, MainActivity.class));
            finish();
        });

        binding.profileTabCart.setOnClickListener(v -> {
            startActivity(new Intent(ProfileActivity.this, CartActivity.class));
            finish();
        });

        binding.profileTabProfile.setOnClickListener(v -> {
            // Already here
        });
    }

    private void loadProfileData() {
        User user = dbHelper.getUserById(userId);
        if (user != null) {
            binding.edtProfileName.setText(user.getName());
            binding.edtProfilePhone.setText(user.getPhone());
            binding.txtProfileEmail.setText(user.getEmail());

            String avatarUrl = user.getAvatar();
            if (avatarUrl == null || avatarUrl.isEmpty() || avatarUrl.contains("fakestoreapi.com/img/81fPKd-2AYL")) {
                Glide.with(this)
                        .load(R.drawable.ic_user_avatar)
                        .circleCrop()
                        .into(binding.imgProfileAvatar);
            } else {
                Glide.with(this)
                        .load(avatarUrl)
                        .placeholder(R.drawable.ic_user_avatar)
                        .error(R.drawable.ic_user_avatar)
                        .circleCrop()
                        .into(binding.imgProfileAvatar);
            }
        }
    }

    private void handleSaveProfile() {
        String name = binding.edtProfileName.getText().toString().trim();
        String phone = binding.edtProfilePhone.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            binding.edtProfileName.setError("Vui lòng nhập họ tên");
            return;
        }

        if (TextUtils.isEmpty(phone)) {
            binding.edtProfilePhone.setError("Vui lòng nhập số điện thoại");
            return;
        }

        boolean success = dbHelper.updateUserProfile(userId, name, phone);
        if (success) {
            // Update cached username in shared preferences
            SharedPreferences sharedPref = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPref.edit();
            editor.putString("userName", name);
            editor.apply();

            Toast.makeText(this, "Cập nhật thông tin thành công!", Toast.LENGTH_SHORT).show();
            loadProfileData(); // reload
        } else {
            Toast.makeText(this, "Cập nhật thông tin thất bại", Toast.LENGTH_SHORT).show();
        }
    }

    private void handleLogout() {
        SharedPreferences sharedPref = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPref.edit();
        editor.clear();
        editor.apply();

        Toast.makeText(this, "Đã đăng xuất thành công", Toast.LENGTH_SHORT).show();
        
        Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void loadOrderHistory() {
        orders.clear();
        orders.addAll(dbHelper.getOrderHistory(userId));
        orderAdapter.notifyDataSetChanged();

        if (orders.isEmpty()) {
            binding.rvOrderHistory.setVisibility(View.GONE);
            binding.txtNoOrders.setVisibility(View.VISIBLE);
        } else {
            binding.rvOrderHistory.setVisibility(View.VISIBLE);
            binding.txtNoOrders.setVisibility(View.GONE);
        }
    }
}
