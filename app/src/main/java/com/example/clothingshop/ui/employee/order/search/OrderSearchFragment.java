package com.example.clothingshop.ui.employee.order.search;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.example.clothingshop.databinding.FragmentOrderSearchBinding;
import com.example.clothingshop.domain.model.Order;
import com.example.clothingshop.ui.common.fragment.BaseFragment;
import com.example.clothingshop.ui.employee.order.detail.EmployeeOrderDetailActivity;
import com.example.clothingshop.ui.employee.order.list.EmployeeOrderAdapter;
import com.google.android.material.tabs.TabLayout;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Fragment tìm kiếm đơn hàng (theo số điện thoại hoặc ngày đặt)
 */
public class OrderSearchFragment extends BaseFragment implements EmployeeOrderAdapter.OrderActionListener {

    private FragmentOrderSearchBinding binding;
    private OrderSearchViewModel viewModel;
    private EmployeeOrderAdapter adapter;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    private final Calendar calendar = Calendar.getInstance();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentOrderSearchBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    protected void initViews(View view) {
        adapter = new EmployeeOrderAdapter(requireContext(), this);
        binding.rvOrders.setAdapter(adapter);

        binding.tabSearchType.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab tab) { updateSearchLayout(tab.getPosition()); }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });

        binding.etDateSearch.setOnClickListener(v -> showDatePicker());
    }

    private void updateSearchLayout(int pos) {
        if (pos == 0) {
            binding.layoutSearchPhone.setVisibility(View.VISIBLE);
            binding.layoutSearchDate.setVisibility(View.GONE);
        } else {
            binding.layoutSearchPhone.setVisibility(View.GONE);
            binding.layoutSearchDate.setVisibility(View.VISIBLE);
        }
    }

    private void showDatePicker() {
        com.google.android.material.datepicker.MaterialDatePicker<Long> picker =
                com.google.android.material.datepicker.MaterialDatePicker.Builder
                        .datePicker()
                        .setTitleText("Chọn ngày")
                        .setSelection(calendar.getTimeInMillis())
                        .build();

        picker.addOnPositiveButtonClickListener(selection -> {
            if (selection != null) {
                calendar.setTimeInMillis(selection);
                binding.etDateSearch.setText(dateFormat.format(calendar.getTime()));
            }
        });

        picker.show(getParentFragmentManager(), "DATE_PICKER");
    }

    @Override
    protected void setupListeners() {
        binding.btnSearchPhone.setOnClickListener(v -> {
            String phone = binding.etPhoneSearch.getText().toString().trim();
            if (phone.isEmpty()) {
                showToast("Vui lòng nhập số điện thoại");
                return;
            }
            viewModel.searchByPhone(phone);
        });

        binding.btnSearchDate.setOnClickListener(v -> {
            String dateStr = binding.etDateSearch.getText().toString().trim();
            if (dateStr.isEmpty()) {
                showToast("Vui lòng chọn ngày");
                return;
            }
            try {
                Date date = dateFormat.parse(dateStr);
                viewModel.searchByDate(date);
            } catch (Exception e) {
                showToast("Ngày không hợp lệ");
            }
        });
    }

    @Override
    protected void observeViewModel() {
        viewModel = new ViewModelProvider(this).get(OrderSearchViewModel.class);

        viewModel.getOrders().observe(getViewLifecycleOwner(), orders -> {
            adapter.setOrders(orders);
            binding.tvEmptyOrders.setVisibility(orders == null || orders.isEmpty() ? View.VISIBLE : View.GONE);
        });

        viewModel.getIsLoading().observe(getViewLifecycleOwner(), loading -> {
            binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        });

        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null && !msg.isEmpty()) showToast(msg);
        });
    }

    @Override
    public void onUpdateStatusClicked(Order order) {
        // Mở màn hình chi tiết để cập nhật trạng thái
        Intent intent = new Intent(requireContext(), EmployeeOrderDetailActivity.class);
        intent.putExtra("order_id", order.getId());
        startActivity(intent);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
} 