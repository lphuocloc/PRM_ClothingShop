package com.example.clothingshop.ui.admin.report.order;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.clothingshop.databinding.ActivityOrderReportBinding;

public class OrderReportActivity extends AppCompatActivity {
    private ActivityOrderReportBinding binding;
    @Override protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        binding = ActivityOrderReportBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);
        if(getSupportActionBar()!=null){ getSupportActionBar().setTitle("Báo cáo đơn hàng"); getSupportActionBar().setDisplayHomeAsUpEnabled(true);}    }
    @Override public boolean onSupportNavigateUp(){ finish(); return true; }
} 