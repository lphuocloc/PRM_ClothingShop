package com.example.clothingshop.ui.customer.payment;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.clothingshop.R;
import com.example.clothingshop.ui.customer.main.MainActivity;
import com.example.clothingshop.ui.customer.order.history.CustomerOrderListActivity;

public class PaymentSuccessActivity extends AppCompatActivity {

    private TextView tvOrderId;
    private Button btnContinueShopping;
    private Button btnTrackOrder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment_success);

        // Nhận thông tin đơn hàng
        String orderId = getIntent().getStringExtra("orderId");

        // Khởi tạo view
        tvOrderId = findViewById(R.id.tvOrderId);
        btnContinueShopping = findViewById(R.id.btnContinueShopping);
        btnTrackOrder = findViewById(R.id.btnTrackOrder);

        // Hiển thị mã đơn hàng
        if (orderId != null && !orderId.isEmpty()) {
            tvOrderId.setText(getString(R.string.order_success_id, orderId));
        }

        // Xử lý nút tiếp tục mua sắm
        btnContinueShopping.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        // Xử lý nút theo dõi đơn hàng
        btnTrackOrder.setOnClickListener(v -> {
            Intent intent = new Intent(this, CustomerOrderListActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });
    }

    @Override
    public void onBackPressed() {
        // Ngăn người dùng quay lại bằng nút back
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
} 