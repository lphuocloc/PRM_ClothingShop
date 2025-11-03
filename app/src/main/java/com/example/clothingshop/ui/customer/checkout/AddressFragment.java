package com.example.clothingshop.ui.customer.checkout;

import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.clothingshop.databinding.FragmentAddressBinding;
import com.example.clothingshop.domain.model.Address;

public class AddressFragment extends Fragment {

    private FragmentAddressBinding binding;
    private AddressSelectionListener listener;

    public static AddressFragment newInstance() {
        return new AddressFragment();
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof AddressSelectionListener) {
            listener = (AddressSelectionListener) context;
        } else {
            throw new RuntimeException(context.toString()
                    + " phải triển khai AddressSelectionListener");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAddressBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        // Thiết lập nút lưu địa chỉ
        binding.btnSaveAddress.setOnClickListener(v -> saveAddress());
    }
    
    private void saveAddress() {
        String houseNumber = binding.etHouseNumber.getText().toString().trim();
        String street = binding.etStreet.getText().toString().trim();
        String ward = binding.etWard.getText().toString().trim();
        String district = binding.etDistrict.getText().toString().trim();
        String city = binding.etCity.getText().toString().trim();
        
        // Kiểm tra dữ liệu trước khi lưu
        if (TextUtils.isEmpty(houseNumber) || TextUtils.isEmpty(street) || 
                TextUtils.isEmpty(ward) || TextUtils.isEmpty(district) || TextUtils.isEmpty(city)) {
            Toast.makeText(requireContext(), "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Tạo đối tượng Address
        Address address = new Address(houseNumber, street, ward, district, city);
        
        // Gửi địa chỉ đã chọn về Activity
        if (listener != null) {
            listener.onAddressSelected(address);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    @Override
    public void onDetach() {
        super.onDetach();
        listener = null;
    }

    // Interface cho việc chọn địa chỉ
    public interface AddressSelectionListener {
        void onAddressSelected(Address address);
    }
} 