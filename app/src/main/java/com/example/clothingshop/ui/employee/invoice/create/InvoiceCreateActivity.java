package com.example.clothingshop.ui.employee.invoice.create;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.clothingshop.databinding.ActivityInvoiceCreateBinding;

public class InvoiceCreateActivity extends AppCompatActivity {

    private ActivityInvoiceCreateBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityInvoiceCreateBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Tạo hóa đơn");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        String orderId = getIntent().getStringExtra("order_id");
        if (savedInstanceState==null) {
            if (orderId != null) {
                InvoiceCreateFragment f = new InvoiceCreateFragment();
                Bundle b = new Bundle();
                b.putString("order_id", orderId);
                f.setArguments(b);
                getSupportFragmentManager().beginTransaction()
                        .replace(binding.fragmentContainer.getId(), f)
                        .commit();
            } else {
                getSupportFragmentManager().beginTransaction()
                        .replace(binding.fragmentContainer.getId(), new InvoiceCreateFragment())
                        .commit();
            }
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
} 