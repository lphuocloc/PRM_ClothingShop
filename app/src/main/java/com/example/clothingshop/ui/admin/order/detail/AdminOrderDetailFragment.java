package com.example.clothingshop.ui.admin.order.detail;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.clothingshop.databinding.FragmentAdminOrderDetailBinding;
import com.example.clothingshop.domain.model.Order;
import com.example.clothingshop.domain.model.OrderItem;
import com.example.clothingshop.ui.common.fragment.BaseFragment;
import com.example.clothingshop.ui.employee.order.detail.OrderItemAdapter;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Locale;
import java.util.List;

public class AdminOrderDetailFragment extends BaseFragment {

    private static final String ARG_ORDER_ID = "order_id";
    public static AdminOrderDetailFragment newInstance(String orderId){
        Bundle b = new Bundle(); b.putString(ARG_ORDER_ID, orderId);
        AdminOrderDetailFragment f = new AdminOrderDetailFragment(); f.setArguments(b); return f;
    }

    private FragmentAdminOrderDetailBinding binding;
    private AdminOrderDetailViewModel viewModel;
    private String orderId;
    private final SimpleDateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
    private final NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("vi","VN"));

    @Nullable
    @Override public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup container, @Nullable Bundle saved){
        binding = FragmentAdminOrderDetailBinding.inflate(inf, container, false); return binding.getRoot(); }

    @Override protected void initViews(View v){ orderId = getArguments()!=null? getArguments().getString(ARG_ORDER_ID):null;
        binding.rvItems.setLayoutManager(new LinearLayoutManager(requireContext()));
        String[] statuses = {"Pending","Processing","Shipped","Completed","Cancelled","Refunded","On Hold"};
        ArrayAdapter<String> ad = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, statuses);
        ad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item); binding.spinnerStatus.setAdapter(ad); }

    @Override protected void setupListeners(){ binding.btnUpdateStatus.setOnClickListener(v -> {
        String newStatus = binding.spinnerStatus.getSelectedItem().toString(); viewModel.updateStatus(orderId, newStatus); }); }

    @Override protected void observeViewModel(){ viewModel = new ViewModelProvider(this).get(AdminOrderDetailViewModel.class);
        viewModel.loadOrder(orderId);
        viewModel.getOrder().observe(getViewLifecycleOwner(), this::bindOrder);
        viewModel.getItems().observe(getViewLifecycleOwner(), this::bindItems);
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), l-> binding.progressBar.setVisibility(l? View.VISIBLE: View.GONE));
        viewModel.getUpdateSuccess().observe(getViewLifecycleOwner(), s-> { if(Boolean.TRUE.equals(s)){ showToast("Cập nhật thành công"); viewModel.loadOrder(orderId);} });
        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), this::showToast); }

    private void bindOrder(Order o){ if(o==null) return; binding.tvOrderId.setText("Đơn #"+o.getId().substring(Math.max(0,o.getId().length()-8)).toUpperCase());
        if(o.getOrderDate()!=null){ binding.tvOrderDate.setText(df.format(o.getOrderDate())); }
        binding.tvOrderStatus.setText(o.getStatus()!=null? o.getStatus():"N/A");
        binding.tvRecipient.setText(o.getRecipientName()!=null? o.getRecipientName():"N/A");
        binding.tvRecipientPhone.setText(o.getRecipientPhone()!=null? o.getRecipientPhone():"-");
        if(o.getRecipientAddress()!=null){
            String addr = "";
            if(o.getRecipientAddress().getStreet()!=null) addr += o.getRecipientAddress().getStreet();
            if(o.getRecipientAddress().getDistrict()!=null) addr += ", "+o.getRecipientAddress().getDistrict();
            if(o.getRecipientAddress().getCity()!=null) addr += ", "+o.getRecipientAddress().getCity();
            binding.tvRecipientAddress.setText(addr);
        }
        binding.tvPaymentMethod.setText("Thanh toán: "+(o.getPaymentMethod()!=null? o.getPaymentMethod():"N/A"));
        binding.tvPaymentStatus.setText("TT: "+(o.getPaymentStatus()!=null? o.getPaymentStatus():"N/A"));
        ArrayAdapter ad = (ArrayAdapter) binding.spinnerStatus.getAdapter(); if(ad!=null){ int idx = ad.getPosition(o.getStatus()); if(idx>=0) binding.spinnerStatus.setSelection(idx); }
    }

    private void bindItems(List<OrderItem> list){ if(list==null) return; binding.rvItems.setAdapter(new OrderItemAdapter(requireContext(), list)); double total=0; for(OrderItem i: list){ if(i.getTotalPrice()!=null && i.getTotalPrice().getAmount()!=null) total+= i.getTotalPrice().getAmount().doubleValue(); } binding.tvTotalAmount.setText("Tổng: "+ nf.format(total)); }

    @Override public void onDestroyView(){ super.onDestroyView(); binding=null; }
} 