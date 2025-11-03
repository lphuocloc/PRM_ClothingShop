package com.example.clothingshop.ui.customer.settings;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;

import com.example.clothingshop.R;
import com.example.clothingshop.databinding.ActivitySettingsBinding;

public class SettingsActivity extends AppCompatActivity {
    private ActivitySettingsBinding binding;

    public static Intent createIntent(Context context) {
        return new Intent(context, SettingsActivity.class);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this, R.layout.activity_settings);
        
        setupToolbar();
        setupListeners();
    }
    
    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Cài đặt");
        }
    }
    
    private void setupListeners() {
        // Thông báo
        binding.cardViewNotifications.setOnClickListener(v -> {
            Toast.makeText(this, "Chức năng quản lý thông báo đang được phát triển", Toast.LENGTH_SHORT).show();
        });
        
        // Đổi mật khẩu
        binding.cardViewChangePassword.setOnClickListener(v -> {
            Toast.makeText(this, "Chức năng đổi mật khẩu đang được phát triển", Toast.LENGTH_SHORT).show();
        });
        
        // Ngôn ngữ
        binding.cardViewLanguage.setOnClickListener(v -> {
            Toast.makeText(this, "Chức năng thay đổi ngôn ngữ đang được phát triển", Toast.LENGTH_SHORT).show();
        });
        
        // Chính sách bảo mật
        binding.cardViewPrivacyPolicy.setOnClickListener(v -> {
            Toast.makeText(this, "Chức năng chính sách bảo mật đang được phát triển", Toast.LENGTH_SHORT).show();
        });
        
        // Điều khoản sử dụng
        binding.cardViewTermsConditions.setOnClickListener(v -> {
            Toast.makeText(this, "Chức năng điều khoản sử dụng đang được phát triển", Toast.LENGTH_SHORT).show();
        });
    }
    
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
} 