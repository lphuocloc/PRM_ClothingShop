package com.example.clothingshop.ui.admin.invoice.list;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.clothingshop.databinding.FragmentAdminInvoiceListBinding;
import com.example.clothingshop.domain.model.Invoice;
import com.example.clothingshop.ui.common.fragment.BaseFragment;

import java.util.List;

public class AdminInvoiceListFragment extends BaseFragment implements AdminInvoiceAdapter.InvoiceActionListener {

    private FragmentAdminInvoiceListBinding binding;
    private AdminInvoiceViewModel viewModel;
    private AdminInvoiceAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminInvoiceListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    protected void initViews(View view) {
        adapter = new AdminInvoiceAdapter(requireContext(), this);
        binding.rvInvoices.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvInvoices.setAdapter(adapter);
    }

    @Override
    protected void setupListeners() {
        binding.swipeRefresh.setOnRefreshListener(() -> viewModel.loadInvoices());
    }

    @Override
    protected void observeViewModel() {
        viewModel = new ViewModelProvider(this).get(AdminInvoiceViewModel.class);
        viewModel.getInvoices().observe(getViewLifecycleOwner(), this::setInvoices);
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), l -> binding.swipeRefresh.setRefreshing(l));
        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), this::showToast);
    }

    private void setInvoices(List<Invoice> list){ adapter.setInvoices(list); }

    @Override
    public void onDelete(Invoice invoice) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Xoá hoá đơn")
                .setMessage("Xác nhận xoá hoá đơn?")
                .setPositiveButton("Xoá", (d,w)-> viewModel.deleteInvoice(invoice.getId()))
                .setNegativeButton("Huỷ", null)
                .show();
    }

    @Override
    public void onDestroyView() { super.onDestroyView(); binding=null; }
} 