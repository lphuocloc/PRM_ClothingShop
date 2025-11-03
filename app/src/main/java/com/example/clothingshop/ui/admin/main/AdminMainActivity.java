package com.example.clothingshop.ui.admin.main;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.example.clothingshop.R;
import com.example.clothingshop.databinding.ActivityAdminMainBinding;
import com.example.clothingshop.ui.admin.main.AdminDashboardFragment;
import com.example.clothingshop.ui.admin.product.list.ProductManagementFragment;
import com.example.clothingshop.ui.admin.profile.AdminProfileFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class AdminMainActivity extends AppCompatActivity {

    private ActivityAdminMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAdminMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if(getSupportActionBar()!=null){
            getSupportActionBar().setTitle("Bảng điều khiển");
        }

        binding.bottomNavigation.setOnItemSelectedListener(this::onNavItemSelected);
        // default
        binding.bottomNavigation.setSelectedItemId(R.id.navigation_dashboard);
    }

    private boolean onNavItemSelected(@NonNull android.view.MenuItem item){
        Fragment frag;
        String title;
        int id = item.getItemId();
        if(id == R.id.navigation_orders){
            startActivity(new android.content.Intent(this, com.example.clothingshop.ui.admin.order.list.AdminOrderListActivity.class));
            return false;
        } else if(id == R.id.navigation_products){
            frag = new com.example.clothingshop.ui.admin.product.list.ProductManagementFragment();
            title = "Sản phẩm";
        } else if(id == R.id.navigation_profile){
            frag = new com.example.clothingshop.ui.admin.profile.AdminProfileFragment();
            title = "Tài khoản";
        } else { // dashboard default
            frag = new com.example.clothingshop.ui.admin.main.AdminDashboardFragment();
            title = "Bảng điều khiển";
        }
        getSupportActionBar().setTitle(title);
        FragmentTransaction ft = getSupportFragmentManager().beginTransaction();
        ft.replace(binding.fragmentContainer.getId(), frag).commit();
        return true;
    }
} 