package com.example.clothingshop.data.local;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.clothingshop.domain.model.UserType;

public class SharedPreferencesHelper {
    private static final String PREF_NAME = "ClothingShopPrefs";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_USER_ID = "userId";
    private static final String KEY_USER_TYPE = "userType";

    private final SharedPreferences preferences;

    public SharedPreferencesHelper(Context context) {
        preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public boolean isLoggedIn() {
        return preferences.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public void setLoggedIn(boolean isLoggedIn) {
        preferences.edit().putBoolean(KEY_IS_LOGGED_IN, isLoggedIn).apply();
    }

    public String getUserId() {
        return preferences.getString(KEY_USER_ID, null);
    }
    
    public String getCurrentUserId() {
        return preferences.getString(KEY_USER_ID, null);
    }

    public void setUserId(String userId) {
        preferences.edit().putString(KEY_USER_ID, userId).apply();
    }

    public String getUserType() {
        return preferences.getString(KEY_USER_TYPE, null);
    }

    public void saveUserInfo(String userId, UserType userType) {
        preferences.edit()
                .putBoolean(KEY_IS_LOGGED_IN, true)
                .putString(KEY_USER_ID, userId)
                .putString(KEY_USER_TYPE, userType.getValue())
                .apply();
    }

    public void setUserType(String userType) {
        preferences.edit().putString(KEY_USER_TYPE, userType).apply();
    }

    public void clearUserData() {
        preferences.edit()
                .remove(KEY_IS_LOGGED_IN)
                .remove(KEY_USER_ID)
                .remove(KEY_USER_TYPE)
                .apply();
    }
}