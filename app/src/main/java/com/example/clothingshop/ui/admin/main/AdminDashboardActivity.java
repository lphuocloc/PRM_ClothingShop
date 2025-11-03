package com.example.clothingshop.ui.admin.main;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.example.clothingshop.R;
import com.example.clothingshop.databinding.ActivityAdminDashboardBinding;
import com.example.clothingshop.ui.admin.order.list.AdminOrderListActivity;
import com.example.clothingshop.ui.admin.product.list.ProductManagementActivity;
import com.example.clothingshop.ui.admin.profile.AdminProfileActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class AdminDashboardActivity extends AppCompatActivity {

    private ActivityAdminDashboardBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAdminDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if(getSupportActionBar()!=null) getSupportActionBar().setTitle("Tổng quan");

        setupBottomNavigation();

        if(savedInstanceState==null){
            FragmentManager fm = getSupportFragmentManager();
            fm.beginTransaction().replace(binding.fragmentContainer.getId(), new AdminDashboardFragment()).commit();
        }
    }
    
    private void setupBottomNavigation() {
        binding.bottomNavView.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            
            if (item.getItemId() == R.id.navigation_dashboard) {
                selectedFragment = new AdminDashboardFragment();
                if(getSupportActionBar()!=null) getSupportActionBar().setTitle("Tổng quan");
            } else if (item.getItemId() == R.id.navigation_products) {
                startActivity(new Intent(this, ProductManagementActivity.class));
                return false; // Không thay đổi tab đã chọn
            } else if (item.getItemId() == R.id.navigation_orders) {
                startActivity(new Intent(this, AdminOrderListActivity.class));
                return false; // Không thay đổi tab đã chọn
            } else if (item.getItemId() == R.id.navigation_profile) {
                startActivity(new Intent(this, AdminProfileActivity.class));
                return false; // Không thay đổi tab đã chọn
            }
            
            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction()
                        .replace(binding.fragmentContainer.getId(), selectedFragment)
                        .commit();
                return true;
            }
            
            return false;
        });
    }
} 