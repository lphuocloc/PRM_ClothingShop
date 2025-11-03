package com.example.clothingshop.ui.customer.order.history;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.clothingshop.databinding.FragmentCustomerOrderListBinding;
import com.example.clothingshop.domain.model.Order;
import com.example.clothingshop.ui.customer.order.detail.CustomerOrderDetailActivity;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;

public class CustomerOrderListFragment extends Fragment implements CustomerOrderAdapter.OrderClickListener {
    private FragmentCustomerOrderListBinding binding;
    private CustomerOrderViewModel viewModel;
    private CustomerOrderAdapter adapter;

    public static CustomerOrderListFragment newInstance() {
        return new CustomerOrderListFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCustomerOrderListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        setupViewModel();
        setupUI();
        observeViewModel();
        
        // Tải danh sách đơn hàng
        viewModel.loadOrders();
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this, 
                new CustomerOrderViewModel.Factory(requireContext()))
                .get(CustomerOrderViewModel.class);
        binding.setViewModel(viewModel);
        binding.setLifecycleOwner(getViewLifecycleOwner());
    }

    private void setupUI() {
        // Thiết lập RecyclerView và adapter
        adapter = new CustomerOrderAdapter(new ArrayList<>(), this, viewModel);
        binding.rvOrders.setAdapter(adapter);
        
        // Thiết lập TabLayout để lọc đơn hàng theo trạng thái
        binding.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                String status = tab.getText().toString();
                viewModel.filterOrdersByStatus(status);
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
                // Không cần xử lý
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
                // Không cần xử lý
            }
        });
    }

    private void observeViewModel() {
        viewModel.getOrders().observe(getViewLifecycleOwner(), orders -> {
            adapter.updateOrders(orders);
        });
        
        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), errorMsg -> {
            if (errorMsg != null && !errorMsg.isEmpty()) {
                Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onOrderClick(Order order) {
        // Chuyển đến màn hình chi tiết đơn hàng
        Intent intent = CustomerOrderDetailActivity.createIntent(requireContext(), order.getId());
        startActivity(intent);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
} 