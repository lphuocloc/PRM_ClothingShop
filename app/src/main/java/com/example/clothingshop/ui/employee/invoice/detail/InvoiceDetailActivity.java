package com.example.clothingshop.ui.employee.invoice.detail;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.clothingshop.databinding.ActivityInvoiceDetailBinding;

public class InvoiceDetailActivity extends AppCompatActivity {

    public static final String EXTRA_INVOICE_ID = "invoice_id";
    private ActivityInvoiceDetailBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityInvoiceDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar()!=null) {
            getSupportActionBar().setTitle("Chi tiết hóa đơn");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        String invoiceId = getIntent().getStringExtra(EXTRA_INVOICE_ID);
        if (savedInstanceState==null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(binding.fragmentContainer.getId(), InvoiceDetailFragment.newInstance(invoiceId))
                    .commit();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
} 