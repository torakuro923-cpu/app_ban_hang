package com.example.application;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.application.database.DatabaseHelper;
import com.example.application.databinding.ActivityRegisterBinding;

public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);

        binding.btnRegister.setOnClickListener(v -> handleRegister());

        binding.txtLoginLink.setOnClickListener(v -> finish());
    }

    private void handleRegister() {
        String name = binding.edtRegName.getText().toString().trim();
        String email = binding.edtRegEmail.getText().toString().trim();
        String phone = binding.edtRegPhone.getText().toString().trim();
        String password = binding.edtRegPassword.getText().toString().trim();
        String confirmPassword = binding.edtRegConfirmPassword.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            binding.edtRegName.setError("Vui lòng nhập Họ và tên");
            return;
        }

        if (TextUtils.isEmpty(email)) {
            binding.edtRegEmail.setError("Vui lòng nhập Email");
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.edtRegEmail.setError("Email không hợp lệ");
            return;
        }

        if (TextUtils.isEmpty(phone)) {
            binding.edtRegPhone.setError("Vui lòng nhập Số điện thoại");
            return;
        }

        if (TextUtils.isEmpty(password)) {
            binding.edtRegPassword.setError("Vui lòng nhập mật khẩu");
            return;
        }

        if (password.length() < 6) {
            binding.edtRegPassword.setError("Mật khẩu phải từ 6 ký tự trở lên");
            return;
        }

        if (!password.equals(confirmPassword)) {
            binding.edtRegConfirmPassword.setError("Mật khẩu xác nhận không khớp");
            return;
        }

        if (dbHelper.checkEmailExists(email)) {
            Toast.makeText(this, "Email này đã được đăng ký!", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean success = dbHelper.registerUser(name, email, phone, password);
        if (success) {
            Toast.makeText(this, "Đăng ký tài khoản thành công!", Toast.LENGTH_SHORT).show();
            finish(); // back to login screen
        } else {
            Toast.makeText(this, "Đăng ký thất bại, vui lòng thử lại", Toast.LENGTH_SHORT).show();
        }
    }
}
