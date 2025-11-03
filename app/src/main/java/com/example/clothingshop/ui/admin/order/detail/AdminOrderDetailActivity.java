package com.example.clothingshop.ui.admin.order.detail;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;

import com.example.clothingshop.databinding.ActivityAdminOrderDetailBinding;

public class AdminOrderDetailActivity extends AppCompatActivity {

    private ActivityAdminOrderDetailBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAdminOrderDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if(getSupportActionBar()!=null){ getSupportActionBar().setTitle("Chi tiết đơn hàng"); getSupportActionBar().setDisplayHomeAsUpEnabled(true);}        

        String orderId = getIntent()!=null? getIntent().getStringExtra("order_id"):null;
        if(savedInstanceState==null){ FragmentManager fm = getSupportFragmentManager(); fm.beginTransaction().replace(binding.fragmentContainer.getId(), AdminOrderDetailFragment.newInstance(orderId)).commit(); }
    }

    @Override public boolean onSupportNavigateUp(){ finish(); return true; }
} 