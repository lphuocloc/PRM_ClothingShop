package com.example.clothingshop.ui.admin.variant.create;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;

import com.example.clothingshop.databinding.ActivityCreateVariantBinding;

public class CreateVariantActivity extends AppCompatActivity {

    private ActivityCreateVariantBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCreateVariantBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Lấy productId được truyền sang
        String productId = getIntent().getStringExtra("product_id");
        if (productId == null) {
            finish();
            return;
        }

        // Thiết lập toolbar
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Tạo biến thể");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Gắn fragment
        if (savedInstanceState == null) {
            FragmentManager fm = getSupportFragmentManager();
            fm.beginTransaction()
                    .replace(binding.fragmentContainer.getId(), CreateVariantFragment.newInstance(productId))
                    .commit();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
} 