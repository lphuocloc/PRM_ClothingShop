package com.example.clothingshop.payment.zalopay;

import android.annotation.SuppressLint;
import android.util.Log;

import org.json.JSONException;
import org.json.JSONObject;

import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Objects;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public class Helper {
    private static final String TAG = "ZaloPayHelper";
    
    @SuppressLint("SimpleDateFormat")
    private static final SimpleDateFormat formatter = new SimpleDateFormat("yyMMdd_hhmmss");

    /**
     * Tạo transactionID từ timestamp hiện tại
     */
    public static String getTransactionId() {
        String transId = formatter.format(new Date());
        Log.d(TAG, "Generated transaction ID: " + transId);
        return transId;
    }

    /**
     * Mã hóa chuỗi theo thuật toán HmacSHA256
     */
    public static String getMac(String key, String data) throws Exception {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(key.getBytes(), "HmacSHA256"));
            String result = bytesToHex(mac.doFinal(data.getBytes()));
            Log.d(TAG, "Generated MAC for data: " + result);
            return result;
        } catch (Exception e) {
            Log.e(TAG, "Error generating MAC", e);
            throw e;
        }
    }

    /**
     * Convert byte array thành chuỗi hex
     */
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    /**
     * Tạo order token khi thanh toán bằng ZaloPay theo đúng tài liệu
     * https://docs.zalopay.vn/v1/general/overview.html
     */
    public static JSONObject generateOrderToken(String amount) throws Exception {
        Log.d(TAG, "Generating order token for amount: " + amount);
        
        try {
            String appId = String.valueOf(AppInfo.APP_ID);
            String key1 = AppInfo.MAC_KEY;
            
            Log.d(TAG, "App ID: " + appId + ", MAC Key: " + key1.substring(0, 4) + "...");
            
            // Tạo app_trans_id có định dạng yyMMdd_HHmmss_UniqueNumber
            // UniqueNumber có thể là số ngẫu nhiên hoặc id duy nhất
            long currentTime = System.currentTimeMillis();
            String appTransId = new SimpleDateFormat("yyMMdd_HHmmss").format(new Date()) + "_" + (currentTime % 10000);
            
            // Tạo embed_data
            JSONObject embedData = new JSONObject();
            embedData.put("redirecturl", "clothingshop://app");
            
            // Tạo request data
            JSONObject order = new JSONObject();
            order.put("app_id", Integer.parseInt(appId));
            order.put("app_trans_id", appTransId);  // Định dạng yyMMdd_hhmmss_ID
            order.put("app_user", "clothingshop_user");
            order.put("app_time", currentTime);
            order.put("amount", Integer.parseInt(amount));
            order.put("description", "ClothingShop - Thanh toán đơn hàng");
            order.put("bank_code", "zalopayapp");
            
            String embedDataStr = embedData.toString();
            order.put("embed_data", embedDataStr);
            
            // Item là một mảng JSON dưới dạng chuỗi
            String item = "[]";
            order.put("item", item);
            
            // Tạo MAC
            String data = appId + "|" + appTransId + "|" + "clothingshop_user" + "|" + 
                    amount + "|" + currentTime + "|" + embedDataStr + "|" + item;
            
            Log.d(TAG, "Data string for MAC: " + data);
            String mac = getMac(key1, data);
            order.put("mac", mac);
            
            return order;
            
        } catch (JSONException e) {
            Log.e(TAG, "Error creating order JSON", e);
            throw new Exception("Error creating order JSON: " + e.getMessage());
        }
    }
} 