package com.example.clothingshop.ui.employee.order.detail;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;

import com.example.clothingshop.R;
import com.example.clothingshop.databinding.ActivityEmployeeOrderDetailBinding;

public class EmployeeOrderDetailActivity extends AppCompatActivity {

    private ActivityEmployeeOrderDetailBinding binding;
    private String orderId;
    private static final String EXTRA_ORDER_ID = "order_id";

    public static Intent createIntent(Context context, String orderId) {
        Intent intent = new Intent(context, EmployeeOrderDetailActivity.class);
        intent.putExtra(EXTRA_ORDER_ID, orderId);
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityEmployeeOrderDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Lấy orderId từ intent
        orderId = getIntent().getStringExtra(EXTRA_ORDER_ID);
        if (orderId == null) {
            finish();
            return;
        }

        // Thiết lập toolbar
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Chi tiết đơn hàng");
        }

        // Khởi tạo fragment
        if (savedInstanceState == null) {
            FragmentManager fragmentManager = getSupportFragmentManager();
            fragmentManager.beginTransaction()
                    .replace(R.id.container, EmployeeOrderDetailFragment.newInstance(orderId))
                    .commit();
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
} 