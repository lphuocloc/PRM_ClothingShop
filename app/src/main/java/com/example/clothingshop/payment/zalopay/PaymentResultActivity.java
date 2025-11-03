package com.example.clothingshop.payment.zalopay;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.clothingshop.MyApp;
import com.example.clothingshop.R;
import com.example.clothingshop.ui.customer.main.MainActivity;
import com.example.clothingshop.ui.customer.order.history.CustomerOrderListActivity;

public class PaymentResultActivity extends AppCompatActivity {
    
    private static final String EXTRA_PAYMENT_STATUS = "payment_status";
    private static final String EXTRA_ORDER_ID = "order_id";
    
    public static final String STATUS_SUCCESS = "success";
    public static final String STATUS_FAILED = "failed";

    public static Intent createIntent(String status, String orderId) {
        Intent intent = new Intent(MyApp.getContext(), PaymentResultActivity.class);
        intent.putExtra(EXTRA_PAYMENT_STATUS, status);
        intent.putExtra(EXTRA_ORDER_ID, orderId);
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment_result);

        // Thiết lập toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Kết quả thanh toán");
        }

        // Ánh xạ các view
        ImageView imgStatus = findViewById(R.id.imgStatus);
        TextView tvMessage = findViewById(R.id.tvMessage);
        TextView tvOrderId = findViewById(R.id.tvOrderId);
        Button btnViewOrders = findViewById(R.id.btnViewOrders);
        Button btnContinueShopping = findViewById(R.id.btnContinueShopping);

        // Lấy trạng thái thanh toán và mã đơn hàng từ Intent
        String status = getIntent().getStringExtra(EXTRA_PAYMENT_STATUS);
        String orderId = getIntent().getStringExtra(EXTRA_ORDER_ID);

        // Hiển thị thông tin dựa trên trạng thái
        if (STATUS_SUCCESS.equals(status)) {
            imgStatus.setImageResource(R.drawable.ic_payment_success);
            tvMessage.setText("Thanh toán thành công!");
        } else {
            imgStatus.setImageResource(R.drawable.ic_payment_failed);
            tvMessage.setText("Thanh toán thất bại. Vui lòng thử lại!");
        }

        // Hiển thị mã đơn hàng
        if (orderId != null && !orderId.isEmpty()) {
            String displayId = orderId;
            if (orderId.length() > 8) {
                displayId = orderId.substring(orderId.length() - 8).toUpperCase();
            }
            tvOrderId.setText("Mã đơn hàng: #" + displayId);
        } else {
            tvOrderId.setText("");
        }

        // Xử lý sự kiện click nút
        btnViewOrders.setOnClickListener(v -> {
            Intent intent = new Intent(this, CustomerOrderListActivity.class);
            startActivity(intent);
            finish();
        });

        btnContinueShopping.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            Intent intent = new Intent(this, MainActivity.class);
            startActivity(intent);
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
} 