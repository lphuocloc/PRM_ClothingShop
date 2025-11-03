package com.example.clothingshop.ui.customer.order.detail;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.clothingshop.databinding.FragmentCustomerOrderDetailBinding;
import com.example.clothingshop.domain.model.OrderItem;
import com.example.clothingshop.domain.model.OrderWithItems;
import com.example.clothingshop.ui.common.util.ImageUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CustomerOrderDetailFragment extends Fragment {
    private FragmentCustomerOrderDetailBinding binding;
    private OrderDetailViewModel viewModel;
    private OrderItemAdapter adapter;
    
    private static final String ARG_ORDER_ID = "arg_order_id";
    
    public static CustomerOrderDetailFragment newInstance(String orderId) {
        CustomerOrderDetailFragment fragment = new CustomerOrderDetailFragment();
        Bundle args = new Bundle();
        args.putString(ARG_ORDER_ID, orderId);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCustomerOrderDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        setupViewModel();
        setupUI();
        observeViewModel();
        
        // Tải thông tin chi tiết đơn hàng
        String orderId = getArguments() != null ? getArguments().getString(ARG_ORDER_ID) : null;
        if (orderId != null) {
            viewModel.loadOrderDetails(orderId);
        } else {
            Toast.makeText(requireContext(), "Không tìm thấy thông tin đơn hàng", Toast.LENGTH_SHORT).show();
            requireActivity().finish();
        }
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this, 
                new OrderDetailViewModel.Factory(requireContext()))
                .get(OrderDetailViewModel.class);
        binding.setViewModel(viewModel);
        binding.setLifecycleOwner(getViewLifecycleOwner());
    }

    private void setupUI() {
        // Thiết lập RecyclerView và adapter cho danh sách sản phẩm
        adapter = new OrderItemAdapter(new ArrayList<>(), viewModel);
        binding.rvOrderItems.setAdapter(adapter);
    }

    private void observeViewModel() {
        viewModel.getOrderWithItems().observe(getViewLifecycleOwner(), this::updateUI);
        
        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), errorMsg -> {
            if (errorMsg != null && !errorMsg.isEmpty()) {
                Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void updateUI(OrderWithItems orderWithItems) {
        if (orderWithItems == null || orderWithItems.order == null) {
            return;
        }
        
        // Cập nhật thông tin đơn hàng
        String orderId = orderWithItems.order.getId();
        if (orderId != null && orderId.length() > 8) {
            orderId = "#" + orderId.substring(orderId.length() - 8).toUpperCase();
        }
        binding.tvOrderId.setText(orderId);
        
        // Ngày đặt hàng
        if (orderWithItems.order.getOrderDate() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            binding.tvOrderDate.setText(sdf.format(orderWithItems.order.getOrderDate()));
        } else {
            binding.tvOrderDate.setText("N/A");
        }
        
        // Phương thức thanh toán
        binding.tvPaymentMethod.setText(orderWithItems.order.getPaymentMethod());
        
        // Trạng thái đơn hàng
        binding.tvStatus.setText(viewModel.getLocalizedStatus(orderWithItems.order.getStatus()));
        
        // Đặt màu cho trạng thái
        int colorResId;
        switch (orderWithItems.order.getStatus()) {
            case "Processing":
                colorResId = android.R.color.holo_blue_dark;
                break;
            case "Shipped":
                colorResId = android.R.color.holo_orange_dark;
                break;
            case "Completed":
                colorResId = android.R.color.holo_green_dark;
                break;
            case "Cancelled":
                colorResId = android.R.color.holo_red_dark;
                break;
            default:
                colorResId = android.R.color.darker_gray;
                break;
        }
        binding.tvStatus.setTextColor(requireContext().getResources().getColor(colorResId));
        
        // Thông tin người nhận
        binding.tvRecipientName.setText(orderWithItems.order.getRecipientName());
        binding.tvRecipientPhone.setText(orderWithItems.order.getRecipientPhone());
        
        // Địa chỉ giao hàng
        if (orderWithItems.order.getRecipientAddress() != null) {
            binding.tvAddress.setText(orderWithItems.order.getRecipientAddress().toString());
        } else {
            binding.tvAddress.setText("N/A");
        }
        
        // Tổng tiền
        if (orderWithItems.order.getTotalAmount() != null) {
            String formattedTotal = String.format(Locale.getDefault(), "%,.0f %s", 
                    orderWithItems.order.getTotalAmount().getAmount(),
                    orderWithItems.order.getTotalAmount().getCurrency());
            binding.tvTotalPrice.setText(formattedTotal);
        } else {
            binding.tvTotalPrice.setText("0 đ");
        }
        
        // Cập nhật danh sách sản phẩm
        if (orderWithItems.items != null) {
            adapter.updateItems(orderWithItems.items);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
    
    // Adapter cho danh sách sản phẩm trong đơn hàng
    private static class OrderItemAdapter extends androidx.recyclerview.widget.RecyclerView.Adapter<OrderItemAdapter.OrderItemViewHolder> {
        private List<OrderItem> items;
        private final OrderDetailViewModel viewModel;

        OrderItemAdapter(List<OrderItem> items, OrderDetailViewModel viewModel) {
            this.items = items;
            this.viewModel = viewModel;
        }

        @NonNull
        @Override
        public OrderItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            com.example.clothingshop.databinding.ItemOrderDetailBinding binding = 
                    com.example.clothingshop.databinding.ItemOrderDetailBinding.inflate(
                    LayoutInflater.from(parent.getContext()), parent, false);
            return new OrderItemViewHolder(binding);
        }

        @Override
        public void onBindViewHolder(@NonNull OrderItemViewHolder holder, int position) {
            OrderItem item = items.get(position);
            holder.bind(item);
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        void updateItems(List<OrderItem> newItems) {
            this.items = newItems;
            notifyDataSetChanged();
        }

        class OrderItemViewHolder extends androidx.recyclerview.widget.RecyclerView.ViewHolder {
            private final com.example.clothingshop.databinding.ItemOrderDetailBinding binding;

            OrderItemViewHolder(com.example.clothingshop.databinding.ItemOrderDetailBinding binding) {
                super(binding.getRoot());
                this.binding = binding;
            }

            void bind(OrderItem item) {
                binding.setItem(item);
                binding.setViewModel(viewModel);
                
                // Hiển thị tên sản phẩm
                binding.tvProductName.setText(viewModel.getProductName(item));
                
                // Hiển thị thông tin biến thể
                binding.tvVariantInfo.setText(viewModel.getVariantInfo(item));
                
                // Hiển thị số lượng
                binding.tvQuantity.setText(String.format(Locale.getDefault(), "Số lượng: %d", item.getQuantity()));
                
                // Hiển thị giá
                if (item.getTotalPrice() != null) {
                    String formattedPrice = String.format(Locale.getDefault(), "%,.0f %s", 
                            item.getTotalPrice().getAmount(),
                            item.getTotalPrice().getCurrency());
                    binding.tvPrice.setText(formattedPrice);
                } else {
                    binding.tvPrice.setText("0 đ");
                }
                
                // Hiển thị hình ảnh
                String imageUrl = viewModel.getProductImageUrl(item);
                if (imageUrl != null && !imageUrl.isEmpty()) {
                    ImageUtils.loadImage(binding.getRoot().getContext(), imageUrl, binding.ivProduct);
                } else {
                    binding.ivProduct.setImageResource(android.R.drawable.ic_menu_gallery);
                }
                
                binding.executePendingBindings();
            }
        }
    }
} 