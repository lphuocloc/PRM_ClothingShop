package com.example.clothingshop.ui.admin.category.list;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;

import com.example.clothingshop.databinding.ActivityCategoryManagementBinding;

public class CategoryManagementActivity extends AppCompatActivity {
    private ActivityCategoryManagementBinding binding;
    @Override protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        binding = ActivityCategoryManagementBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);
        if(getSupportActionBar()!=null){ getSupportActionBar().setTitle("Danh mục"); getSupportActionBar().setDisplayHomeAsUpEnabled(true);}        
        if(savedInstanceState==null){ FragmentManager fm=getSupportFragmentManager(); fm.beginTransaction().replace(binding.fragmentContainer.getId(), new CategoryManagementFragment()).commit(); }
    }
    @Override public boolean onSupportNavigateUp(){ finish(); return true; }
} 