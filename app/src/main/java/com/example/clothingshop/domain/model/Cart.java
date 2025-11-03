package com.example.clothingshop.domain.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Cart implements Serializable {
    private String userId; // Null if guest
    private List<CartItem> items;

    public Cart() {
        items = new ArrayList<>();
    }

    public Cart(String userId) {
        this.userId = userId;
        items = new ArrayList<>();
    }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public List<CartItem> getItems() { return items; }
    public void setItems(List<CartItem> items) { this.items = items; }

    public void addItem(CartItem item) {
        // Đảm bảo item có ID
        if (item.getId() == null || item.getId().isEmpty()) {
            item.setId(java.util.UUID.randomUUID().toString());
        }
        
        // Kiểm tra xem item đã có trong giỏ hàng chưa
        for (CartItem existingItem : items) {
            if (existingItem.getVariantId().equals(item.getVariantId())) {
                existingItem.setQuantity(existingItem.getQuantity() + item.getQuantity());
                return;
            }
        }
        // Nếu không có trong giỏ, thêm mới
        items.add(item);
    }

    public void updateItemQuantity(String cartItemId, int newQuantity) {
        for (CartItem item : items) {
            if (item.getId() != null && item.getId().equals(cartItemId)) {
                item.setQuantity(newQuantity);
                return;
            }
        }
    }

    public void removeItem(String cartItemId) {
        android.util.Log.d("Cart", "removeItem called with ID: " + cartItemId);
        android.util.Log.d("Cart", "Current items count: " + items.size());
        
        // Sử dụng iterator để tránh ConcurrentModificationException và tương thích API cũ
        Iterator<CartItem> iterator = items.iterator();
        boolean found = false;
        while (iterator.hasNext()) {
            CartItem item = iterator.next();
            android.util.Log.d("Cart", "Checking item - ID: " + item.getId() + ", equals: " + (item.getId() != null && item.getId().equals(cartItemId)));
            
            if (item.getId() != null && item.getId().equals(cartItemId)) {
                iterator.remove();
                found = true;
                android.util.Log.d("Cart", "REMOVED item with ID: " + cartItemId);
                break; // Chỉ remove item đầu tiên match
            }
        }
        
        if (!found) {
            android.util.Log.w("Cart", "Item with ID " + cartItemId + " NOT FOUND for removal");
        }
        
        android.util.Log.d("Cart", "Items count after remove: " + items.size());
    }

    public void clear() {
        items.clear();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public int getItemCount() {
        return items.size();
    }

    public int getTotalItemQuantity() {
        int total = 0;
        for (CartItem item : items) {
            total += item.getQuantity();
        }
        return total;
    }

    public BigDecimal getTotalPrice() {
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : items) {
            total = total.add(item.getTotalPrice());
        }
        return total;
    }
}