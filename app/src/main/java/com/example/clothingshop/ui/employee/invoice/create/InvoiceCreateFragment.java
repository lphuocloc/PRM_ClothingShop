package com.example.clothingshop.ui.employee.invoice.create;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.example.clothingshop.databinding.FragmentInvoiceCreateBinding;
import com.example.clothingshop.ui.common.fragment.BaseFragment;

/**
 * Fragment tạo hóa đơn mới từ ID đơn hàng.
 */
public class InvoiceCreateFragment extends BaseFragment {

    private FragmentInvoiceCreateBinding binding;
    private InvoiceCreateViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentInvoiceCreateBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    protected void initViews(View view) {
        // No extra init
    }

    @Override
    protected void setupListeners() {
        binding.btnCreateInvoice.setOnClickListener(v -> {
            String orderId = binding.etOrderId.getText().toString().trim();
            if (orderId.isEmpty()) {
                showToast("Vui lòng nhập ID đơn hàng");
                return;
            }
            viewModel.createInvoice(orderId);
        });

        // Nếu nhận được orderId qua Bundle thì tự động tạo hóa đơn
        String passedOrderId = getArguments()!=null?getArguments().getString("order_id"):null;
        if (passedOrderId!=null) {
            binding.etOrderId.setText(passedOrderId);
            binding.btnCreateInvoice.setEnabled(false);
            viewModel.createInvoice(passedOrderId);
        }
    }

    @Override
    protected void observeViewModel() {
        viewModel = new ViewModelProvider(this).get(InvoiceCreateViewModel.class);

        viewModel.getIsLoading().observe(getViewLifecycleOwner(), loading -> {
            binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        });

        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null && !msg.isEmpty()) showToast(msg);
        });

        viewModel.getSuccessInvoiceId().observe(getViewLifecycleOwner(), id -> {
            if (id != null && !id.isEmpty()) {
                Toast.makeText(requireContext(), "Đã tạo hóa đơn: " + id, Toast.LENGTH_LONG).show();
                binding.etOrderId.setText("");
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
} 