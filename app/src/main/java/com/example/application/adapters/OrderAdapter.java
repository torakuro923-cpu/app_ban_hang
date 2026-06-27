package com.example.application.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.application.databinding.ItemOrderBinding;
import com.example.application.models.Order;

import java.util.List;
import java.util.Locale;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    private final List<Order> orders;

    public OrderAdapter(List<Order> orders) {
        this.orders = orders;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemOrderBinding binding = ItemOrderBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new OrderViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orders.get(position);

        holder.binding.txtOrderId.setText(String.format(Locale.US, "Đơn hàng #%d", order.getId()));
        String statusVi = order.getStatus();
        if ("Completed".equalsIgnoreCase(statusVi)) {
            statusVi = "Hoàn thành";
        } else if ("Pending".equalsIgnoreCase(statusVi)) {
            statusVi = "Chờ xử lý";
        }
        holder.binding.txtOrderStatus.setText(statusVi);
        holder.binding.txtOrderDate.setText(order.getDate());
        holder.binding.txtOrderAddress.setText(String.format("Địa chỉ: %s", order.getAddress()));
        
        String methodVi = order.getPaymentMethod();
        if ("COD".equalsIgnoreCase(methodVi)) {
            methodVi = "COD";
        } else if ("Card".equalsIgnoreCase(methodVi)) {
            methodVi = "Thẻ / Chuyển khoản";
        }
        holder.binding.txtOrderPaymentMethod.setText(String.format("Thanh toán: %s", methodVi));
        holder.binding.txtOrderTotal.setText(String.format("Tổng cộng: %s", com.example.application.utils.CurrencyFormatter.formatVND(order.getTotalAmount())));
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    static class OrderViewHolder extends RecyclerView.ViewHolder {
        ItemOrderBinding binding;

        public OrderViewHolder(ItemOrderBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
