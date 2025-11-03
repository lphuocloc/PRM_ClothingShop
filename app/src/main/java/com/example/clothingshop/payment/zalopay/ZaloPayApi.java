package com.example.clothingshop.payment.zalopay;

import android.util.Log;

import org.json.JSONObject;

import java.util.concurrent.TimeUnit;

import okhttp3.FormBody;
import okhttp3.Headers;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class ZaloPayApi {
    private static final String TAG = "ZaloPayApi";
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
    private final OkHttpClient client;

    public ZaloPayApi() {
        this.client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build();
    }

    /**
     * Gọi API tạo đơn hàng trên ZaloPay
     * @param amount Số tiền thanh toán
     * @return JSONObject chứa kết quả từ ZaloPay
     */
    public JSONObject createOrder(String amount) throws Exception {
        Log.d(TAG, "Creating ZaloPay order for amount: " + amount);
        
        try {
            // Tạo thông tin đơn hàng
            JSONObject orderData = Helper.generateOrderToken(amount);
            Log.d(TAG, "Generated order token: " + orderData.toString());
    
            // Gửi request tạo đơn hàng đến ZaloPay Server
            RequestBody formBody = new FormBody.Builder()
                    .add("app_id", orderData.getString("app_id"))
                    .add("app_trans_id", orderData.getString("app_trans_id"))
                    .add("app_user", orderData.getString("app_user"))
                    .add("app_time", String.valueOf(orderData.getLong("app_time")))
                    .add("amount", String.valueOf(orderData.getInt("amount")))
                    .add("description", orderData.getString("description"))
                    .add("bank_code", orderData.getString("bank_code"))
                    .add("embed_data", orderData.getString("embed_data"))
                    .add("item", orderData.getString("item"))
                    .add("mac", orderData.getString("mac"))
                    .build();
            
            // Log URL và tham số request
            Log.d(TAG, "Sending request to URL: " + AppInfo.URL_CREATE_ORDER);
            Log.d(TAG, "Request parameters: " +
                    "app_id=" + orderData.getString("app_id") + ", " +
                    "app_trans_id=" + orderData.getString("app_trans_id") + ", " +
                    "app_user=" + orderData.getString("app_user") + ", " +
                    "app_time=" + String.valueOf(orderData.getLong("app_time")) + ", " +
                    "amount=" + String.valueOf(orderData.getInt("amount")) + ", " +
                    "embed_data=" + orderData.getString("embed_data") + ", " +
                    "item=" + orderData.getString("item") + ", " +
                    "bank_code=" + orderData.getString("bank_code"));
            
            // Tạo request với header cần thiết
            Headers headers = new Headers.Builder()
                    .add("Content-Type", "application/x-www-form-urlencoded")
                    .build();
                    
            Request request = new Request.Builder()
                    .url(AppInfo.URL_CREATE_ORDER)
                    .headers(headers)
                    .post(formBody)
                    .build();
            
            // Thực hiện request
            try (Response response = client.newCall(request).execute()) {
                String responseBody = response.body() != null ? response.body().string() : "Empty response";
                Log.d(TAG, "ZaloPay API response: " + responseBody + ", status code: " + response.code());
                
                if (response.isSuccessful() && !responseBody.isEmpty()) {
                    return new JSONObject(responseBody);
                } else {
                    String errorMsg = "Network Error: " + response.code() + " " + response.message();
                    Log.e(TAG, errorMsg);
                    throw new Exception(errorMsg);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error calling ZaloPay API", e);
            throw e;
        }
    }
} 