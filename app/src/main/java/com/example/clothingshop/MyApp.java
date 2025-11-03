package com.example.clothingshop;

import android.app.Application;
import android.content.Context;
import android.util.Log;

import com.example.clothingshop.data.database.DatabaseSeeder;
import com.example.clothingshop.payment.zalopay.AppInfo;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;

import vn.zalopay.sdk.Environment;
import vn.zalopay.sdk.ZaloPaySDK;

public class MyApp extends Application {
    private static final String TAG = "MyApp";
    private static MyApp instance;

    @Override
    public void onCreate() {
        super.onCreate();
        if(instance == null) {
            instance = this;
        }

        // Khởi tạo Firebase
        FirebaseApp.initializeApp(this);

        // Xác thực ẩn danh cho Firebase Storage
        FirebaseAuth.getInstance().signInAnonymously()
                .addOnSuccessListener(authResult -> Log.d(TAG, "Anonymous auth success"))
                .addOnFailureListener(e -> Log.e(TAG, "Anonymous auth failed: " + e.getMessage()));

        // Khởi tạo ZaloPay SDK
        ZaloPaySDK.init(AppInfo.APP_ID, Environment.SANDBOX);

        DatabaseSeeder seeder = new DatabaseSeeder(this);
        seeder.seedDatabase(false);
    }

    public static Context getContext() {
        return instance.getApplicationContext();
    }

    public static MyApp getInstance() {
        return instance;
    }
}
