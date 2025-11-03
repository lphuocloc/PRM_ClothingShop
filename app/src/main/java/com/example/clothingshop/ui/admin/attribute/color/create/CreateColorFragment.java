package com.example.clothingshop.ui.admin.attribute.color.create;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.example.clothingshop.databinding.FragmentCreateColorBinding;
import com.example.clothingshop.ui.common.fragment.BaseFragment;

public class CreateColorFragment extends BaseFragment {

    private FragmentCreateColorBinding binding;
    private CreateColorViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCreateColorBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    protected void initViews(View view) {
    }

    @Override
    protected void setupListeners() {
        binding.btnCreate.setOnClickListener(v -> createColor());
    }

    private void createColor(){
        String name = binding.etName.getText()!=null? binding.etName.getText().toString().trim():"";
        String code = binding.etCode.getText()!=null? binding.etCode.getText().toString().trim():"";
        if(TextUtils.isEmpty(name)){ binding.tilName.setError("Nhập tên"); return; } else binding.tilName.setError(null);
        if(TextUtils.isEmpty(code)){ binding.tilCode.setError("Nhập mã màu (#RRGGBB)"); return; } else binding.tilCode.setError(null);
        viewModel.createColor(name, code);
    }

    @Override
    protected void observeViewModel() {
        viewModel = new ViewModelProvider(this).get(CreateColorViewModel.class);
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), l -> binding.btnCreate.setEnabled(!l));
        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), this::showToast);
        viewModel.getCreateSuccess().observe(getViewLifecycleOwner(), s -> { if(Boolean.TRUE.equals(s)){ showToast("Tạo thành công"); requireActivity().getSupportFragmentManager().popBackStack(); }});
    }

    @Override
    public void onDestroyView() { super.onDestroyView(); binding=null; }
} 