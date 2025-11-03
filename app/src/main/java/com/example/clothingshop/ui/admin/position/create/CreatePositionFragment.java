package com.example.clothingshop.ui.admin.position.create;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.example.clothingshop.databinding.FragmentCreatePositionBinding;
import com.example.clothingshop.ui.common.fragment.BaseFragment;

public class CreatePositionFragment extends BaseFragment {

    private FragmentCreatePositionBinding binding;
    private CreatePositionViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCreatePositionBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    protected void initViews(View view) {
        // Nothing yet
    }

    @Override
    protected void setupListeners() {
        binding.btnCreate.setOnClickListener(v -> createPosition());
    }

    private void createPosition(){
        String name = binding.etName.getText()!=null? binding.etName.getText().toString().trim():"";
        String desc = binding.etDesc.getText()!=null? binding.etDesc.getText().toString().trim():"";
        if(TextUtils.isEmpty(name)){ binding.tilName.setError("Nhập tên"); return;} else binding.tilName.setError(null);
        if(TextUtils.isEmpty(desc)){ binding.tilDesc.setError("Nhập mô tả"); return;} else binding.tilDesc.setError(null);
        viewModel.createPosition(name, desc);
    }

    @Override
    protected void observeViewModel() {
        viewModel = new ViewModelProvider(this).get(CreatePositionViewModel.class);
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), l -> binding.btnCreate.setEnabled(!l));
        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), this::showToast);
        viewModel.getCreateSuccess().observe(getViewLifecycleOwner(), s -> { if(Boolean.TRUE.equals(s)){ showToast("Tạo thành công"); requireActivity().getSupportFragmentManager().popBackStack(); }});
    }

    @Override
    public void onDestroyView() { super.onDestroyView(); binding=null; }
} 