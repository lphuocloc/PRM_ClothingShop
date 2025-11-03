package com.example.clothingshop.ui.customer.payment;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.clothingshop.R;
import com.example.clothingshop.payment.zalopay.AppInfo;
import com.example.clothingshop.payment.zalopay.ZaloPayApi;
import com.example.clothingshop.ui.customer.order.history.CustomerOrderListActivity;

import org.json.JSONObject;

import java.text.NumberFormat;
import java.util.Locale;
import java.util.concurrent.Executors;

import vn.zalopay.sdk.Environment;
import vn.zalopay.sdk.ZaloPayError;
import vn.zalopay.sdk.ZaloPaySDK;
import vn.zalopay.sdk.listeners.PayOrderListener;

public class ZaloPayActivity extends AppCompatActivity {
    private static final String TAG = "ZaloPayActivity";
    private TextView tvOrderDetails;
    private Button btnPay;
    private String orderId;
    private String totalAmount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_zalo_pay);

        // Set up toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("Thanh toán ZaloPay");

        // Initialize ZaloPay SDK
        try {
            ZaloPaySDK.init(AppInfo.APP_ID, Environment.SANDBOX);
            Log.d(TAG, "ZaloPay SDK initialized with APP_ID: " + AppInfo.APP_ID);
        } catch (Exception e) {
            Log.e(TAG, "Error initializing ZaloPay SDK", e);
            Toast.makeText(this, "Lỗi khởi tạo ZaloPay: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }

        // Bind views
        tvOrderDetails = findViewById(R.id.tvOrderDetails);
        btnPay = findViewById(R.id.btnPay);

        // Get data from intent
        orderId = getIntent().getStringExtra("orderId");
        totalAmount = getIntent().getStringExtra("totalAmount");
        
        Log.d(TAG, "Order details - ID: " + orderId + ", Amount: " + totalAmount);
        
        // Convert total amount to integer (remove VND symbol and commas)
        String cleanAmount = totalAmount.replaceAll("[^\\d]", "");
        
        // Display order details
        String details = String.format(
                Locale.getDefault(),
                "Mã đơn hàng: %s\nTổng thanh toán: %s",
                orderId,
                totalAmount
        );
        tvOrderDetails.setText(details);

        // Pay button click listener
        btnPay.setOnClickListener(v -> {
            btnPay.setEnabled(false);
            Log.d(TAG, "Pay button clicked, creating ZaloPay order");

            // Create order in a separate thread
            Executors.newSingleThreadExecutor().execute(() -> {
                try {
                    ZaloPayApi api = new ZaloPayApi();
                    JSONObject resp = api.createOrder(cleanAmount);
                    Log.d(TAG, "ZaloPay create order response: " + resp.toString());
                    
                    String code = resp.optString("return_code");
                    String zpToken = resp.optString("zp_trans_token");

                    // Process result on UI thread
                    runOnUiThread(() -> {
                        if ("1".equals(code)) {
                            Log.d(TAG, "Calling ZaloPay app with token: " + zpToken);
                            try {
                                debugZaloPayResponse(resp);
                                ZaloPaySDK.getInstance().payOrder(
                                        ZaloPayActivity.this,
                                        zpToken,
                                        "clothingshop://app",
                                        new PayOrderListener() {
                                            @Override
                                            public void onPaymentSucceeded(String transactionId, String transToken, String appTransID) {
                                                Log.d(TAG, "Payment succeeded - transactionId: " + transactionId);
                                                // Update payment status on success
                                                updatePaymentStatus("Paid");
                                                navigateToSuccessScreen();
                                            }
                                            @Override
                                            public void onPaymentCanceled(String zpTransToken, String appTransID) {
                                                Log.d(TAG, "Payment canceled");
                                                Toast.makeText(
                                                        ZaloPayActivity.this,
                                                        "Thanh toán đã bị hủy",
                                                        Toast.LENGTH_SHORT
                                                ).show();
                                                btnPay.setEnabled(true);
                                            }
                                            @Override
                                            public void onPaymentError(ZaloPayError error, String zpTransToken, String appTransID) {
                                                Log.e(TAG, "Payment error: " + error.toString());
                                                Toast.makeText(
                                                        ZaloPayActivity.this,
                                                        "Lỗi thanh toán: " + error.toString(),
                                                        Toast.LENGTH_SHORT
                                                ).show();
                                                btnPay.setEnabled(true);
                                            }
                                        }
                                );
                            } catch (Exception e) {
                                Log.e(TAG, "Error launching ZaloPay", e);
                                Toast.makeText(ZaloPayActivity.this, "Lỗi mở ứng dụng ZaloPay: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                btnPay.setEnabled(true);
                            }
                        } else {
                            Log.e(TAG, "Create order failed with code: " + code + ", message: " + resp.optString("return_message"));
                            debugZaloPayResponse(resp);
                            Toast.makeText(
                                    ZaloPayActivity.this,
                                    resp.optString("return_message", "Tạo đơn thất bại"),
                                    Toast.LENGTH_LONG
                            ).show();
                            btnPay.setEnabled(true);
                        }
                    });
                } catch (Exception ex) {
                    Log.e(TAG, "Error creating order", ex);
                    runOnUiThread(() -> {
                        Toast.makeText(ZaloPayActivity.this, "Lỗi khi tạo đơn: " + ex.getMessage(), Toast.LENGTH_SHORT).show();
                        btnPay.setEnabled(true);
                    });
                }
            });
        });
    }

    // Handle intent from ZaloPay app
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        Log.d(TAG, "onNewIntent called: " + intent.getDataString());
        ZaloPaySDK.getInstance().onResult(intent);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void updatePaymentStatus(String status) {
        // Update order payment status in database
        com.example.clothingshop.data.repository.OrderRepository orderRepository = 
                new com.example.clothingshop.data.repository.OrderRepository(this);
        
        orderRepository.getOrderById(orderId, new com.example.clothingshop.data.repository.RepositoryCallback<com.example.clothingshop.domain.model.Order>() {
            @Override
            public void onSuccess(com.example.clothingshop.domain.model.Order order) {
                if (order != null) {
                    Log.d(TAG, "Updating order status to: " + status);
                    order.setPaymentStatus(status);
                    order.setModifiedOn(new java.util.Date());
                    
                    orderRepository.updateOrder(order, new com.example.clothingshop.data.repository.RepositoryCallback<Void>() {
                        @Override
                        public void onSuccess(Void result) {
                            Log.d(TAG, "Order status updated successfully");
                        }

                        @Override
                        public void onError(String message) {
                            Log.e(TAG, "Failed to update order status: " + message);
                        }
                    });
                }
            }

            @Override
            public void onError(String message) {
                Log.e(TAG, "Failed to get order: " + message);
            }
        });
    }

    private void navigateToSuccessScreen() {
        // Chuyển đến màn hình thanh toán thành công
        Intent intent = new Intent(this, PaymentSuccessActivity.class);
        intent.putExtra("orderId", orderId);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
        finish();
    }

    private void debugZaloPayResponse(JSONObject response) {
        try {
            int returnCode = response.getInt("return_code");
            String returnMessage = response.getString("return_message");
            
            Log.d(TAG, "Return code: " + returnCode + ", message: " + returnMessage);
            
            if (response.has("zp_trans_token")) {
                Log.d(TAG, "ZaloPay token: " + response.getString("zp_trans_token"));
            }
            
            if (response.has("sub_return_code")) {
                Log.d(TAG, "Sub-return code: " + response.getInt("sub_return_code"));
            }
            
            if (response.has("sub_return_message")) {
                Log.d(TAG, "Sub-return message: " + response.getString("sub_return_message"));
            }
            
            if (response.has("order_url")) {
                Log.d(TAG, "Order URL: " + response.getString("order_url"));
            }
        } catch (Exception e) {
            Log.e(TAG, "Error parsing response", e);
        }
    }
} 