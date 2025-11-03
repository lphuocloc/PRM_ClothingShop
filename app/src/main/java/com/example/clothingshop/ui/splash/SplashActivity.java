package com.example.clothingshop.ui.splash;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.AlphaAnimation;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.clothingshop.R;
import com.example.clothingshop.data.local.SharedPreferencesHelper;
//import com.example.clothingshop.ui.admin.main.AdminDashboardActivity;
import com.example.clothingshop.ui.auth.login.LoginActivity;
import com.example.clothingshop.ui.customer.main.MainActivity;
//import com.example.clothingshop.ui.employee.main.EmployeeMainActivity;

public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY = 2000; // 2 giây
    private SharedPreferencesHelper preferencesHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        preferencesHelper = new SharedPreferencesHelper(this);

        // Thiết lập animation
        setupAnimations();

        // Xử lý chuyển màn hình sau khi đợi
        new Handler(Looper.getMainLooper()).postDelayed(this::checkLoginStatus, SPLASH_DELAY);
    }

    private void checkLoginStatus() {
        // Kiểm tra cả hai hệ thống lưu trữ
        boolean isLoggedInPrefs = preferencesHelper.isLoggedIn();
        boolean isLoggedInAuth = new com.example.clothingshop.domain.service.AuthService(this).isLoggedIn();
        
        if (isLoggedInPrefs || isLoggedInAuth) {
            // Lấy userType từ cả hai nguồn
            String userTypePrefs = preferencesHelper.getUserType();
            String userTypeAuth = new com.example.clothingshop.domain.service.AuthService(this).getCurrentUserType();
            
            // Ưu tiên sử dụng userType từ SharedPreferencesHelper
            String userType = userTypePrefs != null ? userTypePrefs : userTypeAuth;
            
            if (userType != null) {
                switch (userType) {
                    case "customer":
                        navigateToCustomerMain();
                        break;
                    case "employee":
                        navigateToEmployeeMain();
                        break;
                    case "admin":
                        navigateToAdminMain();
                        break;
                    default:
                        navigateToLogin();
                        break;
                }
            } else {
                navigateToLogin();
            }
        } else {
            navigateToLogin();
        }
    }

    private void navigateToCustomerMain() {
        Intent intent = new Intent(SplashActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    private void navigateToEmployeeMain() {
        Intent intent = new Intent(SplashActivity.this, com.example.clothingshop.ui.employee.main.EmployeeMainActivity.class);
        startActivity(intent);
        finish();
    }

    private void navigateToAdminMain() {
        Intent intent = new Intent(SplashActivity.this, com.example.clothingshop.ui.admin.main.AdminMainActivity.class);
        startActivity(intent);
        finish();
    }

    private void navigateToLogin() {
        Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
        startActivity(intent);
        finish();
    }

    private void setupAnimations() {
        ImageView logoImageView = findViewById(R.id.imageViewLogo);
        TextView appNameTextView = findViewById(R.id.textViewAppName);

        // Hiệu ứng cho logo
        AlphaAnimation fadeIn = new AlphaAnimation(0.0f, 1.0f);
        fadeIn.setDuration(1500);
        fadeIn.setFillAfter(true);
        logoImageView.startAnimation(fadeIn);

        // Hiệu ứng cho tên app
        AlphaAnimation fadeInText = new AlphaAnimation(0.0f, 1.0f);
        fadeInText.setDuration(1500);
        fadeInText.setStartOffset(500);
        fadeInText.setFillAfter(true);
        appNameTextView.startAnimation(fadeInText);
    }
}