package com.example.clothingshop.ui.admin.position.list;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;

import com.example.clothingshop.databinding.ActivityPositionManagementBinding;

public class PositionManagementActivity extends AppCompatActivity {

    private ActivityPositionManagementBinding binding;
    @Override protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        binding = ActivityPositionManagementBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);
        if(getSupportActionBar()!=null){ getSupportActionBar().setTitle("Quản lý vị trí"); getSupportActionBar().setDisplayHomeAsUpEnabled(true);}        
        if(savedInstanceState==null){ FragmentManager fm = getSupportFragmentManager(); fm.beginTransaction().replace(binding.fragmentContainer.getId(), new PositionManagementFragment()).commit(); }
    }
    @Override public boolean onSupportNavigateUp(){ finish(); return true; }
} 