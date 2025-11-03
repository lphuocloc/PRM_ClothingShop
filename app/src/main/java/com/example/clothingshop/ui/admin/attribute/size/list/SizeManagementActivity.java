package com.example.clothingshop.ui.admin.attribute.size.list;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;

import com.example.clothingshop.databinding.ActivitySizeManagementBinding;

public class SizeManagementActivity extends AppCompatActivity {

    private ActivitySizeManagementBinding binding;
    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        binding = ActivitySizeManagementBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if(getSupportActionBar()!=null){
            getSupportActionBar().setTitle("Quản lý kích thước");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        if(savedInstanceState==null){
            FragmentManager fm = getSupportFragmentManager();
            fm.beginTransaction().replace(binding.fragmentContainer.getId(), new SizeManagementFragment()).commit();
        }
    }
    @Override public boolean onSupportNavigateUp(){ finish(); return true; }
} 