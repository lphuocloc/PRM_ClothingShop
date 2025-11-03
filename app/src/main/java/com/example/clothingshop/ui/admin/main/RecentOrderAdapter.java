package com.example.clothingshop.ui.admin.main;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.clothingshop.R;
import com.example.clothingshop.domain.model.Order;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RecentOrderAdapter extends RecyclerView.Adapter<RecentOrderAdapter.OrderViewHolder> {

    private final List<Order> orders = new ArrayList<>();
    private final Context context;
    private final NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    private final OnOrderClickListener listener;

    public interface OnOrderClickListener {
        void onOrderClick(Order order);
    }

    public RecentOrderAdapter(Context context, OnOrderClickListener listener) {
        this.context = context;
        this.listener = listener;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_recent_order, parent, false);
        return new OrderViewHolder(view);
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

    public void setOrders(List<Order> orders) {
        this.orders.clear();
        if (orders != null) {
            this.orders.addAll(orders);
        }
        notifyDataSetChanged();
    }

    class OrderViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvOrderId;
        private final TextView tvOrderDate;
        private final TextView tvOrderTotal;
        private final TextView tvOrderStatus;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderId = itemView.findViewById(R.id.tvOrderId);
            tvOrderDate = itemView.findViewById(R.id.tvOrderDate);
            tvOrderTotal = itemView.findViewById(R.id.tvOrderTotal);
            tvOrderStatus = itemView.findViewById(R.id.tvOrderStatus);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    listener.onOrderClick(orders.get(position));
                }
            });
        }

        public void bind(Order order) {
            tvOrderId.setText("#" + order.getId());
            if (order.getOrderDate() != null) {
                tvOrderDate.setText(dateFormat.format(order.getOrderDate()));
            } else {
                tvOrderDate.setText("N/A");
            }
            if (order.getTotalAmount() != null && order.getTotalAmount().getAmount() != null) {
                tvOrderTotal.setText(currencyFormat.format(order.getTotalAmount().getAmount()));
            } else {
                tvOrderTotal.setText(currencyFormat.format(0));
            }
            tvOrderStatus.setText(getStatusText(order.getStatus()));
            
            int statusColor = getStatusColor(order.getStatus());
            tvOrderStatus.setTextColor(context.getColor(statusColor));
        }
        
        private String getStatusText(String status) {
            if (status == null) return "Không xác định";
            
            switch (status.toLowerCase()) {
                case "pending": return "Chờ xử lý";
                case "processing": return "Đang xử lý";
                case "shipped": return "Đang giao";
                case "completed": return "Hoàn thành";
                case "cancelled": return "Đã hủy";
                default: return "Không xác định";
            }
        }
        
        private int getStatusColor(String status) {
            if (status == null) return R.color.text_secondary;
            
            switch (status.toLowerCase()) {
                case "pending": return R.color.pending_color;
                case "processing": return R.color.processing_color;
                case "shipped": return R.color.shipped_color;
                case "completed": return R.color.completed_color;
                case "cancelled": return R.color.cancelled_color;
                default: return R.color.text_secondary;
            }
        }
    }
} 