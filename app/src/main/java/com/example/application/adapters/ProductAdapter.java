package com.example.application.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.application.R;
import com.example.application.databinding.ItemProductBinding;
import com.example.application.models.Product;

import java.util.List;
import java.util.Locale;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private final List<Product> products;
    private final OnProductClickListener listener;

    public interface OnProductClickListener {
        void onProductClick(Product product);
    }

    public ProductAdapter(List<Product> products, OnProductClickListener listener) {
        this.products = products;
        this.listener = listener;
    }

    public void updateList(List<Product> newList) {
        this.products.clear();
        this.products.addAll(newList);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemProductBinding binding = ItemProductBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ProductViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = products.get(position);

        holder.binding.txtProductTitle.setText(product.getTitle());
        String displayCategory = product.getCategory();
        if (displayCategory != null) {
            if (displayCategory.equalsIgnoreCase("electronics")) {
                displayCategory = "Điện tử";
            } else if (displayCategory.equalsIgnoreCase("jewelery")) {
                displayCategory = "Trang sức";
            } else if (displayCategory.equalsIgnoreCase("men's clothing")) {
                displayCategory = "Thời trang nam";
            } else if (displayCategory.equalsIgnoreCase("women's clothing")) {
                displayCategory = "Thời trang nữ";
            }
        }
        holder.binding.txtProductCategory.setText(displayCategory);
        holder.binding.txtProductPrice.setText(com.example.application.utils.CurrencyFormatter.formatVND(product.getPrice()));

        if (product.getRating() != null) {
            holder.binding.txtProductRating.setText(String.valueOf(product.getRating().getRate()));
        } else {
            holder.binding.txtProductRating.setText("4.5"); // default mock rating
        }

        Glide.with(holder.itemView.getContext())
                .load(product.getImage())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image)
                .into(holder.binding.imgProduct);

        holder.itemView.setOnClickListener(v -> {
            int currentPosition = holder.getAdapterPosition();
            if (currentPosition != RecyclerView.NO_POSITION) {
                listener.onProductClick(products.get(currentPosition));
            }
        });
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    static class ProductViewHolder extends RecyclerView.ViewHolder {
        ItemProductBinding binding;

        public ProductViewHolder(ItemProductBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
