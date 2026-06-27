package com.example.application.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.application.R;
import com.example.application.databinding.ItemCategoryBinding;

import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {

    private final List<String> categories;
    private final OnCategoryClickListener listener;
    private String selectedCategory = "";

    public interface OnCategoryClickListener {
        void onCategoryClick(String category);
    }

    public CategoryAdapter(List<String> categories, OnCategoryClickListener listener) {
        this.categories = categories;
        this.listener = listener;
    }

    public void setSelectedCategory(String category) {
        this.selectedCategory = category;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCategoryBinding binding = ItemCategoryBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new CategoryViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        String category = categories.get(position);
        
        String displayCategory = category;
        if (category.equalsIgnoreCase("electronics")) {
            displayCategory = "Điện tử";
        } else if (category.equalsIgnoreCase("jewelery")) {
            displayCategory = "Trang sức";
        } else if (category.equalsIgnoreCase("men's clothing")) {
            displayCategory = "Thời trang nam";
        } else if (category.equalsIgnoreCase("women's clothing")) {
            displayCategory = "Thời trang nữ";
        } else if (category.length() > 0) {
            displayCategory = category.substring(0, 1).toUpperCase() + category.substring(1);
        }
        holder.binding.txtCategoryName.setText(displayCategory);

        if (category.equals(selectedCategory)) {
            holder.binding.cardCategory.setCardBackgroundColor(Color.parseColor("#FF6200EE")); // purple_500
            holder.binding.txtCategoryName.setTextColor(Color.WHITE);
        } else {
            holder.binding.cardCategory.setCardBackgroundColor(Color.parseColor("#F5F5F5"));
            holder.binding.txtCategoryName.setTextColor(Color.parseColor("#333333"));
        }

        holder.itemView.setOnClickListener(v -> {
            int currentPosition = holder.getAdapterPosition();
            if (currentPosition != RecyclerView.NO_POSITION) {
                listener.onCategoryClick(category);
            }
        });
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    static class CategoryViewHolder extends RecyclerView.ViewHolder {
        ItemCategoryBinding binding;

        public CategoryViewHolder(ItemCategoryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
