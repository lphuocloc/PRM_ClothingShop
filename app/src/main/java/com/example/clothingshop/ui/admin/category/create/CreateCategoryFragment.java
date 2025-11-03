package com.example.clothingshop.ui.admin.category.create;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.clothingshop.databinding.FragmentCreateCategoryBinding;
import com.example.clothingshop.ui.common.fragment.BaseFragment;

public class CreateCategoryFragment extends BaseFragment {

    private FragmentCreateCategoryBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCreateCategoryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    protected void initViews(View view) {
        // Tạm thời chưa có logic ViewModel. Chỉ hiển thị UI.
    }

    @Override
    protected void setupListeners() {
        // Sẽ triển khai sau. Tạm thời để rỗng để tránh lỗi biên dịch.
    }

    @Override
    protected void observeViewModel() {
        // Chưa có ViewModel
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
} 