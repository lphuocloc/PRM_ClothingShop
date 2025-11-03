package com.example.clothingshop.ui.customer.cart;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;

import com.example.clothingshop.R;
import com.example.clothingshop.databinding.ActivityCartBinding;

public class CartActivity extends AppCompatActivity {
    private ActivityCartBinding binding;

    public static Intent createIntent(Context context) {
        return new Intent(context, CartActivity.class);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this, R.layout.activity_cart);
        
        if (savedInstanceState == null) {
            // Khởi tạo fragment
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.container_cart, CartFragment.newInstance())
                    .commit();
        }
        
        // Thiết lập toolbar
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Giỏ hàng");
        }
    }
    
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            // Gửi broadcast để cập nhật badge trước khi kết thúc activity
            sendRefreshCartBroadcast();
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    
    @Override
    public void onBackPressed() {
        // Gửi broadcast để cập nhật badge khi nhấn nút back
        sendRefreshCartBroadcast();
        super.onBackPressed();
    }
    
    @Override
    protected void onDestroy() {
        // Gửi broadcast để cập nhật badge khi activity bị hủy
        sendRefreshCartBroadcast();
        super.onDestroy();
    }
    
    /**
     * Gửi broadcast để MainActivity refresh cart badge
     */
    private void sendRefreshCartBroadcast() {
        android.util.Log.d("CartActivity", "Sending refresh cart badge broadcast");
        Intent refreshIntent = new Intent("com.example.clothingshop.REFRESH_CART_BADGE");
        sendBroadcast(refreshIntent);
    }
} 