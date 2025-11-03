package com.example.clothingshop.ui.employee.order.detail;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.clothingshop.databinding.FragmentEmployeeOrderDetailBinding;
import com.example.clothingshop.domain.model.Order;
import com.example.clothingshop.domain.model.OrderItem;
import com.example.clothingshop.domain.usecase.order.employee.UpdateOrderStatusUseCase;
import com.example.clothingshop.ui.common.fragment.BaseFragment;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class EmployeeOrderDetailFragment extends BaseFragment {

    private static final String ARG_ORDER_ID = "order_id";
    
    private FragmentEmployeeOrderDetailBinding binding;
    private OrderDetailViewModel viewModel;
    private String orderId;
    
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
    private final NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
    
    public static EmployeeOrderDetailFragment newInstance(String orderId) {
        EmployeeOrderDetailFragment fragment = new EmployeeOrderDetailFragment();
        Bundle args = new Bundle();
        args.putString(ARG_ORDER_ID, orderId);
        fragment.setArguments(args);
        return fragment;
    }
    
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            orderId = getArguments().getString(ARG_ORDER_ID);
        }
    }
    
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentEmployeeOrderDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }
    
    @Override
    protected void initViews(View view) {
        // Khởi tạo RecyclerView cho danh sách sản phẩm
        binding.rvOrderItems.setLayoutManager(new LinearLayoutManager(requireContext()));
        
        // Khởi tạo spinner cho trạng thái đơn hàng
        List<String> statusOptions = Arrays.asList("Pending", "Processing", "Shipped", "Completed", "Cancelled");
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_spinner_item, statusOptions);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerStatus.setAdapter(statusAdapter);
    }
    
    @Override
    protected void setupListeners() {
        // Xử lý sự kiện nút cập nhật trạng thái
        binding.btnUpdateStatus.setOnClickListener(v -> {
            String newStatus = binding.spinnerStatus.getSelectedItem().toString();
            updateOrderStatus(newStatus);
        });
    }
    
    @Override
    protected void observeViewModel() {
        viewModel = new ViewModelProvider(this).get(OrderDetailViewModel.class);
        
        // Tải thông tin đơn hàng
        if (orderId != null) {
            viewModel.loadOrderDetails(orderId);
        }
        
        // Quan sát thông tin đơn hàng
        viewModel.getOrder().observe(getViewLifecycleOwner(), this::displayOrderInfo);
        
        // Quan sát danh sách sản phẩm trong đơn hàng
        viewModel.getOrderItems().observe(getViewLifecycleOwner(), this::displayOrderItems);
        
        // Quan sát thông báo lỗi
        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), message -> {
            if (message != null && !message.isEmpty()) {
                showToast(message);
            }
        });
        
        // Quan sát trạng thái loading
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            binding.scrollView.setVisibility(isLoading ? View.GONE : View.VISIBLE);
        });
    }
    
    private void displayOrderInfo(Order order) {
        if (order == null) return;
        
        // Hiển thị thông tin đơn hàng
        binding.tvOrderId.setText("Đơn hàng #" + order.getId().substring(4));
        binding.tvOrderDate.setText(dateFormat.format(order.getOrderDate()));
        binding.tvOrderStatus.setText(getStatusText(order.getStatus()));
        
        // Hiển thị thông tin người nhận
        binding.tvRecipientName.setText(order.getRecipientName());
        binding.tvRecipientPhone.setText(order.getRecipientPhone());
        
        // Hiển thị địa chỉ giao hàng
        if (order.getRecipientAddress() != null) {
            String address = order.getRecipientAddress().getStreet() + ", " +
                    order.getRecipientAddress().getDistrict() + ", " +
                    order.getRecipientAddress().getCity();
            binding.tvRecipientAddress.setText(address);
        }
        
        // Hiển thị phương thức thanh toán
        binding.tvPaymentMethod.setText(order.getPaymentMethod());
        binding.tvPaymentStatus.setText(order.getPaymentStatus());
        
        // Thiết lập giá trị mặc định cho spinner
        setSpinnerDefaultValue(order.getStatus());
        
        // Ẩn nút cập nhật nếu đơn hàng đã hoàn thành hoặc đã hủy
        if ("Completed".equals(order.getStatus()) || "Cancelled".equals(order.getStatus())) {
            binding.btnUpdateStatus.setVisibility(View.GONE);
            binding.spinnerStatus.setEnabled(false);
        } else {
            binding.btnUpdateStatus.setVisibility(View.VISIBLE);
            binding.spinnerStatus.setEnabled(true);
        }
    }
    
    private void displayOrderItems(List<OrderItem> items) {
        if (items == null || items.isEmpty()) {
            binding.tvEmptyItems.setVisibility(View.VISIBLE);
            binding.rvOrderItems.setVisibility(View.GONE);
            binding.tvTotalAmount.setText(currencyFormat.format(0));
            return;
        }
        
        binding.tvEmptyItems.setVisibility(View.GONE);
        binding.rvOrderItems.setVisibility(View.VISIBLE);
        
        // Tính tổng tiền
        double totalAmount = 0;
        for (OrderItem item : items) {
            if (item.getTotalPrice() != null) {
                totalAmount += item.getTotalPrice().getAmount().doubleValue();
            }
        }
        binding.tvTotalAmount.setText(currencyFormat.format(totalAmount));
        
        // Hiển thị danh sách sản phẩm
        OrderItemAdapter adapter = new OrderItemAdapter(requireContext(), items);
        binding.rvOrderItems.setAdapter(adapter);
    }
    
    private void setSpinnerDefaultValue(String status) {
        ArrayAdapter adapter = (ArrayAdapter) binding.spinnerStatus.getAdapter();
        if (adapter != null) {
            int position = adapter.getPosition(status);
            if (position >= 0) {
                binding.spinnerStatus.setSelection(position);
            }
        }
    }
    
    private void updateOrderStatus(String newStatus) {
        Order currentOrder = viewModel.getOrder().getValue();
        if (currentOrder == null) return;
        
        String currentStatus = currentOrder.getStatus();
        if (currentStatus.equals(newStatus)) {
            showToast("Trạng thái không thay đổi");
            return;
        }
        
        // Hiển thị dialog xác nhận
        new AlertDialog.Builder(requireContext())
                .setTitle("Cập nhật trạng thái")
                .setMessage("Bạn có chắc chắn muốn cập nhật trạng thái đơn hàng từ " + 
                        getStatusText(currentStatus) + " sang " + getStatusText(newStatus) + "?")
                .setPositiveButton("Cập nhật", (dialog, which) -> {
                    // Tạo repository và usecase tại chỗ để cập nhật trạng thái
                    UpdateOrderStatusUseCase updateOrderStatusUseCase = new UpdateOrderStatusUseCase(
                            new com.example.clothingshop.data.repository.OrderRepository(requireContext()));
                    
                    showLoading();
                    updateOrderStatusUseCase.execute(orderId, newStatus, new UpdateOrderStatusUseCase.UseCaseCallback<Void>() {
                        @Override
                        public void onSuccess(Void result) {
                            hideLoading();
                            showToast("Cập nhật trạng thái thành công");
                            // Tải lại thông tin đơn hàng
                            viewModel.loadOrderDetails(orderId);
                        }
                        
                        @Override
                        public void onError(String message) {
                            hideLoading();
                            showToast("Lỗi: " + message);
                        }
                    });
                })
                .setNegativeButton("Hủy", null)
                .show();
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