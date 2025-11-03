package com.example.clothingshop.ui.admin.profile;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;

import com.example.clothingshop.databinding.ActivityAdminProfileBinding;

public class AdminProfileActivity extends AppCompatActivity {

    private ActivityAdminProfileBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAdminProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if(getSupportActionBar()!=null) getSupportActionBar().setTitle("Thông tin quản trị");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        if(savedInstanceState==null){
            FragmentManager fm = getSupportFragmentManager();
            fm.beginTransaction().replace(binding.fragmentContainer.getId(), new AdminProfileFragment()).commit();
        }
    }

    @Override
    public boolean onSupportNavigateUp(){ finish(); return true; }
} 