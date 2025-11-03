package com.example.clothingshop.ui.customer.profile;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentTransaction;

import com.example.clothingshop.R;
import com.example.clothingshop.databinding.ActivityCustomerProfileBinding;

public class CustomerProfileActivity extends AppCompatActivity {

    private ActivityCustomerProfileBinding binding;

    public static Intent createIntent(Context context) {
        return new Intent(context, CustomerProfileActivity.class);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCustomerProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupToolbar();
        
        if (savedInstanceState == null) {
            loadProfileFragment();
        }
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.profile);
        }
        
        binding.toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void loadProfileFragment() {
        CustomerProfileFragment fragment = new CustomerProfileFragment();
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.fragmentContainer, fragment);
        transaction.commit();
    }
} 