package com.example.clothingshop.ui.admin.product.create;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;

import com.example.clothingshop.databinding.ActivityCreateProductBinding;

public class CreateProductActivity extends AppCompatActivity {

    private ActivityCreateProductBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCreateProductBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if(getSupportActionBar()!=null) getSupportActionBar().setTitle("Tạo sản phẩm");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        if(savedInstanceState==null){
            FragmentManager fm = getSupportFragmentManager();
            fm.beginTransaction().replace(binding.fragmentContainer.getId(), new CreateProductFragment()).commit();
        }
    }

    @Override
    public boolean onSupportNavigateUp(){ finish(); return true; }
} 