package com.example.application;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;
import com.example.application.adapters.CategoryAdapter;
import com.example.application.adapters.ProductAdapter;
import com.example.application.api.ApiClient;
import com.example.application.api.ApiService;
import com.example.application.database.DatabaseHelper;
import com.example.application.databinding.ActivityMainBinding;
import com.example.application.models.Product;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity implements CategoryAdapter.OnCategoryClickListener, ProductAdapter.OnProductClickListener {

    private ActivityMainBinding binding;
    private DatabaseHelper dbHelper;
    private ApiService apiService;
    private List<Product> allProducts = new ArrayList<>();
    private List<String> categories = new ArrayList<>();
    private ProductAdapter productAdapter;
    private CategoryAdapter categoryAdapter;
    private int userId;
    private String selectedCategory = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);
        apiService = ApiClient.getApiService();

        // Check login session
        SharedPreferences sharedPref = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        userId = sharedPref.getInt("userId", -1);
        String userName = sharedPref.getString("userName", "Khách");
        binding.txtWelcome.setText("Xin chào, " + userName + "!");

        // Setup bottom nav listeners
        setupNavigation();

        // Setup RecyclerViews
        setupRecyclerViews();

        // Fetch categories and products
        loadCategories();
        loadProducts();

        // Setup Search filtering
        setupSearch();

        // Set Banner Image
        Glide.with(this)
                .load(R.drawable.promo_banner)
                .into(binding.imgPromoBanner);

        binding.txtClearCategory.setOnClickListener(v -> {
            selectedCategory = "";
            binding.txtClearCategory.setVisibility(View.GONE);
            categoryAdapter.setSelectedCategory("");
            filterProducts();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Update welcome message in case name changed
        SharedPreferences sharedPref = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        String userName = sharedPref.getString("userName", "Khách");
        binding.txtWelcome.setText("Xin chào, " + userName + "!");
    }

    private void setupNavigation() {
        binding.tabHome.setOnClickListener(v -> {
            // Already on home
        });

        binding.tabCart.setOnClickListener(v -> {
            if (userId == -1) {
                Toast.makeText(this, "Vui lòng đăng nhập để xem giỏ hàng", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(MainActivity.this, LoginActivity.class));
            } else {
                startActivity(new Intent(MainActivity.this, CartActivity.class));
            }
        });

        binding.tabProfile.setOnClickListener(v -> {
            if (userId == -1) {
                Toast.makeText(this, "Vui lòng đăng nhập để xem hồ sơ", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(MainActivity.this, LoginActivity.class));
            } else {
                startActivity(new Intent(MainActivity.this, ProfileActivity.class));
            }
        });
    }

    private void setupRecyclerViews() {
        // Horizontal categories layout
        binding.rvCategories.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        categoryAdapter = new CategoryAdapter(categories, this);
        binding.rvCategories.setAdapter(categoryAdapter);

        // Grid products layout (2 columns)
        binding.rvProducts.setLayoutManager(new GridLayoutManager(this, 2));
        productAdapter = new ProductAdapter(new ArrayList<>(), this);
        binding.rvProducts.setAdapter(productAdapter);
    }

    private void loadCategories() {
        apiService.getCategories().enqueue(new Callback<List<String>>() {
            @Override
            public void onResponse(Call<List<String>> call, Response<List<String>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    categories.clear();
                    categories.addAll(response.body());
                    categoryAdapter.notifyDataSetChanged();
                } else {
                    loadCategoriesOffline();
                }
            }

            @Override
            public void onFailure(Call<List<String>> call, Throwable t) {
                loadCategoriesOffline();
            }
        });
    }

    private void loadCategoriesOffline() {
        // Extract unique categories from cached products
        List<Product> cached = dbHelper.getCachedProducts();
        List<String> offlineCats = new ArrayList<>();
        for (Product p : cached) {
            if (!offlineCats.contains(p.getCategory())) {
                offlineCats.add(p.getCategory());
            }
        }
        if (!offlineCats.isEmpty()) {
            categories.clear();
            categories.addAll(offlineCats);
            categoryAdapter.notifyDataSetChanged();
        }
    }

    private void loadProducts() {
        apiService.getProducts().enqueue(new Callback<List<Product>>() {
            @Override
            public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    allProducts.clear();
                    allProducts.addAll(response.body());
                    productAdapter.updateList(allProducts);

                    // Cache to SQLite in the background
                    dbHelper.cacheProducts(allProducts);
                } else {
                    loadProductsOffline();
                }
            }

            @Override
            public void onFailure(Call<List<Product>> call, Throwable t) {
                loadProductsOffline();
                Toast.makeText(MainActivity.this, "Chế độ ngoại tuyến: Đã tải dữ liệu từ bộ nhớ đệm", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadProductsOffline() {
        allProducts.clear();
        allProducts.addAll(dbHelper.getCachedProducts());
        productAdapter.updateList(allProducts);
    }

    private void setupSearch() {
        binding.edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterProducts();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void filterProducts() {
        String query = binding.edtSearch.getText().toString().trim().toLowerCase();
        List<Product> filtered = new ArrayList<>();

        for (Product product : allProducts) {
            boolean matchesCategory = selectedCategory.isEmpty() || product.getCategory().equalsIgnoreCase(selectedCategory);
            boolean matchesSearch = query.isEmpty() || 
                    product.getTitle().toLowerCase().contains(query) || 
                    product.getDescription().toLowerCase().contains(query);

            if (matchesCategory && matchesSearch) {
                filtered.add(product);
            }
        }
        productAdapter.updateList(filtered);
    }

    @Override
    public void onCategoryClick(String category) {
        if (selectedCategory.equals(category)) {
            selectedCategory = "";
            binding.txtClearCategory.setVisibility(View.GONE);
        } else {
            selectedCategory = category;
            binding.txtClearCategory.setVisibility(View.VISIBLE);
        }
        categoryAdapter.setSelectedCategory(selectedCategory);
        filterProducts();
    }

    @Override
    public void onProductClick(Product product) {
        Intent intent = new Intent(MainActivity.this, ProductDetailActivity.class);
        intent.putExtra("product_id", product.getId());
        intent.putExtra("product_title", product.getTitle());
        intent.putExtra("product_price", product.getPrice());
        intent.putExtra("product_image", product.getImage());
        intent.putExtra("product_description", product.getDescription());
        intent.putExtra("product_category", product.getCategory());
        startActivity(intent);
    }
}
