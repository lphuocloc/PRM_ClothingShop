package com.example.clothingshop.ui.employee.main;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModelProvider;

import com.example.clothingshop.R;
import com.example.clothingshop.databinding.ActivityEmployeeMainBinding;
import com.example.clothingshop.ui.auth.login.LoginActivity;
import com.example.clothingshop.ui.employee.order.list.EmployeeOrderListFragment;
import com.example.clothingshop.ui.employee.profile.EmployeeProfileFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class EmployeeMainActivity extends AppCompatActivity implements BottomNavigationView.OnNavigationItemSelectedListener {

    private ActivityEmployeeMainBinding binding;
    private EmployeeMainViewModel viewModel;
    private FragmentManager fragmentManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityEmployeeMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(EmployeeMainViewModel.class);
        fragmentManager = getSupportFragmentManager();

        setupToolbar();
        setupBottomNavigation();
        observeViewModel();

        // Mặc định hiển thị Order Fragment khi khởi động
        if (savedInstanceState == null) {
            loadFragment(new EmployeeOrderListFragment());
        }
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Quản lý đơn hàng");
        }
    }

    private void setupBottomNavigation() {
        binding.bottomNavigation.setOnNavigationItemSelectedListener(this);
        
        // Đảm bảo Orders được chọn mặc định
        binding.bottomNavigation.setSelectedItemId(R.id.navigation_orders);
    }

    private void observeViewModel() {
        viewModel.getErrorMessage().observe(this, message -> {
            if (message != null && !message.isEmpty()) {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getCurrentEmployee().observe(this, employee -> {
            Boolean loading = viewModel.getIsLoading().getValue();
            if (loading != null && loading) {
                return; // đang tải, chưa kiểm tra
            }
            if (employee == null) {
                // Không tìm thấy thông tin sau khi tải xong → quay lại Login
                navigateToLogin();
            }
        });
    }

    private boolean loadFragment(Fragment fragment) {
        if (fragment != null) {
            fragmentManager.beginTransaction()
                    .replace(R.id.fragmentContainer, fragment)
                    .commit();
            return true;
        }
        return false;
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        Fragment fragment = null;
        int itemId = item.getItemId();

        if (itemId == R.id.navigation_orders) {
            fragment = new EmployeeOrderListFragment();
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Quản lý đơn hàng");
            }
        } else if (itemId == R.id.navigation_profile) {
            fragment = new EmployeeProfileFragment();
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Thông tin cá nhân");
            }
        }

        return loadFragment(fragment);
    }

    @Override
    public void onBackPressed() {
        // Nếu đang ở Profile, nhấn back sẽ quay về Orders trước khi thoát
        if (binding.bottomNavigation.getSelectedItemId() == R.id.navigation_profile) {
            binding.bottomNavigation.setSelectedItemId(R.id.navigation_orders);
        } else {
            super.onBackPressed();
        }
    }

    private void navigateToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
} 