package com.example.clothingshop.ui.admin.product.edit;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;

import com.example.clothingshop.databinding.ActivityEditProductBinding;

public class EditProductActivity extends AppCompatActivity {
    private ActivityEditProductBinding binding;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityEditProductBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if(getSupportActionBar()!=null){
            getSupportActionBar().setTitle("Chỉnh sửa sản phẩm");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        String productId = getIntent().getStringExtra("product_id");
        if(productId==null){ finish(); return; }

        if(savedInstanceState==null){
            FragmentManager fm = getSupportFragmentManager();
            fm.beginTransaction().replace(binding.fragmentContainer.getId(), EditProductFragment.newInstance(productId)).commit();
        }
    }

    @Override
    public boolean onSupportNavigateUp(){ finish(); return true; }
} 