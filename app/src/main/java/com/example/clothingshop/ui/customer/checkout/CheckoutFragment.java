package com.example.clothingshop.ui.customer.checkout;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.clothingshop.R;
import com.example.clothingshop.databinding.FragmentCheckoutBinding;
import com.example.clothingshop.domain.model.Address;
import com.example.clothingshop.domain.model.CartItem;
import com.example.clothingshop.ui.customer.order.history.CustomerOrderListActivity;
import com.example.clothingshop.ui.customer.payment.ZaloPayActivity;

import java.util.ArrayList;
import java.util.List;
import android.util.Log;

public class CheckoutFragment extends Fragment {
    private FragmentCheckoutBinding binding;
    private CheckoutViewModel viewModel;
    private CheckoutAdapter adapter;
    private boolean isCartLoaded = false;
    private String deliveryPhoneNumber;

    public static CheckoutFragment newInstance() {
        return new CheckoutFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCheckoutBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        setupViewModel();
        setupUI();
        setupListeners();
        observeViewModel();
        
        // Tải dữ liệu giỏ hàng
        viewModel.loadCartItems();
        

        // Khi người dùng thay đổi input
        binding.etDeliveryPhone.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                deliveryPhoneNumber = s.toString();
            }
            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });

        viewModel.getDeliveryPhoneNumber().observe(getViewLifecycleOwner(), phone -> {
            if (phone != null && !phone.isEmpty()) {
                binding.etDeliveryPhone.setText(phone);
            }
        });
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(requireActivity(), 
                new CheckoutViewModel.Factory(requireContext()))
                .get(CheckoutViewModel.class);
        binding.setViewModel(viewModel);
        binding.setLifecycleOwner(getViewLifecycleOwner());
    }
    
    private void setupUI() {
        // Thiết lập RecyclerView và adapter cho danh sách sản phẩm
        adapter = new CheckoutAdapter(new ArrayList<>());
        binding.rvCheckoutItems.setAdapter(adapter);
    }

    private void setupListeners() {
        // Nút chuyển đến màn hình thay đổi địa chỉ
        binding.btnChangeAddress.setOnClickListener(v -> {
            if (getActivity() instanceof CheckoutActivity) {
                ((CheckoutActivity) getActivity()).openAddressSelection();
            }
        });
        
        // Thiết lập RadioGroup cho phương thức thanh toán
        binding.rgPaymentMethods.setOnCheckedChangeListener((group, checkedId) -> {
            RadioButton radioButton = binding.getRoot().findViewById(checkedId);
            if (radioButton != null) {
                viewModel.setPaymentMethod(radioButton.getText().toString());
            }
        });
        
        // Nút đặt hàng
        binding.btnPlaceOrder.setOnClickListener(v -> {
            String phoneInput = binding.etDeliveryPhone.getText().toString().trim();
            viewModel.setDeliveryPhoneNumber(phoneInput);
            
            // Nếu chọn ZaloPay, xử lý khác
            if (binding.rbZalopay.isChecked()) {
                handleZaloPayOrder();
            } else {
                viewModel.placeOrder();
            }
        });
    }

    private void handleZaloPayOrder() {
        if (!validateOrderInfo()) {
            return;
        }
        
        // Hiển thị đang tải
        viewModel.setLoading(true);

        // Tạo đơn hàng với trạng thái thanh toán Unpaid
        viewModel.placeOrderWithoutCheckout(result -> {
            // Đảm bảo thực thi trên main thread
            requireActivity().runOnUiThread(() -> {
                viewModel.setLoading(false);
                if (result.isSuccess()) {
                    String orderId = result.getData();
                    String totalAmount = viewModel.getTotalPrice().getValue();
                    
                    // Xử lý chuỗi tổng tiền: loại bỏ "đ" và dấu phẩy để nhận được số nguyên
                    String cleanAmount = totalAmount.replaceAll("[^\\d]", "");
                    Log.d("CheckoutFragment", "Original amount: " + totalAmount + ", Cleaned amount: " + cleanAmount);
                    
                    // Chuyển sang màn hình ZaloPay
                    Intent intent = new Intent(requireContext(), ZaloPayActivity.class);
                    intent.putExtra("orderId", orderId);
                    intent.putExtra("totalAmount", cleanAmount); // Gửi số tiền dạng số nguyên
                    startActivity(intent);
                    requireActivity().finish();
                } else {
                    Toast.makeText(requireContext(), 
                            "Không thể tạo đơn hàng: " + result.getMessage(), 
                            Toast.LENGTH_SHORT).show();
                }
            });
        });
    }
    
    private boolean validateOrderInfo() {
        String phoneInput = binding.etDeliveryPhone.getText().toString().trim();
        if (phoneInput.isEmpty()) {
            Toast.makeText(requireContext(), "Vui lòng nhập số điện thoại người nhận", Toast.LENGTH_SHORT).show();
            return false;
        }
        
        if (viewModel.getDeliveryAddress().getValue() == null) {
            Toast.makeText(requireContext(), "Vui lòng chọn địa chỉ giao hàng", Toast.LENGTH_SHORT).show();
            return false;
        }
        
        return true;
    }

    private void observeViewModel() {
        viewModel.getCartItems().observe(getViewLifecycleOwner(), cartItems -> {
            android.util.Log.d("CheckoutFragment", "Cart items updated - count: " + (cartItems != null ? cartItems.size() : 0));
            if (isCartLoaded) {
                if (cartItems == null || cartItems.isEmpty()) {
                    android.util.Log.w("CheckoutFragment", "Cart is empty or null");
                    android.widget.Toast.makeText(requireContext(),
                            "Không thể tải giỏ hàng. Vui lòng quay lại trang giỏ hàng.",
                            android.widget.Toast.LENGTH_SHORT).show();
                    requireActivity().onBackPressed();
                    return;
                }
            }
            if (cartItems != null && !cartItems.isEmpty()) {
                isCartLoaded = true;
            }
            for (CartItem item : cartItems) {
                android.util.Log.d("CheckoutFragment", "Cart item: " + item.getId() + " - " + item.getProductName());
            }
            adapter.updateItems(cartItems);
        });
        
        // Cập nhật địa chỉ giao hàng
        viewModel.getDeliveryAddress().observe(getViewLifecycleOwner(), address -> {
            updateAddressDisplay(address);
        });
        
        // Xử lý thông báo lỗi
        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), errorMsg -> {
            if (errorMsg != null && !errorMsg.isEmpty()) {
                android.util.Log.e("CheckoutFragment", "Error message: " + errorMsg);
                android.widget.Toast.makeText(requireContext(), errorMsg, android.widget.Toast.LENGTH_SHORT).show();
            }
        });
        
        // Xử lý khi thanh toán thành công
        viewModel.getCheckoutSuccessful().observe(getViewLifecycleOwner(), successful -> {
            if (successful) {
                android.widget.Toast.makeText(requireContext(), 
                        "Đặt hàng thành công! Mã đơn hàng: " + viewModel.getOrderId().getValue(), 
                        android.widget.Toast.LENGTH_LONG).show();
                
                // Chuyển đến màn hình lịch sử đơn hàng
                Intent intent = new Intent(requireContext(), CustomerOrderListActivity.class);
                startActivity(intent);
                requireActivity().finish();
            }
        });
    }

    private void updateAddressDisplay(Address address) {
        if (address != null) {
            binding.tvAddress.setText(address.toString());
        } else {
            binding.tvAddress.setText(R.string.app_name); // Placeholder, bạn nên thay thế bằng resource string phù hợp
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    // Adapter cho danh sách sản phẩm trong đơn hàng
    private static class CheckoutAdapter extends androidx.recyclerview.widget.RecyclerView.Adapter<CheckoutAdapter.CheckoutViewHolder> {
        private List<CartItem> items;

        CheckoutAdapter(List<CartItem> items) {
            this.items = items;
        }

        @NonNull
        @Override
        public CheckoutViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            com.example.clothingshop.databinding.ItemCheckoutBinding binding = 
                    com.example.clothingshop.databinding.ItemCheckoutBinding.inflate(
                    LayoutInflater.from(parent.getContext()), parent, false);
            return new CheckoutViewHolder(binding);
        }

        @Override
        public void onBindViewHolder(@NonNull CheckoutViewHolder holder, int position) {
            CartItem item = items.get(position);
            holder.bind(item);
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        void updateItems(List<CartItem> newItems) {
            this.items = newItems;
            notifyDataSetChanged();
        }

        static class CheckoutViewHolder extends androidx.recyclerview.widget.RecyclerView.ViewHolder {
            private final com.example.clothingshop.databinding.ItemCheckoutBinding binding;

            CheckoutViewHolder(com.example.clothingshop.databinding.ItemCheckoutBinding binding) {
                super(binding.getRoot());
                this.binding = binding;
            }

            void bind(CartItem item) {
                binding.setItem(item);
                
                // Hiển thị hình ảnh
                if (item.getImageUrl() != null && !item.getImageUrl().isEmpty()) {
                    com.example.clothingshop.ui.common.util.ImageUtils.loadImage(
                            binding.getRoot().getContext(), 
                            item.getImageUrl(), 
                            binding.ivProduct);
                } else {
                    binding.ivProduct.setImageResource(
                            android.R.drawable.ic_menu_gallery);
                }
                
                // Format giá
                binding.tvPrice.setText(String.format(java.util.Locale.getDefault(), 
                        "%,.0f đ", item.getTotalPrice()));
                
                binding.executePendingBindings();
            }
        }
    }
} 