package com.example.clothingshop.ui.employee.search;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.example.clothingshop.databinding.FragmentEmployeeSearchBinding;
import com.example.clothingshop.ui.common.fragment.BaseFragment;
import com.example.clothingshop.ui.employee.order.list.EmployeeOrderAdapter;

/**
 * Fragment Tìm kiếm cho nhân viên.
 * Hiện tại chỉ hiển thị giao diện tìm kiếm đơn giản.
 */
public class EmployeeSearchFragment extends BaseFragment {

    private FragmentEmployeeSearchBinding binding;
    private EmployeeSearchViewModel viewModel;
    private EmployeeOrderAdapter adapter;

    public EmployeeSearchFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentEmployeeSearchBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    protected void initViews(View view) {
        viewModel = new ViewModelProvider(this).get(EmployeeSearchViewModel.class);

        adapter = new EmployeeOrderAdapter(requireContext(), order -> {
            // Mở dialog cập nhật trạng thái hoặc điều hướng – giữ nguyên hành vi adapter
        });
        binding.rvSearchResults.setAdapter(adapter);
        binding.rvSearchResults.setHasFixedSize(true);
    }

    @Override
    protected void setupListeners() {
        binding.btnSearch.setOnClickListener(v -> {
            String keyword = binding.etKeyword.getText().toString().trim();
            if (keyword.isEmpty()) {
                Toast.makeText(requireContext(), "Vui lòng nhập từ khóa", Toast.LENGTH_SHORT).show();
                return;
            }
            viewModel.search(keyword);
        });
    }

    @Override
    protected void observeViewModel() {
        viewModel.getOrders().observe(getViewLifecycleOwner(), orders -> {
            adapter.setOrders(orders);
            if (orders == null || orders.isEmpty()) {
                Toast.makeText(requireContext(), "Không tìm thấy kết quả", Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getError().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null) {
                Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
} 