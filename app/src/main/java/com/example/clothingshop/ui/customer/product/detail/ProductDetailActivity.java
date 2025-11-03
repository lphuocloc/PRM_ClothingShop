package com.example.clothingshop.ui.customer.product.detail;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;

import com.example.clothingshop.R;
import com.example.clothingshop.databinding.ActivityProductDetailBinding;

public class ProductDetailActivity extends AppCompatActivity {
    private static final String EXTRA_PRODUCT_ID = "product_id";
    private ActivityProductDetailBinding binding;

    public static Intent createIntent(Context context, String productId) {
        Intent intent = new Intent(context, ProductDetailActivity.class);
        intent.putExtra(EXTRA_PRODUCT_ID, productId);
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this, R.layout.activity_product_detail);
        
        String productId = getIntent().getStringExtra(EXTRA_PRODUCT_ID);
        
        if (savedInstanceState == null) {
            // Khởi tạo fragment
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.container_product_detail, 
                            ProductDetailFragment.newInstance(productId))
                    .commit();
        }
        
        // Thiết lập toolbar
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Chi tiết sản phẩm");
        }
        
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }
} 