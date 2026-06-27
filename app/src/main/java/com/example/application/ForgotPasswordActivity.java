package com.example.application;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.application.database.DatabaseHelper;
import com.example.application.databinding.ActivityForgotPasswordBinding;

public class ForgotPasswordActivity extends AppCompatActivity {

    private ActivityForgotPasswordBinding binding;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityForgotPasswordBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);

        binding.btnResetPassword.setOnClickListener(v -> handleResetPassword());

        binding.txtBackToLogin.setOnClickListener(v -> finish());
    }

    private void handleResetPassword() {
        String email = binding.edtForgotEmail.getText().toString().trim();
        String newPassword = binding.edtForgotNewPassword.getText().toString().trim();
        String confirmPassword = binding.edtForgotConfirmPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            binding.edtForgotEmail.setError("Vui lòng nhập Email");
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.edtForgotEmail.setError("Email không hợp lệ");
            return;
        }

        if (TextUtils.isEmpty(newPassword)) {
            binding.edtForgotNewPassword.setError("Vui lòng nhập mật khẩu mới");
            return;
        }

        if (newPassword.length() < 6) {
            binding.edtForgotNewPassword.setError("Mật khẩu phải từ 6 ký tự trở lên");
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            binding.edtForgotConfirmPassword.setError("Mật khẩu xác nhận không khớp");
            return;
        }

        if (!dbHelper.checkEmailExists(email)) {
            Toast.makeText(this, "Email này chưa được đăng ký", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean success = dbHelper.resetPassword(email, newPassword);
        if (success) {
            Toast.makeText(this, "Đặt lại mật khẩu thành công!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Đặt lại mật khẩu thất bại, vui lòng thử lại", Toast.LENGTH_SHORT).show();
        }
    }
}
