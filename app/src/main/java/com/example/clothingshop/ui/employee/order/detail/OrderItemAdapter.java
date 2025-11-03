package com.example.clothingshop.ui.employee.order.detail;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.clothingshop.databinding.ItemOrderDetailProductBinding;
import com.example.clothingshop.domain.model.OrderItem;
import com.example.clothingshop.domain.model.Product;
import com.example.clothingshop.domain.model.ProductVariant;
import com.example.clothingshop.ui.common.util.ImageUtils;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class OrderItemAdapter extends RecyclerView.Adapter<OrderItemAdapter.OrderItemViewHolder> {
    
    private final List<OrderItem> items = new ArrayList<>();
    private final Context context;
    private final NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
    
    public OrderItemAdapter(Context context) {
        this.context = context;
    }
    
    public OrderItemAdapter(Context context, List<OrderItem> initialItems) {
        this.context = context;
        if (initialItems != null) {
            this.items.addAll(initialItems);
        }
    }
    
    public void setItems(List<OrderItem> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }
    
    @NonNull
    @Override
    public OrderItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemOrderDetailProductBinding binding = ItemOrderDetailProductBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new OrderItemViewHolder(binding);
    }
    
    @Override
    public void onBindViewHolder(@NonNull OrderItemViewHolder holder, int position) {
        OrderItem item = items.get(position);
        holder.bind(item);
    }
    
    @Override
    public int getItemCount() {
        return items.size();
    }
    
    class OrderItemViewHolder extends RecyclerView.ViewHolder {
        private final ItemOrderDetailProductBinding binding;
        
        public OrderItemViewHolder(ItemOrderDetailProductBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
        
        void bind(OrderItem item) {
            ProductVariant variant = item.getVariant();
            Product product = item.getProduct();
            
            // Hiển thị tên sản phẩm
            if (product != null) {
                binding.tvProductName.setText(product.getName());
            } else {
                binding.tvProductName.setText("Sản phẩm không xác định");
            }
            
            // Hiển thị thông tin biến thể (màu sắc, kích thước)
            if (variant != null) {
                String variantInfo = "";
                if (variant.getColor() != null) {
                    variantInfo += "Màu: " + variant.getColor().getName();
                }
                if (variant.getSize() != null) {
                    variantInfo += (variantInfo.isEmpty() ? "" : ", ") + "Size: " + variant.getSize().getName();
                }
                binding.tvVariantInfo.setText(variantInfo);
            } else {
                binding.tvVariantInfo.setText("");
            }
            
            // Hiển thị số lượng và giá
            binding.tvQuantity.setText("SL: " + item.getQuantity());
            if (item.getUnitPrice() != null) {
                binding.tvPrice.setText(currencyFormat.format(item.getUnitPrice().getAmount()));
            } else {
                binding.tvPrice.setText("0 đ");
            }
            
            // Hiển thị tổng tiền cho item
            if (item.getTotalPrice() != null) {
                binding.tvTotalPrice.setText(currencyFormat.format(item.getTotalPrice().getAmount()));
            } else {
                binding.tvTotalPrice.setText("0 đ");
            }
            
            // Hiển thị hình ảnh sản phẩm
            if (variant != null && variant.getImageUrl() != null && !variant.getImageUrl().isEmpty()) {
                // Sử dụng ảnh của biến thể
                ImageUtils.loadImage(context, variant.getImageUrl(), binding.ivProduct);
            } else if (product != null && product.getImageUrl() != null) {
                // Sử dụng ảnh chính của sản phẩm
                ImageUtils.loadImage(context, product.getImageUrl(), binding.ivProduct);
            } else {
                // Sử dụng ảnh mặc định
                binding.ivProduct.setImageResource(android.R.drawable.ic_menu_gallery);
            }
        }
    }
} 