package com.example.clothingshop.ui.admin.attribute.size.create;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.example.clothingshop.databinding.FragmentCreateSizeBinding;
import com.example.clothingshop.ui.common.fragment.BaseFragment;

public class CreateSizeFragment extends BaseFragment {

    private FragmentCreateSizeBinding binding;
    private CreateSizeViewModel viewModel;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState){
        binding = FragmentCreateSizeBinding.inflate(inflater, container, false); return binding.getRoot(); }

    @Override protected void initViews(View view){}

    @Override protected void setupListeners(){ binding.btnCreate.setOnClickListener(v -> createSize()); }

    private void createSize(){
        String name = binding.etName.getText()!=null? binding.etName.getText().toString().trim():"";
        if(TextUtils.isEmpty(name)){ binding.tilName.setError("Nhập tên kích thước"); return; } else binding.tilName.setError(null);
        viewModel.createSize(name);
    }

    @Override protected void observeViewModel(){ viewModel = new ViewModelProvider(this).get(CreateSizeViewModel.class);
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), l -> binding.btnCreate.setEnabled(!l));
        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), this::showToast);
        viewModel.getCreateSuccess().observe(getViewLifecycleOwner(), s -> { if(Boolean.TRUE.equals(s)){ showToast("Tạo thành công"); requireActivity().getSupportFragmentManager().popBackStack(); }}); }

    @Override public void onDestroyView(){ super.onDestroyView(); binding=null; }
} 