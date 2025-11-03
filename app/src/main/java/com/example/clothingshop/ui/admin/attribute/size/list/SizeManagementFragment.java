package com.example.clothingshop.ui.admin.attribute.size.list;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.clothingshop.databinding.FragmentSizeManagementBinding;
import com.example.clothingshop.domain.model.Size;
import com.example.clothingshop.ui.admin.attribute.size.create.CreateSizeFragment;
import com.example.clothingshop.ui.admin.attribute.size.edit.EditSizeFragment;
import com.example.clothingshop.ui.common.fragment.BaseFragment;

public class SizeManagementFragment extends BaseFragment implements SizeManagementAdapter.SizeActionListener {

    private FragmentSizeManagementBinding binding;
    private SizeManagementViewModel viewModel;
    private SizeManagementAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSizeManagementBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    protected void initViews(View view) {
        adapter = new SizeManagementAdapter(requireContext(), this);
        binding.rvSizes.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvSizes.setAdapter(adapter);
    }

    @Override
    protected void setupListeners() {
        binding.swipeRefresh.setOnRefreshListener(() -> viewModel.loadSizes());
        binding.fabAdd.setOnClickListener(v -> navigateToCreate());
    }

    private void navigateToCreate(){
        requireActivity().getSupportFragmentManager()
                .beginTransaction()
                .replace(((ViewGroup)getView().getParent()).getId(), new CreateSizeFragment())
                .addToBackStack(null)
                .commit();
    }

    private void navigateToEdit(String sizeId){
        requireActivity().getSupportFragmentManager()
                .beginTransaction()
                .replace(((ViewGroup)getView().getParent()).getId(), EditSizeFragment.newInstance(sizeId))
                .addToBackStack(null)
                .commit();
    }

    @Override
    protected void observeViewModel() {
        viewModel = new ViewModelProvider(this).get(SizeManagementViewModel.class);
        viewModel.getSizes().observe(getViewLifecycleOwner(), adapter::setItems);
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), l -> binding.swipeRefresh.setRefreshing(l));
        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), this::showToast);
    }

    @Override public void onEdit(Size s){ navigateToEdit(s.getId()); }

    @Override public void onDelete(Size s){ new AlertDialog.Builder(requireContext()).setTitle("Xoá kích thước").setMessage("Bạn chắc?")
            .setPositiveButton("Xoá", (d,w)-> viewModel.deleteSize(s.getId()))
            .setNegativeButton("Huỷ", null).show(); }

    @Override public void onResume(){ super.onResume(); if(viewModel!=null) viewModel.loadSizes(); }
    @Override public void onDestroyView(){ super.onDestroyView(); binding=null; }
} 