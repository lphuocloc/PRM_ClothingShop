package com.example.clothingshop.ui.admin.profile;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.example.clothingshop.databinding.FragmentAdminProfileBinding;
import com.example.clothingshop.ui.common.fragment.BaseFragment;

public class AdminProfileFragment extends BaseFragment {

    private FragmentAdminProfileBinding binding;
    private AdminProfileViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    protected void initViews(View view) {}

    @Override
    protected void setupListeners() {
        binding.btnLogout.setOnClickListener(v -> viewModel.logout());
    }

    @Override
    protected void observeViewModel() {
        viewModel = new ViewModelProvider(this).get(AdminProfileViewModel.class);
        viewModel.getAdminProfile().observe(getViewLifecycleOwner(), admin -> {
            if(admin!=null){
                binding.tvName.setText(admin.getFullName());
                binding.tvEmail.setVisibility(View.GONE);
            }
        });
        viewModel.getLogoutSuccess().observe(getViewLifecycleOwner(), success -> {
            if(Boolean.TRUE.equals(success)) {
                startActivity(new android.content.Intent(requireContext(), com.example.clothingshop.ui.auth.login.LoginActivity.class));
                requireActivity().finishAffinity();
            }
        });
        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), this::showToast);
    }

    @Override
    public void onDestroyView() { super.onDestroyView(); binding=null; }
} 