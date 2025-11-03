package com.example.clothingshop.ui.admin.invoice.detail;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;

import com.example.clothingshop.databinding.ActivityAdminInvoiceDetailBinding;

public class AdminInvoiceDetailActivity extends AppCompatActivity {

    private ActivityAdminInvoiceDetailBinding binding;
    @Override protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        binding = ActivityAdminInvoiceDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);
        if(getSupportActionBar()!=null){ getSupportActionBar().setTitle("Chi tiết hoá đơn"); getSupportActionBar().setDisplayHomeAsUpEnabled(true);}        
        String invoiceId = getIntent()!=null? getIntent().getStringExtra("invoice_id"):null;
        if(savedInstanceState==null){ FragmentManager fm = getSupportFragmentManager(); fm.beginTransaction().replace(binding.fragmentContainer.getId(), AdminInvoiceDetailFragment.newInstance(invoiceId)).commit(); }
    }
    @Override public boolean onSupportNavigateUp(){ finish(); return true; }
} 