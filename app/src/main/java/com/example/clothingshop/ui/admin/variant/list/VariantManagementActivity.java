package com.example.clothingshop.ui.admin.variant.list;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;

import com.example.clothingshop.databinding.ActivityVariantManagementBinding;

public class VariantManagementActivity extends AppCompatActivity {
    private ActivityVariantManagementBinding binding;
    @Override protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        binding = ActivityVariantManagementBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        String productId = getIntent().getStringExtra("product_id");
        if(productId==null){ finish(); return; }

        setSupportActionBar(binding.toolbar);
        if(getSupportActionBar()!=null){
            getSupportActionBar().setTitle("Biến thể sản phẩm");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        if(savedInstanceState==null){
            FragmentManager fm = getSupportFragmentManager();
            fm.beginTransaction().replace(binding.fragmentContainer.getId(), VariantManagementFragment.newInstance(productId)).commit();
        }
    }
    @Override public boolean onSupportNavigateUp(){ finish(); return true; }
} 