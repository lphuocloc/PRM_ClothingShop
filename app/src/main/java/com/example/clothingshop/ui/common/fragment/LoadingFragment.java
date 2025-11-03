package com.example.clothingshop.ui.common.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.FragmentManager;

import com.example.clothingshop.R;

/**
 * Fragment hiển thị trạng thái đang tải dưới dạng dialog
 */
public class LoadingFragment extends DialogFragment {

    private static final String TAG = "LoadingFragment";

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NO_FRAME, R.style.FullScreenDialogStyle);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_loading, container, false);
    }

    /**
     * Hiển thị loading dialog an toàn
     * @param fragmentManager Fragment manager để hiển thị dialog
     * @param tag Tag để identify dialog
     */
    public void showSafely(FragmentManager fragmentManager, String tag) {
        if (fragmentManager == null) return;
        
        try {
            // Kiểm tra xem fragment đã được thêm vào manager chưa
            DialogFragment existingDialog = (DialogFragment) fragmentManager.findFragmentByTag(tag);
            if (existingDialog != null) {
                // Nếu đã có fragment với tag này, không thêm mới
                return;
            }
            
            // Kiểm tra xem fragment manager có sẵn sàng để thêm fragment không
            if (!fragmentManager.isStateSaved() && !isAdded()) {
                show(fragmentManager, tag);
            }
        } catch (IllegalStateException e) {
            // Xử lý trường hợp activity đã bị destroy
            android.util.Log.w(TAG, "Cannot show loading dialog: " + e.getMessage());
        }
    }

    /**
     * Ẩn loading dialog an toàn
     */
    public void hideLoading() {
        try {
            if (isAdded() && !isRemoving() && !isDetached()) {
                dismissAllowingStateLoss();
            }
        } catch (IllegalStateException e) {
            // Xử lý trường hợp activity đã bị destroy
            android.util.Log.w(TAG, "Cannot hide loading dialog: " + e.getMessage());
        }
    }
    
    /**
     * Force dismiss dialog ngay cả khi có state loss
     */
    public void forceDismiss() {
        try {
            if (getDialog() != null && getDialog().isShowing()) {
                dismissAllowingStateLoss();
            }
        } catch (Exception e) {
            android.util.Log.w(TAG, "Error in force dismiss: " + e.getMessage());
        }
    }
} 