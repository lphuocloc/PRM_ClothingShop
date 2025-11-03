package com.example.clothingshop.ui.customer.cart;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.clothingshop.databinding.ItemCartBinding;
import com.example.clothingshop.domain.model.CartItem;
import com.example.clothingshop.ui.common.util.ImageUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {
    private List<CartItem> items;
    private CartItemListener listener;

    public CartAdapter(List<CartItem> items, CartItemListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCartBinding binding = ItemCartBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new CartViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartItem item = items.get(position);
        holder.bind(item);
    }

    @Override
    public int getItemCount() {
        return items != null ? items.size() : 0;
    }

    public void updateItems(List<CartItem> newItems) {
        Log.d("CartAdapter", "updateItems called - new count: " + (newItems != null ? newItems.size() : 0));
        Log.d("CartAdapter", "updateItems called - old count: " + (this.items != null ? this.items.size() : 0));
        
        this.items = newItems != null ? newItems : new ArrayList<>();
        notifyDataSetChanged();
        
        Log.d("CartAdapter", "notifyDataSetChanged() called");
    }

    class CartViewHolder extends RecyclerView.ViewHolder {
        private final ItemCartBinding binding;

        CartViewHolder(ItemCartBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(CartItem item) {
            binding.setItem(item);
            binding.setListener(listener);
            
            // Hiển thị hình ảnh
            if (item.getImageUrl() != null && !item.getImageUrl().isEmpty()) {
                ImageUtils.loadImage(binding.getRoot().getContext(), item.getImageUrl(), binding.ivProduct);
            } else {
                binding.ivProduct.setImageResource(
                        android.R.drawable.ic_menu_gallery);
            }
            
            // Format giá
            binding.tvPrice.setText(String.format(Locale.getDefault(), 
                    "%,.0f đ", item.getUnitPrice()));
            
            // Setup QuantitySelectionView
            binding.quantitySelection.setQuantity(item.getQuantity());
            binding.quantitySelection.setOnIncreaseClickListener(v -> 
                    listener.onUpdateQuantity(item, item.getQuantity() + 1));
            binding.quantitySelection.setOnDecreaseClickListener(v -> {
                if (item.getQuantity() > 1) {
                    listener.onUpdateQuantity(item, item.getQuantity() - 1);
                }
            });
            
            // Setup delete button với logging
            binding.ivDelete.setOnClickListener(v -> {
                Log.d("CartAdapter", "Delete clicked - item ID: " + item.getId() + ", product: " + item.getProductName());
                
                if (item.getId() == null) {
                    Log.e("CartAdapter", "Cart item ID is null!");
                    return;
                }
                
                if (listener != null) {
                    listener.onRemoveCartItem(item);
                } else {
                   Log.e("CartAdapter", "Listener is null!");
                }
            });
            
            binding.executePendingBindings();
        }
    }

    public interface CartItemListener {
        void onUpdateQuantity(CartItem item, int newQuantity);
        void onRemoveCartItem(CartItem item);
    }
} 