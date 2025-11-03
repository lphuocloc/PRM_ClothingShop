package com.example.clothingshop.ui.customer.product.list;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;

import com.example.clothingshop.R;
import com.example.clothingshop.databinding.ActivityProductListBinding;

public class ProductListActivity extends AppCompatActivity {
    private static final String EXTRA_CATEGORY_ID = "category_id";
    private static final String EXTRA_CATEGORY_NAME = "category_name";
    
    private ActivityProductListBinding binding;
    
    public static Intent createIntent(Context context, String categoryId, String categoryName) {
        Intent intent = new Intent(context, ProductListActivity.class);
        intent.putExtra(EXTRA_CATEGORY_ID, categoryId);
        intent.putExtra(EXTRA_CATEGORY_NAME, categoryName);
        return intent;
    }
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this, R.layout.activity_product_list);
        
        String categoryId = getIntent().getStringExtra(EXTRA_CATEGORY_ID);
        String categoryName = getIntent().getStringExtra(EXTRA_CATEGORY_NAME);
        
        if (savedInstanceState == null) {
            // Khởi tạo fragment
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.container_product_list, 
                            ProductListFragment.newInstance(categoryId, categoryName))
                    .commit();
        }
        
        // Thiết lập toolbar
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(categoryName);
        }
        
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }
} 