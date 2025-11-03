package com.example.clothingshop.ui.customer.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.lifecycle.ViewModelProvider;

import com.example.clothingshop.R;
import com.example.clothingshop.databinding.FragmentCustomerProfileBinding;
import com.example.clothingshop.domain.model.Address;
import com.example.clothingshop.domain.model.Customer;
import com.example.clothingshop.ui.auth.login.LoginActivity;
import com.example.clothingshop.ui.common.fragment.BaseFragment;
import com.example.clothingshop.ui.common.fragment.LoadingFragment;
import com.example.clothingshop.ui.customer.about.AboutUsActivity;
import com.example.clothingshop.ui.customer.order.history.CustomerOrderListActivity;
import com.example.clothingshop.ui.customer.settings.SettingsActivity;

public class CustomerProfileFragment extends BaseFragment {

    private FragmentCustomerProfileBinding binding;
    private CustomerProfileViewModel viewModel;
    private LoadingFragment loadingFragment;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentCustomerProfileBinding.inflate(inflater, container, false);
        
        // Khởi tạo ViewModel ngay trong onCreateView để đảm bảo có sẵn khi observeViewModel được gọi
        try {
            viewModel = new ViewModelProvider(requireActivity()).get(CustomerProfileViewModel.class);
        } catch (Exception e) {
            // Fallback: tạo ViewModel với fragment scope nếu activity scope không hoạt động
            try {
                viewModel = new ViewModelProvider(this).get(CustomerProfileViewModel.class);
            } catch (Exception ex) {
                android.util.Log.e("CustomerProfileFragment", "Lỗi khởi tạo ViewModel: " + ex.getMessage());
                showToast("Lỗi khởi tạo ViewModel");
            }
        }
        
        // Tạo LoadingFragment mới thay vì sử dụng singleton
        loadingFragment = new LoadingFragment();
        loadingFragment.setCancelable(false);
        
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }

    @Override
    protected void initViews(View view) {
        // Không cần khởi tạo view đặc biệt nào ở đây
    }

    @Override
    protected void setupListeners() {
        // Kiểm tra ViewModel và binding trước khi setup listeners
        if (viewModel == null || binding == null) {
            android.util.Log.e("CustomerProfileFragment", "ViewModel hoặc binding is null in setupListeners");
            return;
        }
        
        // Xử lý khi người dùng nhấn nút đăng xuất
        binding.buttonLogout.setOnClickListener(v -> {
            new AlertDialog.Builder(requireContext())
                    .setTitle(R.string.logout)
                    .setMessage("Bạn có chắc chắn muốn đăng xuất?")
                    .setPositiveButton(R.string.ok, (dialog, which) -> {
                        if (viewModel != null) {
                            viewModel.logout();
                        }
                    })
                    .setNegativeButton(R.string.cancel, null)
                    .show();
        });

        // Xử lý khi người dùng nhấn nút chỉnh sửa hồ sơ
        binding.buttonEditProfile.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), EditProfileActivity.class);
            startActivity(intent);
        });

        // Xử lý khi người dùng nhấn vào đơn hàng của tôi
        binding.cardViewMyOrders.setOnClickListener(v -> {
            Intent intent = CustomerOrderListActivity.createIntent(requireContext());
            startActivity(intent);
        });

        // Xử lý khi người dùng nhấn vào cài đặt
        binding.cardViewSettings.setOnClickListener(v -> {
            Intent intent = SettingsActivity.createIntent(requireContext());
            startActivity(intent);
        });

        // Xử lý khi người dùng nhấn vào về chúng tôi
        binding.cardViewAboutUs.setOnClickListener(v -> {
            Intent intent = AboutUsActivity.createIntent(requireContext());
            startActivity(intent);
        });
    }

    @Override
    protected void observeViewModel() {
        // Kiểm tra ViewModel trước khi observe
        if (viewModel == null) {
            android.util.Log.e("CustomerProfileFragment", "ViewModel is null in observeViewModel");
            showToast("Lỗi khởi tạo ViewModel");
            return;
        }
        
        // Theo dõi trạng thái loading
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            if (isLoading != null) {
                if (isLoading) {
                    showLoading();
                } else {
                    hideLoading();
                }
            }
        });

        // Theo dõi thông báo lỗi
        viewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null && !error.isEmpty()) {
                showToast(error);
            }
        });

        // Theo dõi trạng thái đăng xuất
        viewModel.getIsLogoutSuccess().observe(getViewLifecycleOwner(), isSuccess -> {
            if (isSuccess != null && isSuccess) {
                navigateToLoginScreen();
            }
        });

        // Theo dõi thông tin khách hàng
        viewModel.getCustomerProfile().observe(getViewLifecycleOwner(), this::updateUI);
    }

    private void updateUI(Customer customer) {
        if (customer != null) {
            // Hiển thị thông tin cá nhân
            binding.textViewName.setText(customer.getFullName());
            
            // Hiển thị địa chỉ nếu có
            Address address = customer.getAddress();
            if (address != null) {
                String fullAddress = address.getAddressLine1();
                if (address.getAddressLine2() != null && !address.getAddressLine2().isEmpty()) {
                    fullAddress += ", " + address.getAddressLine2();
                }
                fullAddress += ", " + address.getCity() + ", " + address.getState();
                binding.textViewAddress.setText(fullAddress);
                binding.textViewAddress.setVisibility(View.VISIBLE);
            } else {
                binding.textViewAddress.setVisibility(View.GONE);
            }
            
            // Hiển thị giới tính nếu có
            if (customer.getGender() != null && !customer.getGender().isEmpty()) {
                binding.textViewGender.setText(customer.getGender());
                binding.textViewGender.setVisibility(View.VISIBLE);
            } else {
                binding.textViewGender.setVisibility(View.GONE);
            }
        }
    }

    private void navigateToLoginScreen() {
        Intent intent = LoginActivity.createIntent(requireContext());
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        if (getActivity() != null) {
            getActivity().finish();
        }
    }

    @Override
    public void showLoading() {
        try {
            if (loadingFragment != null && getChildFragmentManager() != null && 
                !getChildFragmentManager().isStateSaved()) {
                
                // Kiểm tra xem loading đã được hiển thị chưa
                if (getChildFragmentManager().findFragmentByTag("LoadingFragment") == null) {
                    loadingFragment.show(getChildFragmentManager(), "LoadingFragment");
                }
            }
        } catch (Exception e) {
            android.util.Log.e("CustomerProfileFragment", "Lỗi showLoading: " + e.getMessage());
        }
    }

    @Override
    public void hideLoading() {
        try {
            if (loadingFragment != null) {
                loadingFragment.hideLoading();
            }
            
            // Backup: cũng thử dismiss fragment nếu có
            if (getChildFragmentManager() != null) {
                LoadingFragment existingFragment = (LoadingFragment) 
                    getChildFragmentManager().findFragmentByTag("LoadingFragment");
                if (existingFragment != null) {
                    existingFragment.dismissAllowingStateLoss();
                }
            }
        } catch (Exception e) {
            android.util.Log.e("CustomerProfileFragment", "Lỗi hideLoading: " + e.getMessage());
        }
    }
} 