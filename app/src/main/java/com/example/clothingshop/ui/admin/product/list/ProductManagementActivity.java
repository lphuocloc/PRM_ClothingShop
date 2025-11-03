package com.example.clothingshop.ui.admin.product.list;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;

import com.example.clothingshop.R;
import com.example.clothingshop.databinding.ActivityProductManagementBinding;

public class ProductManagementActivity extends AppCompatActivity {
    private ActivityProductManagementBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProductManagementBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if(getSupportActionBar()!=null) getSupportActionBar().setTitle("Quản lý sản phẩm");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        if(savedInstanceState==null){
            FragmentManager fm = getSupportFragmentManager();
            fm.beginTransaction().replace(binding.fragmentContainer.getId(), new ProductManagementFragment()).commit();
        }
    }

    @Override
    public boolean onSupportNavigateUp(){ finish(); return true; }
} 