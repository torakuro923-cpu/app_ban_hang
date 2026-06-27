package com.example.application;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.application.database.DatabaseHelper;
import com.example.application.databinding.ActivityPaymentBinding;
import com.example.application.models.CartItem;
import com.example.application.models.User;

import java.util.List;

public class PaymentActivity extends AppCompatActivity {

    private ActivityPaymentBinding binding;
    private DatabaseHelper dbHelper;
    private int userId;
    private double totalAmount = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPaymentBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);

        // Get user session
        SharedPreferences sharedPref = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        userId = sharedPref.getInt("userId", -1);

        if (userId == -1) {
            Toast.makeText(this, "Vui lòng đăng nhập trước", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(PaymentActivity.this, LoginActivity.class));
            finish();
            return;
        }

        // Get total amount from intent
        totalAmount = getIntent().getDoubleExtra("total_amount", 0.0);
        binding.txtPaymentTotal.setText(com.example.application.utils.CurrencyFormatter.formatVND(totalAmount));

        // Pre-fill user phone number if available
        User user = dbHelper.getUserById(userId);
        if (user != null && !TextUtils.isEmpty(user.getPhone())) {
            binding.edtDeliveryPhone.setText(user.getPhone());
        }

        binding.btnPlaceOrder.setOnClickListener(v -> handlePlaceOrder());
        binding.btnPaymentBack.setOnClickListener(v -> finish());
    }

    private void handlePlaceOrder() {
        String address = binding.edtDeliveryAddress.getText().toString().trim();
        String phone = binding.edtDeliveryPhone.getText().toString().trim();

        if (TextUtils.isEmpty(address)) {
            binding.edtDeliveryAddress.setError("Vui lòng nhập địa chỉ giao hàng");
            return;
        }

        if (TextUtils.isEmpty(phone)) {
            binding.edtDeliveryPhone.setError("Vui lòng nhập số điện thoại");
            return;
        }

        List<CartItem> items = dbHelper.getCartItems(userId);
        if (items.isEmpty()) {
            Toast.makeText(this, "Giỏ hàng của bạn đang trống", Toast.LENGTH_SHORT).show();
            return;
        }

        String paymentMethod = "Thanh toán khi nhận hàng (COD)";
        if (binding.rbCard.isChecked()) {
            paymentMethod = "Thẻ tín dụng / Chuyển khoản";
        }

        boolean success = dbHelper.checkout(userId, address, paymentMethod, items, totalAmount);
        if (success) {
            showSuccessDialog();
        } else {
            Toast.makeText(this, "Đặt hàng thất bại, vui lòng thử lại", Toast.LENGTH_SHORT).show();
        }
    }

    private void showSuccessDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Đặt hàng thành công!");
        builder.setMessage("Cảm ơn bạn đã mua sắm! Đơn hàng của bạn đã được đặt và đang được xử lý.");
        builder.setCancelable(false);
        builder.setPositiveButton("Về trang chủ", (dialog, which) -> {
            dialog.dismiss();
            Intent intent = new Intent(PaymentActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
        builder.show();
    }
}
