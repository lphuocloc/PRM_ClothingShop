package com.example.clothingshop.domain.service;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

public class AuthService {
    private static final String PREF_NAME = "auth_preferences";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USER_TYPE = "user_type";

    private final Context context;

    public AuthService(Context context) {
        this.context = context;
    }

    /**
     * Kiểm tra xem người dùng đã đăng nhập chưa
     * @return true nếu đã đăng nhập
     */
    public boolean isLoggedIn() {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.contains(KEY_USER_ID);
    }

    /**
     * Lấy ID người dùng đang đăng nhập
     * @return ID người dùng hoặc null nếu không có
     */
    public String getCurrentUserId() {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_USER_ID, null);
    }

    /**
     * Lấy loại người dùng đang đăng nhập (customer, employee, admin)
     * @return Loại người dùng hoặc null nếu không có
     */
    public String getCurrentUserType() {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_USER_TYPE, null);
    }

    /**
     * Lưu thông tin đăng nhập
     * @param userId ID người dùng
     * @param userType Loại người dùng (customer, employee, admin)
     */
    public void saveAuthInfo(String userId, String userType) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_USER_ID, userId);
        editor.putString(KEY_USER_TYPE, userType);
        editor.apply();
    }

    /**
     * Xóa thông tin đăng nhập
     */
    public void clearAuthInfo() {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.clear();
        editor.apply();
    }

    /**
     * Hash mật khẩu với SHA-256
     * @param password Mật khẩu cần hash
     * @return Mật khẩu đã được hash
     */
    public String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes());
            return Base64.encodeToString(hash, Base64.DEFAULT);
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Tạo ID mới cho tài khoản
     * @return ID duy nhất
     */
    public String generateNewId() {
        return UUID.randomUUID().toString();
    }

    /**
     * Lấy context của service
     * @return Context
     */
    public Context getContext() {
        return context;
    }
}