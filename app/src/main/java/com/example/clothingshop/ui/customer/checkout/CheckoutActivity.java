package com.example.clothingshop.ui.customer.checkout;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProvider;

import com.example.clothingshop.R;
import com.example.clothingshop.databinding.ActivityCheckoutBinding;
import com.example.clothingshop.domain.model.Address;

public class CheckoutActivity extends AppCompatActivity implements AddressFragment.AddressSelectionListener {
    private ActivityCheckoutBinding binding;
    private CheckoutViewModel viewModel;

    public static Intent createIntent(Context context) {
        return new Intent(context, CheckoutActivity.class);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this, R.layout.activity_checkout);
        
        setupViewModel();
        
        if (savedInstanceState == null) {
            // Khởi tạo fragment
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.container_checkout, CheckoutFragment.newInstance())
                    .commit();
        }
        
        // Thiết lập toolbar
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Thanh toán");
        }
    }
    
    private void setupViewModel() {
        viewModel = new ViewModelProvider(this, 
                new CheckoutViewModel.Factory(this))
                .get(CheckoutViewModel.class);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    
    // Mở fragment chọn địa chỉ
    public void openAddressSelection() {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.container_checkout, AddressFragment.newInstance())
                .addToBackStack("checkout")
                .commit();
    }

    @Override
    public void onAddressSelected(Address address) {
        // Cập nhật địa chỉ đã chọn vào ViewModel
        viewModel.setDeliveryAddress(address);
        
        // Quay lại màn hình thanh toán
        getSupportFragmentManager().popBackStack();
    }
} 