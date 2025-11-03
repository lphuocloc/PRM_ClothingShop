package com.example.clothingshop.ui.customer.about;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;

import com.example.clothingshop.R;
import com.example.clothingshop.databinding.ActivityAboutUsBinding;

public class AboutUsActivity extends AppCompatActivity {
    private ActivityAboutUsBinding binding;

    public static Intent createIntent(Context context) {
        return new Intent(context, AboutUsActivity.class);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this, R.layout.activity_about_us);
        
        setupToolbar();
        setupContent();
    }
    
    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Về chúng tôi");
        }
    }
    
    private void setupContent() {
        // App info
        binding.textViewAppName.setText("ClothingShop");
        binding.textViewAppVersion.setText("Phien ban: 1.0.0");
        
        // Company info
        binding.textViewCompanyName.setText("ClothingShop Company");
        binding.textViewCompanyDescription.setText(
            "ClothingShop la ung dung mua sam thoi trang truc tuyen hang dau, " +
            "mang den cho ban nhung san pham chat luong cao voi gia ca phu hop. " +
            "Chung toi cam ket cung cap trai nghiem mua sam tot nhat cho khach hang."
        );
        
        // Contact info
        binding.textViewContactInfo.setText(
            "Dia chi: 123 Duong ABC, Quan 1, TP.HCM\n\n" +
            "Hotline: 1900-1234\n\n" +
            "Email: support@clothingshop.com\n\n" +
            "Website: www.clothingshop.com"
        );
        
        // Mission
        binding.textViewMission.setText(
            "Su menh cua chung toi la lam cho thoi trang tro nen de tiep can cho moi nguoi. " +
            "Chung toi tin rang moi nguoi deu xung dang co duoc nhung san pham thoi trang " +
            "chat luong cao voi gia ca hop ly."
        );
        
        // Copyright
        binding.textViewCopyright.setText("Copyright 2024 ClothingShop. All rights reserved.");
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