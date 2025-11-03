package com.example.clothingshop.ui.admin.attribute.color.list;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.clothingshop.databinding.FragmentColorManagementBinding;
import com.example.clothingshop.domain.model.Color;
import com.example.clothingshop.ui.admin.attribute.color.create.CreateColorFragment;
import com.example.clothingshop.ui.admin.attribute.color.edit.EditColorFragment;
import com.example.clothingshop.ui.common.fragment.BaseFragment;

public class ColorManagementFragment extends BaseFragment implements ColorManagementAdapter.ColorActionListener {

    private FragmentColorManagementBinding binding;
    private ColorManagementViewModel viewModel;
    private ColorManagementAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentColorManagementBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    protected void initViews(View view) {
        adapter = new ColorManagementAdapter(requireContext(), this);
        binding.rvColors.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvColors.setAdapter(adapter);
    }

    @Override
    protected void setupListeners() {
        binding.swipeRefresh.setOnRefreshListener(() -> viewModel.loadColors());
        binding.fabAdd.setOnClickListener(v -> navigateToCreate());
    }

    private void navigateToCreate() {
        requireActivity().getSupportFragmentManager()
                .beginTransaction()
                .replace(((ViewGroup)getView().getParent()).getId(), new CreateColorFragment())
                .addToBackStack(null)
                .commit();
    }

    private void navigateToEdit(String colorId) {
        requireActivity().getSupportFragmentManager()
                .beginTransaction()
                .replace(((ViewGroup)getView().getParent()).getId(), EditColorFragment.newInstance(colorId))
                .addToBackStack(null)
                .commit();
    }

    @Override
    protected void observeViewModel() {
        viewModel = new ViewModelProvider(this).get(ColorManagementViewModel.class);
        viewModel.getColors().observe(getViewLifecycleOwner(), adapter::setItems);
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), l -> binding.swipeRefresh.setRefreshing(l));
        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), this::showToast);
    }

    @Override public void onEdit(Color color) { navigateToEdit(color.getId()); }

    @Override public void onDelete(Color color) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Xoá màu")
                .setMessage("Bạn chắc?")
                .setPositiveButton("Xoá", (d,w)-> viewModel.deleteColor(color.getId()))
                .setNegativeButton("Huỷ", null)
                .show();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (viewModel != null) viewModel.loadColors();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
} 