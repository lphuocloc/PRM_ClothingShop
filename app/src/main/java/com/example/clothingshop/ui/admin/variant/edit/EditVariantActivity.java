package com.example.clothingshop.ui.admin.variant.edit;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;

import com.example.clothingshop.databinding.ActivityEditVariantBinding;

public class EditVariantActivity extends AppCompatActivity {
    private ActivityEditVariantBinding binding;
    @Override protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        binding = ActivityEditVariantBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        String variantId = getIntent().getStringExtra("variant_id");
        if(variantId==null){ finish(); return; }

        setSupportActionBar(binding.toolbar);
        if(getSupportActionBar()!=null){
            getSupportActionBar().setTitle("Chỉnh sửa biến thể");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        if(savedInstanceState==null){
            FragmentManager fm = getSupportFragmentManager();
            fm.beginTransaction().replace(binding.fragmentContainer.getId(), EditVariantFragment.newInstance(variantId)).commit();
        }
    }
    @Override public boolean onSupportNavigateUp(){ finish(); return true; }
} 