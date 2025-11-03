package com.example.clothingshop.ui.admin.order.list;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.clothingshop.databinding.FragmentAdminOrderListBinding;
import com.example.clothingshop.domain.model.Order;
import com.example.clothingshop.ui.common.fragment.BaseFragment;

import java.util.List;

public class AdminOrderListFragment extends BaseFragment implements AdminOrderAdapter.OrderActionListener {

    private FragmentAdminOrderListBinding binding;
    private AdminOrderViewModel viewModel;
    private AdminOrderAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminOrderListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    protected void initViews(View view) {
        adapter = new AdminOrderAdapter(requireContext(), this);
        binding.rvOrders.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvOrders.setAdapter(adapter);
    }

    @Override
    protected void setupListeners() {
        binding.swipeRefresh.setOnRefreshListener(() -> viewModel.loadOrders());
    }

    @Override
    protected void observeViewModel() {
        viewModel = new ViewModelProvider(this).get(AdminOrderViewModel.class);
        viewModel.getOrders().observe(getViewLifecycleOwner(), this::setOrders);
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), l -> binding.swipeRefresh.setRefreshing(l));
        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), this::showToast);
    }

    private void setOrders(List<Order> list){ adapter.setOrders(list); }

    @Override
    public void onDelete(Order order) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Xoá đơn hàng")
                .setMessage("Xác nhận xoá đơn hàng?")
                .setPositiveButton("Xoá", (d,w)-> viewModel.deleteOrder(order.getId()))
                .setNegativeButton("Huỷ", null)
                .show();
    }

    @Override
    public void onDestroyView() { super.onDestroyView(); binding=null; }
} 