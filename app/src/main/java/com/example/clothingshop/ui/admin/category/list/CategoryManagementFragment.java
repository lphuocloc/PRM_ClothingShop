package com.example.clothingshop.ui.admin.category.list;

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

import com.example.clothingshop.databinding.FragmentCategoryManagementBinding;
import com.example.clothingshop.domain.model.Category;
import com.example.clothingshop.ui.admin.category.create.CreateCategoryActivity;
import com.example.clothingshop.ui.admin.category.edit.EditCategoryActivity;
import com.example.clothingshop.ui.common.fragment.BaseFragment;

public class CategoryManagementFragment extends BaseFragment implements CategoryManagementAdapter.CategoryActionListener {

    private FragmentCategoryManagementBinding binding;
    private CategoryManagementViewModel viewModel;
    private CategoryManagementAdapter adapter;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCategoryManagementBinding.inflate(inflater, container, false); return binding.getRoot(); }

    @Override protected void initViews(View view) {
        adapter = new CategoryManagementAdapter(requireContext(), this);
        binding.rvCategories.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvCategories.setAdapter(adapter);
    }

    @Override protected void setupListeners() {
        binding.swipeRefresh.setOnRefreshListener(() -> viewModel.loadCategories());
        binding.fabAdd.setOnClickListener(v -> startActivity(new Intent(requireContext(), CreateCategoryActivity.class)));
    }

    @Override protected void observeViewModel() {
        viewModel = new ViewModelProvider(this).get(CategoryManagementViewModel.class);
        viewModel.getCategories().observe(getViewLifecycleOwner(), adapter::setItems);
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), l -> binding.swipeRefresh.setRefreshing(l));
        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), this::showToast);
    }

    @Override public void onEdit(Category category) {
        Intent i = new Intent(requireContext(), EditCategoryActivity.class); i.putExtra("category_id", category.getId()); startActivity(i);
    }

    @Override public void onDelete(Category category) {
        new AlertDialog.Builder(requireContext()).setTitle("Xoá danh mục").setMessage("Bạn chắc?").setPositiveButton("Xoá", (d,w)-> viewModel.deleteCategory(category.getId())).setNegativeButton("Huỷ", null).show();
    }

    @Override public void onResume(){ super.onResume(); if(viewModel!=null) viewModel.loadCategories(); }
    @Override public void onDestroyView(){ super.onDestroyView(); binding=null; }
} 