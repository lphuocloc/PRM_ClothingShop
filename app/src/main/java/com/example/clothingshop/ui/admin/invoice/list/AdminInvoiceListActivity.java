package com.example.clothingshop.ui.admin.invoice.list;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;

import com.example.clothingshop.databinding.ActivityAdminInvoiceListBinding;

public class AdminInvoiceListActivity extends AppCompatActivity {

    private ActivityAdminInvoiceListBinding binding;
    @Override protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        binding = ActivityAdminInvoiceListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if(getSupportActionBar()!=null){ getSupportActionBar().setTitle("Quản lý hoá đơn"); getSupportActionBar().setDisplayHomeAsUpEnabled(true);}        

        if(savedInstanceState==null){ FragmentManager fm = getSupportFragmentManager(); fm.beginTransaction().replace(binding.fragmentContainer.getId(), new AdminInvoiceListFragment()).commit(); }
    }
    @Override public boolean onSupportNavigateUp(){ finish(); return true; }
} 