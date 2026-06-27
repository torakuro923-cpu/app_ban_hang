package com.example.application;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.application.database.DatabaseHelper;
import com.example.application.databinding.ActivityProductDetailBinding;

public class ProductDetailActivity extends AppCompatActivity {

    private ActivityProductDetailBinding binding;
    private DatabaseHelper dbHelper;
    private int productId;
    private String productTitle;
    private double productPrice;
    private String productImage;
    private String productDescription;
    private String productCategory;
    private int quantity = 1;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProductDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);

        // Get user session
        SharedPreferences sharedPref = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        userId = sharedPref.getInt("userId", -1);

        // Get Intent Extras
        Intent intent = getIntent();
        if (intent != null) {
            productId = intent.getIntExtra("product_id", -1);
            productTitle = intent.getStringExtra("product_title");
            productPrice = intent.getDoubleExtra("product_price", 0.0);
            productImage = intent.getStringExtra("product_image");
            productDescription = intent.getStringExtra("product_description");
            productCategory = intent.getStringExtra("product_category");
        }

        // Bind data
        binding.txtDetailTitle.setText(productTitle);
        binding.txtDetailPrice.setText(com.example.application.utils.CurrencyFormatter.formatVND(productPrice));
        binding.txtDetailDescription.setText(productDescription);
        String displayCategory = productCategory;
        if (productCategory != null) {
            if (productCategory.equalsIgnoreCase("electronics")) {
                displayCategory = "Điện tử";
            } else if (productCategory.equalsIgnoreCase("jewelery")) {
                displayCategory = "Trang sức";
            } else if (productCategory.equalsIgnoreCase("men's clothing")) {
                displayCategory = "Thời trang nam";
            } else if (productCategory.equalsIgnoreCase("women's clothing")) {
                displayCategory = "Thời trang nữ";
            }
        }
        binding.txtDetailCategory.setText(displayCategory);

        Glide.with(this)
                .load(productImage)
                .placeholder(R.drawable.ic_compass)
                .into(binding.imgDetailProduct);

        // Quantity selector listeners
        binding.btnPlus.setOnClickListener(v -> {
            quantity++;
            binding.txtQty.setText(String.valueOf(quantity));
        });

        binding.btnMinus.setOnClickListener(v -> {
            if (quantity > 1) {
                quantity--;
                binding.txtQty.setText(String.valueOf(quantity));
            }
        });

        // Add to Cart
        binding.btnAddToCart.setOnClickListener(v -> {
            if (userId == -1) {
                Toast.makeText(this, "Vui lòng đăng nhập để thêm sản phẩm vào giỏ hàng", Toast.LENGTH_SHORT).show();
                Intent loginIntent = new Intent(ProductDetailActivity.this, LoginActivity.class);
                startActivity(loginIntent);
                return;
            }

            boolean success = dbHelper.addToCart(userId, productId, productTitle, productPrice, productImage, quantity);
            if (success) {
                Toast.makeText(this, "Đã thêm vào giỏ hàng!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Thêm vào giỏ hàng thất bại", Toast.LENGTH_SHORT).show();
            }
        });

        // Back action
        binding.btnBack.setOnClickListener(v -> finish());
    }
}
