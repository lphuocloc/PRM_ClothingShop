package com.example.clothingshop.ui.employee.order.list;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.clothingshop.R;
import com.example.clothingshop.databinding.ItemEmployeeOrderBinding;
import com.example.clothingshop.domain.model.Order;
import com.example.clothingshop.ui.employee.order.detail.EmployeeOrderDetailActivity;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class EmployeeOrderAdapter extends RecyclerView.Adapter<EmployeeOrderAdapter.OrderViewHolder> {
    
    private final List<Order> orders = new ArrayList<>();
    private final Context context;
    private final OrderActionListener actionListener;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
    private final NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
    
    public interface OrderActionListener {
        void onUpdateStatusClicked(Order order);
    }
    
    public EmployeeOrderAdapter(Context context, OrderActionListener listener) {
        this.context = context;
        this.actionListener = listener;
    }
    
    public void setOrders(List<Order> newOrders) {
        orders.clear();
        if (newOrders != null) {
            orders.addAll(newOrders);
        }
        notifyDataSetChanged();
    }
    
    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemEmployeeOrderBinding binding = ItemEmployeeOrderBinding.inflate(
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
    
    class OrderViewHolder extends RecyclerView.ViewHolder {
        private final ItemEmployeeOrderBinding binding;
        
        OrderViewHolder(ItemEmployeeOrderBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
        
        void bind(Order order) {
            // Hiển thị ID đơn hàng gọn (8 ký tự cuối)
            String orderShortId = order.getId();
            if (orderShortId != null && orderShortId.length() > 8) {
                orderShortId = orderShortId.substring(orderShortId.length() - 8).toUpperCase();
            }
            binding.tvOrderId.setText("Đơn hàng #" + orderShortId);
            
            // Hiển thị trạng thái đơn hàng
            binding.tvOrderStatus.setText(order.getStatus());
            
            // Đặt màu cho trạng thái
            int statusColor;
            switch (order.getStatus()) {
                case "Pending":
                    statusColor = R.color.pending_color;
                    break;
                case "Processing":
                    statusColor = R.color.processing_color;
                    break;
                case "Shipped":
                    statusColor = R.color.shipped_color;
                    break;
                case "Completed":
                    statusColor = R.color.completed_color;
                    break;
                case "Cancelled":
                    statusColor = R.color.cancelled_color;
                    break;
                default:
                    statusColor = R.color.pending_color;
                    break;
            }
            binding.tvOrderStatus.setBackgroundResource(statusColor);
            
            // Hiển thị thông tin khách hàng
            binding.tvCustomerName.setText("Khách hàng: " + order.getRecipientName());
            String phoneText = order.getRecipientPhone();
            if (phoneText == null || phoneText.isEmpty()) {
                phoneText = "Không có";
            }
            binding.tvCustomerPhone.setText("Số điện thoại: " + phoneText);
            
            // Hiển thị ngày đặt hàng
            if (order.getOrderDate() != null) {
                binding.tvOrderDate.setText("Ngày đặt: " + dateFormat.format(order.getOrderDate()));
            } else {
                binding.tvOrderDate.setText("Ngày đặt: Chưa xác định");
            }
            
            // Hiển thị tổng tiền
            if (order.getTotalAmount() != null) {
                binding.tvOrderTotal.setText("Tổng tiền: " + currencyFormat.format(order.getTotalAmount().getAmount()));
            } else {
                binding.tvOrderTotal.setText("Tổng tiền: 0 đ");
            }
            
            // Xử lý sự kiện click vào nút xem chi tiết
            binding.btnViewDetail.setOnClickListener(v -> {
                Intent intent = new Intent(context, EmployeeOrderDetailActivity.class);
                intent.putExtra("order_id", order.getId());
                context.startActivity(intent);
            });
            
            // Xử lý sự kiện click vào nút cập nhật trạng thái
            binding.btnUpdateStatus.setOnClickListener(v -> {
                if (actionListener != null) {
                    actionListener.onUpdateStatusClicked(order);
                }
            });
        }
    }
} 