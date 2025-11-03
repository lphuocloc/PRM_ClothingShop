package com.example.clothingshop.ui.admin.employee.list;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.clothingshop.databinding.ActivityEmployeeManagementBinding;

public class EmployeeManagementActivity extends AppCompatActivity {
    private ActivityEmployeeManagementBinding binding;
    @Override protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        binding = ActivityEmployeeManagementBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);
        if(getSupportActionBar()!=null){ getSupportActionBar().setTitle("Quản lý nhân viên"); getSupportActionBar().setDisplayHomeAsUpEnabled(true);}        
        if(savedInstanceState==null){
            getSupportFragmentManager().beginTransaction()
                    .replace(binding.fragmentContainer.getId(), new EmployeeManagementFragment())
                    .commit();
        }
    }
    @Override public boolean onSupportNavigateUp(){ finish(); return true; }
} 