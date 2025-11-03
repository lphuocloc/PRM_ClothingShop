package com.example.clothingshop.ui.customer.product.search;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;

import com.example.clothingshop.R;
import com.example.clothingshop.databinding.ActivityProductSearchBinding;

public class ProductSearchActivity extends AppCompatActivity {
    private ActivityProductSearchBinding binding;

    public static Intent createIntent(Context context) {
        return new Intent(context, ProductSearchActivity.class);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this, R.layout.activity_product_search);
        
        if (savedInstanceState == null) {
            // Khởi tạo fragment
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.container_product_search, 
                            ProductSearchFragment.newInstance())
                    .commit();
        }
        
        // Thiết lập toolbar
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Tìm kiếm sản phẩm");
        }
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