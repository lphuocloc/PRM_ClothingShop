package com.example.clothingshop.ui.employee.invoice.detail;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.example.clothingshop.databinding.FragmentInvoiceDetailBinding;
import com.example.clothingshop.domain.usecase.invoice.employee.GetInvoiceDetailsUseCase.InvoiceDetailsResult;
import com.example.clothingshop.ui.common.fragment.BaseFragment;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Locale;

public class InvoiceDetailFragment extends BaseFragment {

    private static final String ARG_INVOICE_ID = "invoice_id";
    private FragmentInvoiceDetailBinding binding;
    private InvoiceDetailViewModel viewModel;
    private InvoiceItemAdapter adapter;

    private final NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

    public static InvoiceDetailFragment newInstance(String id) {
        InvoiceDetailFragment f = new InvoiceDetailFragment();
        Bundle b = new Bundle();
        b.putString(ARG_INVOICE_ID, id);
        f.setArguments(b);
        return f;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentInvoiceDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    protected void initViews(View view) {
        adapter = new InvoiceItemAdapter(requireContext());
        binding.rvItems.setAdapter(adapter);
    }

    @Override
    protected void setupListeners() {
        // none
    }

    @Override
    protected void observeViewModel() {
        viewModel = new ViewModelProvider(this).get(InvoiceDetailViewModel.class);
        String invoiceId = getArguments()!=null?getArguments().getString(ARG_INVOICE_ID):null;
        if (invoiceId!=null) viewModel.loadInvoice(invoiceId);

        viewModel.getIsLoading().observe(getViewLifecycleOwner(), l -> binding.progressBar.setVisibility(l?View.VISIBLE:View.GONE));
        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), this::showToast);
        viewModel.getDetails().observe(getViewLifecycleOwner(), this::displayDetails);
    }

    private void displayDetails(InvoiceDetailsResult result) {
        if (result==null) return;
        if (result.getInvoiceWithItems()!=null) {
            binding.tvInvoiceNumber.setText(result.getInvoiceWithItems().invoice.getInvoiceNumber());
            binding.tvInvoiceDate.setText(dateFormat.format(result.getInvoiceWithItems().invoice.getInvoiceDate()));
            binding.tvTotalAmount.setText(currencyFormat.format(result.getInvoiceWithItems().invoice.getTotalAmount().getAmount()));
        }
        if (result.getOrder()!=null) {
            binding.tvOrderId.setText(result.getOrder().getId());
            binding.tvPaymentMethod.setText(result.getOrder().getPaymentMethod());
        }
        adapter.setItems(result.getInvoiceWithItems()!=null?result.getInvoiceWithItems().items:null);
    }

    @Override
    public void onDestroyView() { super.onDestroyView(); binding=null; }
} 