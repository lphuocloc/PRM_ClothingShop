package com.example.clothingshop.ui.customer.cart;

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

import com.example.clothingshop.data.repository.CartRepository;

import com.example.clothingshop.databinding.FragmentCartBinding;
import com.example.clothingshop.domain.model.CartItem;
import com.example.clothingshop.ui.customer.checkout.CheckoutActivity;

import java.util.ArrayList;

public class CartFragment extends Fragment implements CartAdapter.CartItemListener {
    private FragmentCartBinding binding;
    private CartViewModel viewModel;
    private CartAdapter adapter;

    public static CartFragment newInstance() {
        return new CartFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCartBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        setupViewModel();
        setupUI();
        observeViewModel();
        
        // Tải dữ liệu giỏ hàng, buộc làm mới từ SharedPreferences
        viewModel.loadCartItems(true);
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this, 
                new CartViewModel.Factory(requireContext()))
                .get(CartViewModel.class);
        binding.setViewModel(viewModel);
        binding.setLifecycleOwner(getViewLifecycleOwner());
    }

    private void setupUI() {
        // Thiết lập RecyclerView và adapter
        adapter = new CartAdapter(new ArrayList<>(), this);
        binding.rvCartItems.setAdapter(adapter);
        
        // Thiết lập nút thanh toán
        binding.btnCheckout.setOnClickListener(v -> navigateToCheckout());
    }

    private void observeViewModel() {
        viewModel.getCartItems().observe(getViewLifecycleOwner(), cartItems -> {
            android.util.Log.d("CartFragment", "Cart items updated - count: " + (cartItems != null ? cartItems.size() : 0));
            
            if (cartItems != null) {
                for (CartItem item : cartItems) {
                    android.util.Log.d("CartFragment", "Cart item: " + item.getId() + " - " + item.getProductName());
                }
            }
            
            adapter.updateItems(cartItems);
        });
        
        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), errorMsg -> {
            if (errorMsg != null && !errorMsg.isEmpty()) {
                android.util.Log.e("CartFragment", "Error message: " + errorMsg);
                Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_SHORT).show();
            }
        });
        
        viewModel.getIsEmpty().observe(getViewLifecycleOwner(), isEmpty -> {
            android.util.Log.d("CartFragment", "Cart isEmpty: " + isEmpty);
            binding.btnCheckout.setEnabled(!isEmpty);
        });
    }

    private void navigateToCheckout() {
        if (viewModel.getCartItems().getValue() != null && !viewModel.getCartItems().getValue().isEmpty()) {
            startActivity(CheckoutActivity.createIntent(requireContext()));
        }
    }

    @Override
    public void onUpdateQuantity(CartItem item, int newQuantity) {
        // Xóa cache trước khi cập nhật
        viewModel.updateItemQuantity(item.getId(), newQuantity);
        // Gửi broadcast để cập nhật badge khi thay đổi số lượng
        sendRefreshCartBroadcast();
    }
    
    /**
     * Gửi broadcast để MainActivity refresh cart badge
     */
    private void sendRefreshCartBroadcast() {
        android.util.Log.d("CartFragment", "Sending refresh cart badge broadcast");
        Intent refreshIntent = new Intent("com.example.clothingshop.REFRESH_CART_BADGE");
        requireContext().sendBroadcast(refreshIntent);
    }

    @Override
    public void onRemoveCartItem(CartItem item) {
        android.util.Log.d("CartFragment", "onRemoveCartItem called - item ID: " + item.getId() + ", product: " + item.getProductName());
        
        if (item.getId() == null) {
            android.util.Log.e("CartFragment", "Cart item ID is null!");
            Toast.makeText(requireContext(), "Lỗi: ID sản phẩm không hợp lệ", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // IMMEDIATE UI UPDATE - Remove item from adapter first để user thấy ngay
        java.util.List<CartItem> currentItems = viewModel.getCartItems().getValue();
        if (currentItems != null) {
            java.util.List<CartItem> updatedItems = new java.util.ArrayList<>(currentItems);
            
            // Sử dụng Iterator thay vì removeIf để tương thích API cũ
            java.util.Iterator<CartItem> iterator = updatedItems.iterator();
            while (iterator.hasNext()) {
                CartItem cartItem = iterator.next();
                if (item.getId().equals(cartItem.getId())) {
                    iterator.remove();
                    break;
                }
            }
            
            adapter.updateItems(updatedItems);
            android.util.Log.d("CartFragment", "Immediate UI update - removed item from adapter");
        }
        
        // Then call API to persist the change
        viewModel.removeCartItem(item.getId());
        
        // Gửi broadcast để cập nhật badge khi xóa sản phẩm
        sendRefreshCartBroadcast();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
} 