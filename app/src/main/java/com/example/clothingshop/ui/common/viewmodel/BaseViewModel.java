package com.example.clothingshop.ui.common.viewmodel;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;

/**
 * BaseViewModel - ViewModel cơ sở với các utility methods chung
 * 
 * Cung cấp:
 * - Thread-safe updates cho LiveData
 * - Error handling thống nhất
 * - Logging utilities
 * 
 * @author ClothingShop Development Team
 */
public abstract class BaseViewModel extends AndroidViewModel {
    
    private static final String TAG = "BaseViewModel";
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public BaseViewModel(@NonNull Application application) {
        super(application);
    }

    /**
     * Thread-safe update cho MutableLiveData
     * Tự động chọn setValue() hoặc postValue() dựa trên thread hiện tại
     */
    protected <T> void updateLiveData(MutableLiveData<T> liveData, T value) {
        if (liveData == null) {
            Log.w(TAG, "Attempted to update null LiveData");
            return;
        }
        
        try {
            if (isMainThread()) {
                liveData.setValue(value);
            } else {
                liveData.postValue(value);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error updating LiveData: " + e.getMessage(), e);
            // Fallback to postValue
            try {
                liveData.postValue(value);
            } catch (Exception fallbackError) {
                Log.e(TAG, "Fallback postValue also failed: " + fallbackError.getMessage(), fallbackError);
            }
        }
    }

    /**
     * Force update trên main thread
     */
    protected <T> void updateLiveDataOnMainThread(MutableLiveData<T> liveData, T value) {
        if (liveData == null) {
            Log.w(TAG, "Attempted to update null LiveData on main thread");
            return;
        }
        
        if (isMainThread()) {
            try {
                liveData.setValue(value);
            } catch (Exception e) {
                Log.e(TAG, "Error setting value on main thread: " + e.getMessage(), e);
                liveData.postValue(value);
            }
        } else {
            mainHandler.post(() -> {
                try {
                    liveData.setValue(value);
                } catch (Exception e) {
                    Log.e(TAG, "Error setting value via main handler: " + e.getMessage(), e);
                    liveData.postValue(value);
                }
            });
        }
    }

    /**
     * Force update trên background thread
     */
    protected <T> void updateLiveDataOnBackgroundThread(MutableLiveData<T> liveData, T value) {
        if (liveData == null) {
            Log.w(TAG, "Attempted to update null LiveData on background thread");
            return;
        }
        
        try {
            liveData.postValue(value);
        } catch (Exception e) {
            Log.e(TAG, "Error posting value on background thread: " + e.getMessage(), e);
        }
    }

    /**
     * Kiểm tra có đang ở main thread không
     */
    protected boolean isMainThread() {
        return Looper.myLooper() == Looper.getMainLooper();
    }

    /**
     * Log helper methods
     */
    protected void logDebug(String message) {
        Log.d(getLogTag(), message);
    }

    protected void logError(String message, Throwable throwable) {
        Log.e(getLogTag(), message, throwable);
    }

    protected void logError(String message) {
        Log.e(getLogTag(), message);
    }

    protected void logWarning(String message) {
        Log.w(getLogTag(), message);
    }

    /**
     * Override để cung cấp tag riêng cho từng ViewModel
     */
    protected String getLogTag() {
        return this.getClass().getSimpleName();
    }

    /**
     * Utility method để xử lý exception chung
     */
    protected void handleException(String operation, Exception e, MutableLiveData<String> errorLiveData) {
        String errorMessage = "Lỗi " + operation + ": " + e.getMessage();
        logError(errorMessage, e);
        updateLiveData(errorLiveData, errorMessage);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        logDebug("ViewModel cleared");
    }
} 