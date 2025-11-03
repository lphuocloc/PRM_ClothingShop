package com.example.clothingshop.ui.admin.invoice.detail;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.clothingshop.databinding.FragmentAdminInvoiceDetailBinding;
import com.example.clothingshop.domain.model.Invoice;
import com.example.clothingshop.domain.model.InvoiceItem;
import com.example.clothingshop.ui.common.fragment.BaseFragment;
import com.example.clothingshop.ui.employee.invoice.detail.InvoiceItemAdapter;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Locale;
import java.util.List;

public class AdminInvoiceDetailFragment extends BaseFragment {

    private static final String ARG_INVOICE_ID = "invoice_id";
    public static AdminInvoiceDetailFragment newInstance(String invoiceId){ AdminInvoiceDetailFragment f = new AdminInvoiceDetailFragment(); Bundle b = new Bundle(); b.putString(ARG_INVOICE_ID, invoiceId); f.setArguments(b); return f; }

    private FragmentAdminInvoiceDetailBinding binding; private AdminInvoiceDetailViewModel viewModel; private String invoiceId;
    private final SimpleDateFormat df = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    private final NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("vi","VN"));

    @Nullable @Override public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup container, @Nullable Bundle saved){ binding = FragmentAdminInvoiceDetailBinding.inflate(inf, container,false); return binding.getRoot(); }

    @Override protected void initViews(View v){ invoiceId = getArguments()!=null? getArguments().getString(ARG_INVOICE_ID):null;
        binding.rvItems.setLayoutManager(new LinearLayoutManager(requireContext()));
        String[] statuses = {"Unpaid","Paid","Partially Paid","Refunded","Cancelled"};
        ArrayAdapter<String> ad = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, statuses);
        ad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerPaymentStatus.setAdapter(ad);
    }

    @Override protected void setupListeners(){ binding.btnUpdatePayment.setOnClickListener(v-> {
        String newStatus = binding.spinnerPaymentStatus.getSelectedItem().toString(); viewModel.updatePaymentStatus(invoiceId, newStatus); }); }

    @Override protected void observeViewModel(){ viewModel = new ViewModelProvider(this).get(AdminInvoiceDetailViewModel.class);
        viewModel.loadInvoice(invoiceId);
        viewModel.getInvoice().observe(getViewLifecycleOwner(), this::bindInvoice);
        viewModel.getItems().observe(getViewLifecycleOwner(), this::bindItems);
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), l-> binding.progressBar.setVisibility(l? View.VISIBLE: View.GONE));
        viewModel.getUpdateSuccess().observe(getViewLifecycleOwner(), s -> { if(Boolean.TRUE.equals(s)){ showToast("Cập nhật thành công"); viewModel.loadInvoice(invoiceId);} });
        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), this::showToast);
    }

    private void bindInvoice(Invoice inv){ if(inv==null) return; binding.tvInvoiceNumber.setText("Hoá đơn #"+inv.getInvoiceNumber()); binding.tvInvoiceDate.setText(df.format(inv.getInvoiceDate())); binding.tvPaymentStatus.setText(inv.getPaymentStatus()); binding.tvOrderLink.setText("Đơn liên quan: "+inv.getOrderId()); ArrayAdapter ad=(ArrayAdapter)binding.spinnerPaymentStatus.getAdapter(); if(ad!=null) binding.spinnerPaymentStatus.setSelection(ad.getPosition(inv.getPaymentStatus())); }

    private void bindItems(List<InvoiceItem> list){ if(list==null) return; InvoiceItemAdapter adapter = new InvoiceItemAdapter(requireContext()); adapter.setItems(list); binding.rvItems.setAdapter(adapter); double total=0; for(InvoiceItem i:list){ if(i.getTotalPrice()!=null) total+= i.getTotalPrice().getAmount().doubleValue(); } binding.tvTotalAmount.setText("Tổng: "+ nf.format(total)); }

    @Override public void onDestroyView(){ super.onDestroyView(); binding=null; }
} 