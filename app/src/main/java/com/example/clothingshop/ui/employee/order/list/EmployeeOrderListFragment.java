package com.example.clothingshop.ui.employee.order.list;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.example.clothingshop.R;
import com.example.clothingshop.databinding.FragmentEmployeeOrderListBinding;
import com.example.clothingshop.domain.model.Order;
import com.example.clothingshop.domain.usecase.order.employee.UpdateOrderStatusUseCase;
import com.example.clothingshop.ui.common.fragment.BaseFragment;
import com.google.android.material.chip.Chip;
import com.google.android.material.tabs.TabLayout;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class EmployeeOrderListFragment extends BaseFragment implements EmployeeOrderAdapter.OrderActionListener {

    private FragmentEmployeeOrderListBinding binding;
    private EmployeeOrderViewModel viewModel;
    private EmployeeOrderAdapter adapter;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    private final Calendar calendar = Calendar.getInstance();

    public static EmployeeOrderListFragment newInstance() {
        return new EmployeeOrderListFragment();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentEmployeeOrderListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }

    @Override
    protected void initViews(View view) {
        // Khởi tạo RecyclerView và adapter
        adapter = new EmployeeOrderAdapter(requireContext(), this);
        binding.rvOrders.setAdapter(adapter);

        // Thiết lập TabLayout cho tìm kiếm
        binding.tabSearchType.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                updateSearchLayout(tab.getPosition());
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });

        // Thiết lập DatePicker cho tìm kiếm theo ngày
        binding.etDateSearch.setOnClickListener(v -> showDatePicker());
    }

    @Override
    protected void setupListeners() {
        // Xử lý tìm kiếm theo số điện thoại
        binding.btnSearchPhone.setOnClickListener(v -> {
            String phone = binding.etPhoneSearch.getText().toString().trim();
            if (phone.isEmpty()) {
                showToast("Vui lòng nhập số điện thoại");
                return;
            }
            viewModel.searchOrdersByPhone(phone);
        });

        // Xử lý tìm kiếm theo ngày
        binding.btnSearchDate.setOnClickListener(v -> {
            String dateString = binding.etDateSearch.getText().toString().trim();
            if (dateString.isEmpty()) {
                showToast("Vui lòng chọn ngày");
                return;
            }
            try {
                Date date = dateFormat.parse(dateString);
                if (date != null) {
                    viewModel.searchOrdersByDate(date);
                }
            } catch (Exception e) {
                showToast("Ngày không hợp lệ");
            }
        });

        // Xử lý lọc theo trạng thái
        binding.chipAll.setOnClickListener(v -> viewModel.loadAllOrders());
        binding.chipPending.setOnClickListener(v -> viewModel.loadOrdersByStatus("Pending"));
        binding.chipProcessing.setOnClickListener(v -> viewModel.loadOrdersByStatus("Processing"));
        binding.chipShipped.setOnClickListener(v -> viewModel.loadOrdersByStatus("Shipped"));
        binding.chipCompleted.setOnClickListener(v -> viewModel.loadOrdersByStatus("Completed"));
        binding.chipCancelled.setOnClickListener(v -> viewModel.loadOrdersByStatus("Cancelled"));
    }

    @Override
    protected void observeViewModel() {
        viewModel = new ViewModelProvider(this).get(EmployeeOrderViewModel.class);

        // Quan sát danh sách đơn hàng
        viewModel.getOrders().observe(getViewLifecycleOwner(), this::updateOrdersList);

        // Quan sát thông báo lỗi
        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), message -> {
            if (message != null && !message.isEmpty()) {
                showToast(message);
            }
        });

        // Quan sát trạng thái loading
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        });
    }

    private void updateOrdersList(List<Order> orders) {
        if (orders == null || orders.isEmpty()) {
            binding.tvEmptyOrders.setVisibility(View.VISIBLE);
            binding.rvOrders.setVisibility(View.GONE);
        } else {
            binding.tvEmptyOrders.setVisibility(View.GONE);
            binding.rvOrders.setVisibility(View.VISIBLE);
            adapter.setOrders(orders);
        }
    }

    private void updateSearchLayout(int position) {
        if (position == 0) {
            // Tìm kiếm theo số điện thoại
            binding.layoutSearchPhone.setVisibility(View.VISIBLE);
            binding.layoutSearchDate.setVisibility(View.GONE);
        } else {
            // Tìm kiếm theo ngày
            binding.layoutSearchPhone.setVisibility(View.GONE);
            binding.layoutSearchDate.setVisibility(View.VISIBLE);
        }
    }

    private void showDatePicker() {
        // Sử dụng MaterialDatePicker giao diện sáng, tránh nền đen khó đọc
        com.google.android.material.datepicker.MaterialDatePicker<Long> picker =
                com.google.android.material.datepicker.MaterialDatePicker.Builder
                        .datePicker()
                        .setTitleText("Chọn ngày")
                        .setSelection(calendar.getTimeInMillis())
                        .build();

        picker.addOnPositiveButtonClickListener(selection -> {
            if (selection != null) {
                calendar.setTimeInMillis(selection);
                binding.etDateSearch.setText(dateFormat.format(calendar.getTime()));
            }
        });

        picker.show(getParentFragmentManager(), "DATE_PICKER");
    }

    @Override
    public void onUpdateStatusClicked(Order order) {
        showUpdateStatusDialog(order);
    }

    private void showUpdateStatusDialog(Order order) {
        String currentStatus = order.getStatus();
        String nextStatus = getNextStatus(currentStatus);

        if (nextStatus == null) {
            showToast("Không thể cập nhật trạng thái đơn hàng này");
            return;
        }

        new AlertDialog.Builder(requireContext())
                .setTitle("Cập nhật trạng thái")
                .setMessage("Bạn có muốn cập nhật đơn hàng từ " + getStatusText(currentStatus) + 
                        " sang " + getStatusText(nextStatus) + "?")
                .setPositiveButton("Cập nhật", (dialog, which) -> {
                    // Tạo repository và usecase tại chỗ để cập nhật trạng thái
                    UpdateOrderStatusUseCase updateOrderStatusUseCase = new UpdateOrderStatusUseCase(
                            new com.example.clothingshop.data.repository.OrderRepository(requireContext()));
                    
                    updateOrderStatusUseCase.execute(order.getId(), nextStatus, new UpdateOrderStatusUseCase.UseCaseCallback<Void>() {
                        @Override
                        public void onSuccess(Void result) {
                            showToast("Cập nhật trạng thái thành công");
                            // Tải lại danh sách đơn hàng
                            viewModel.loadAllOrders();
                        }

                        @Override
                        public void onError(String message) {
                            showToast("Lỗi: " + message);
                        }
                    });
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private String getNextStatus(String currentStatus) {
        switch (currentStatus) {
            case "Pending":
                return "Processing";
            case "Processing":
                return "Shipped";
            case "Shipped":
                return "Completed";
            default:
                return null;
        }
    }

    private String getStatusText(String status) {
        switch (status) {
            case "Pending":
                return "Chờ xử lý";
            case "Processing":
                return "Đang xử lý";
            case "Shipped":
                return "Đang giao";
            case "Completed":
                return "Đã giao";
            case "Cancelled":
                return "Đã hủy";
            default:
                return status;
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
} 