package com.example.clothingshop.ui.common.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.clothingshop.ui.common.view.CustomLoadingView;

/**
 * Fragment cơ sở cung cấp các chức năng chung cho tất cả các fragment trong ứng dụng
 */
public abstract class BaseFragment extends Fragment {
    
    private static final String TAG = "BaseFragment";
    protected CustomLoadingView loadingView;

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        try {
            // Khởi tạo loadingView
            loadingView = new CustomLoadingView(requireContext());
            
            initViews(view);
            setupListeners();
            observeViewModel();
        } catch (Exception e) {
            Log.e(TAG, "Lỗi trong onViewCreated: " + e.getMessage(), e);
            showToast("Lỗi khởi tạo fragment: " + e.getMessage());
        }
    }

    /**
     * Khởi tạo các view trong fragment
     * @param view View gốc của fragment
     */
    protected abstract void initViews(View view);

    /**
     * Thiết lập các listener cho các view
     */
    protected abstract void setupListeners();

    /**
     * Đăng ký các observer cho ViewModel
     */
    protected abstract void observeViewModel();

    /**
     * Hiển thị thông báo toast
     * @param message Nội dung thông báo
     */
    protected void showToast(String message) {
        try {
            if (getContext() != null && message != null && !message.isEmpty()) {
                Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e(TAG, "Lỗi khi hiển thị toast: " + e.getMessage());
        }
    }

    /**
     * Hiển thị thông báo toast dài
     * @param message Nội dung thông báo
     */
    protected void showLongToast(String message) {
        try {
            if (getContext() != null && message != null && !message.isEmpty()) {
                Toast.makeText(getContext(), message, Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            Log.e(TAG, "Lỗi khi hiển thị long toast: " + e.getMessage());
        }
    }

    /**
     * Hiển thị loading
     */
    protected void showLoading() {
        try {
            if (loadingView != null) {
                loadingView.show();
            }
        } catch (Exception e) {
            Log.e(TAG, "Lỗi khi hiển thị loading: " + e.getMessage());
        }
    }

    /**
     * Ẩn loading
     */
    protected void hideLoading() {
        try {
            if (loadingView != null) {
                loadingView.dismiss();
            }
        } catch (Exception e) {
            Log.e(TAG, "Lỗi khi ẩn loading: " + e.getMessage());
        }
    }
    
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        try {
            if (loadingView != null) {
                loadingView.dismiss();
                loadingView = null;
            }
        } catch (Exception e) {
            Log.e(TAG, "Lỗi trong onDestroyView: " + e.getMessage());
        }
    }
} 