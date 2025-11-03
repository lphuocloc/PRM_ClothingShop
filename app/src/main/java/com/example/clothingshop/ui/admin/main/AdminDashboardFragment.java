package com.example.clothingshop.ui.admin.main;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.clothingshop.databinding.FragmentAdminDashboardBinding;
import com.example.clothingshop.domain.model.Admin;
import com.example.clothingshop.domain.model.Order;
import com.example.clothingshop.ui.admin.order.detail.AdminOrderDetailActivity;
import com.example.clothingshop.ui.common.fragment.BaseFragment;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AdminDashboardFragment extends BaseFragment implements RecentOrderAdapter.OnOrderClickListener {

    private FragmentAdminDashboardBinding binding;
    private AdminDashboardViewModel viewModel;
    private RecentOrderAdapter recentOrderAdapter;
    private final NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("vi","VN"));
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    protected void initViews(View view) {
        // Hiển thị ngày hiện tại
        binding.tvDate.setText("Hôm nay: " + dateFormat.format(new Date()));
        
        // Thiết lập RecyclerView cho đơn hàng gần đây
        recentOrderAdapter = new RecentOrderAdapter(requireContext(), this);
        binding.rvRecentOrders.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvRecentOrders.setAdapter(recentOrderAdapter);
    }

    @Override
    protected void setupListeners() {
        binding.swipeRefresh.setOnRefreshListener(() -> {
            if(viewModel!=null) viewModel.loadReport();
        });

        binding.cvProducts.setOnClickListener(v -> startActivity(new Intent(requireContext(), com.example.clothingshop.ui.admin.product.list.ProductManagementActivity.class)));
        binding.cvCategories.setOnClickListener(v -> startActivity(new Intent(requireContext(), com.example.clothingshop.ui.admin.category.list.CategoryManagementActivity.class)));
        binding.cvReports.setOnClickListener(v -> startActivity(new Intent(requireContext(), com.example.clothingshop.ui.admin.report.order.OrderReportActivity.class)));
        binding.cvEmployees.setOnClickListener(v -> startActivity(new Intent(requireContext(), com.example.clothingshop.ui.admin.employee.list.EmployeeManagementActivity.class)));
        binding.cvColors.setOnClickListener(v -> startActivity(new Intent(requireContext(), com.example.clothingshop.ui.admin.attribute.color.list.ColorManagementActivity.class)));
        binding.cvSizes.setOnClickListener(v -> startActivity(new Intent(requireContext(), com.example.clothingshop.ui.admin.attribute.size.list.SizeManagementActivity.class)));
        binding.cvVariants.setOnClickListener(v -> startActivity(new Intent(requireContext(), com.example.clothingshop.ui.admin.product.list.ProductManagementActivity.class)));
    }

    @Override
    protected void observeViewModel() {
        viewModel = new ViewModelProvider(this).get(AdminDashboardViewModel.class);

        viewModel.getTotalOrders().observe(getViewLifecycleOwner(), total -> binding.tvTotalOrders.setText(String.valueOf(total)));
        viewModel.getTotalRevenue().observe(getViewLifecycleOwner(), rev -> binding.tvTotalRevenue.setText(currencyFormat.format(rev)));
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), loading -> binding.swipeRefresh.setRefreshing(loading));
        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), this::showToast);
        viewModel.getAdmin().observe(getViewLifecycleOwner(), this::updateAdminInfo);
        viewModel.getRecentOrders().observe(getViewLifecycleOwner(), orders -> recentOrderAdapter.setOrders(orders));
        
        // Tải dữ liệu khi fragment được tạo
        viewModel.loadReport();
        viewModel.loadAdminInfo();
    }
    
    private void updateAdminInfo(Admin admin) {
        if (admin != null) {
            binding.tvGreeting.setText("Xin chào, " + admin.getFullName());
        }
    }
    
    @Override
    public void onOrderClick(Order order) {
        Intent intent = new Intent(requireContext(), AdminOrderDetailActivity.class);
        intent.putExtra("orderId", order.getId());
        startActivity(intent);
    }

    @Override
    public void onDestroyView() { super.onDestroyView(); binding=null; }
} 