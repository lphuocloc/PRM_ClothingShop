package com.example.clothingshop.ui.admin.variant.list;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.clothingshop.databinding.FragmentVariantManagementBinding;
import com.example.clothingshop.domain.model.ProductVariant;
import com.example.clothingshop.ui.admin.variant.create.CreateVariantActivity;
import com.example.clothingshop.ui.admin.variant.edit.EditVariantActivity;
import com.example.clothingshop.ui.common.fragment.BaseFragment;

public class VariantManagementFragment extends BaseFragment implements VariantManagementAdapter.VariantActionListener {

    private static final String ARG_PRODUCT_ID = "product_id";

    public static VariantManagementFragment newInstance(String productId){
        VariantManagementFragment f = new VariantManagementFragment();
        Bundle b = new Bundle(); b.putString(ARG_PRODUCT_ID, productId); f.setArguments(b);
        return f;
    }

    private FragmentVariantManagementBinding binding;
    private VariantManagementViewModel viewModel;
    private VariantManagementAdapter adapter;
    private String productId;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentVariantManagementBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override protected void initViews(View view) {
        productId = getArguments()!=null? getArguments().getString(ARG_PRODUCT_ID):null;
        adapter = new VariantManagementAdapter(requireContext(), this);
        binding.rvVariants.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvVariants.setAdapter(adapter);
    }

    @Override protected void setupListeners() {
        binding.swipeRefresh.setOnRefreshListener(() -> viewModel.loadVariants());
        binding.fabAdd.setOnClickListener(v -> {
            Intent i = new Intent(requireContext(), CreateVariantActivity.class);
            i.putExtra("product_id", productId);
            startActivity(i);
        });
    }

    @Override protected void observeViewModel() {
        viewModel = new ViewModelProvider(this, new VariantManagementViewModel.Factory(requireActivity().getApplication(), productId)).get(VariantManagementViewModel.class);
        viewModel.getVariants().observe(getViewLifecycleOwner(), adapter::setItems);
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), l -> binding.swipeRefresh.setRefreshing(l));
        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), this::showToast);
    }

    @Override public void onEdit(ProductVariant variant) {
        Intent i = new Intent(requireContext(), EditVariantActivity.class);
        i.putExtra("variant_id", variant.getId());
        startActivity(i);
    }

    @Override public void onDelete(ProductVariant variant) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Xoá biến thể")
                .setMessage("Bạn có chắc muốn xoá?")
                .setPositiveButton("Xoá", (d,w) -> viewModel.deleteVariant(variant.getId()))
                .setNegativeButton("Huỷ", null).show();
    }

    @Override public void onResume(){ super.onResume(); if(viewModel!=null) viewModel.loadVariants(); }

    @Override public void onDestroyView(){ super.onDestroyView(); binding=null; }
} 