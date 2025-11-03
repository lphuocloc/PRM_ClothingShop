package com.example.clothingshop.ui.employee.order.search;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.clothingshop.databinding.ActivityOrderSearchBinding;

/**
 * Activity chứa OrderSearchFragment
 */
public class OrderSearchActivity extends AppCompatActivity {

    private ActivityOrderSearchBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOrderSearchBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Tìm kiếm đơn hàng");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(binding.fragmentContainer.getId(), new OrderSearchFragment())
                    .commit();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
} 