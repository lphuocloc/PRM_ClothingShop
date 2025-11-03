package com.example.clothingshop.ui.admin.employee.list;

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

import com.example.clothingshop.databinding.FragmentEmployeeManagementBinding;
import com.example.clothingshop.domain.model.Employee;
import com.example.clothingshop.ui.admin.employee.create.CreateEmployeeActivity;
import com.example.clothingshop.ui.admin.employee.edit.EditEmployeeActivity;
import com.example.clothingshop.ui.common.fragment.BaseFragment;

public class EmployeeManagementFragment extends BaseFragment implements EmployeeManagementAdapter.EmployeeActionListener {

    private FragmentEmployeeManagementBinding binding;
    private EmployeeManagementViewModel viewModel;
    private EmployeeManagementAdapter adapter;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentEmployeeManagementBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override protected void initViews(View view) {
        adapter = new EmployeeManagementAdapter(requireContext(), this);
        binding.rvEmployees.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvEmployees.setAdapter(adapter);
    }

    @Override protected void setupListeners() {
        binding.swipeRefresh.setOnRefreshListener(() -> viewModel.loadEmployees());
        binding.fabAdd.setOnClickListener(v -> startActivity(new Intent(requireContext(), CreateEmployeeActivity.class)));
    }

    @Override protected void observeViewModel() {
        viewModel = new ViewModelProvider(this).get(EmployeeManagementViewModel.class);
        viewModel.getEmployees().observe(getViewLifecycleOwner(), adapter::setItems);
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), l -> binding.swipeRefresh.setRefreshing(l));
        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), this::showToast);
    }

    @Override public void onEdit(Employee employee) {
        Intent i = new Intent(requireContext(), EditEmployeeActivity.class);
        i.putExtra("employee_id", employee.getId());
        startActivity(i);
    }

    @Override public void onDelete(Employee employee) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Xoá nhân viên")
                .setMessage("Bạn có chắc muốn xoá?")
                .setPositiveButton("Xoá", (d,w)-> viewModel.deleteEmployee(employee.getId()))
                .setNegativeButton("Huỷ", null).show();
    }

    @Override public void onResume(){ super.onResume(); if(viewModel!=null) viewModel.loadEmployees(); }
    @Override public void onDestroyView(){ super.onDestroyView(); binding=null; }
} 