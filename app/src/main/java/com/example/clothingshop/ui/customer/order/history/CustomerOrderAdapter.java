package com.example.clothingshop.ui.customer.order.history;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.clothingshop.databinding.ItemCustomerOrderBinding;
import com.example.clothingshop.domain.model.Order;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class CustomerOrderAdapter extends RecyclerView.Adapter<CustomerOrderAdapter.OrderViewHolder> {
    private List<Order> orders;
    private final OrderClickListener listener;
    private final CustomerOrderViewModel viewModel;

    public CustomerOrderAdapter(List<Order> orders, OrderClickListener listener, CustomerOrderViewModel viewModel) {
        this.orders = orders;
        this.listener = listener;
        this.viewModel = viewModel;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCustomerOrderBinding binding = ItemCustomerOrderBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new OrderViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orders.get(position);
        holder.bind(order);
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    public void updateOrders(List<Order> newOrders) {
        this.orders = newOrders;
        notifyDataSetChanged();
    }

    class OrderViewHolder extends RecyclerView.ViewHolder {
        private final ItemCustomerOrderBinding binding;

        OrderViewHolder(ItemCustomerOrderBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Order order) {
            binding.setOrder(order);
            binding.setViewModel(viewModel);
            binding.setClickListener(listener);
            
            // Format mã đơn hàng
            String orderId = order.getId();
            if (orderId != null && orderId.length() > 8) {
                orderId = "#" + orderId.substring(orderId.length() - 8).toUpperCase();
            }
            binding.tvOrderId.setText(orderId);
            
            // Format ngày đặt hàng
            if (order.getOrderDate() != null) {
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
                binding.tvOrderDate.setText(sdf.format(order.getOrderDate()));
            } else {
                binding.tvOrderDate.setText("N/A");
            }
            
            // Format tổng tiền
            if (order.getTotalAmount() != null) {
                String formattedTotal = String.format(Locale.getDefault(), "%,.0f %s", 
                        order.getTotalAmount().getAmount(), 
                        order.getTotalAmount().getCurrency());
                binding.tvTotal.setText(formattedTotal);
            } else {
                binding.tvTotal.setText("0 đ");
            }
            
            // Hiển thị trạng thái đơn hàng
            binding.tvStatus.setText(viewModel.getLocalizedStatus(order.getStatus()));
            
            // Đặt màu cho trạng thái
            int colorResId;
            switch (order.getStatus()) {
                case "Processing":
                    colorResId = android.R.color.holo_blue_dark;
                    break;
                case "Shipped":
                    colorResId = android.R.color.holo_orange_dark;
                    break;
                case "Completed":
                    colorResId = android.R.color.holo_green_dark;
                    break;
                case "Cancelled":
                    colorResId = android.R.color.holo_red_dark;
                    break;
                default:
                    colorResId = android.R.color.darker_gray;
                    break;
            }
            binding.tvStatus.setTextColor(binding.getRoot().getContext().getResources().getColor(colorResId));
            
            binding.executePendingBindings();
        }
    }

    public interface OrderClickListener {
        void onOrderClick(Order order);
    }
} 