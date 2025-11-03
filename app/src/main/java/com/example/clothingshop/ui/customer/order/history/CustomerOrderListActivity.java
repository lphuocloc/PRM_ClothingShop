package com.example.clothingshop.ui.customer.order.history;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;

import com.example.clothingshop.R;
import com.example.clothingshop.databinding.ActivityCustomerOrderListBinding;

public class CustomerOrderListActivity extends AppCompatActivity {
    private ActivityCustomerOrderListBinding binding;

    public static Intent createIntent(Context context) {
        return new Intent(context, CustomerOrderListActivity.class);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this, R.layout.activity_customer_order_list);
        
        if (savedInstanceState == null) {
            // Khởi tạo fragment
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.container_order_list, CustomerOrderListFragment.newInstance())
                    .commit();
        }
        
        // Thiết lập toolbar
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Lịch sử đơn hàng");
        }
    }
    
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            // Chuyển về Home (MainActivity)
            Intent intent = new Intent(this, com.example.clothingshop.ui.customer.main.MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
} 