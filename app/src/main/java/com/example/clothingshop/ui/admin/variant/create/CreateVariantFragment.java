package com.example.clothingshop.ui.admin.variant.create;

import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.example.clothingshop.databinding.FragmentCreateVariantBinding;
import com.example.clothingshop.domain.model.Color;
import com.example.clothingshop.domain.model.Size;
import com.example.clothingshop.ui.common.fragment.BaseFragment;
import com.example.clothingshop.ui.common.util.ImageUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class CreateVariantFragment extends BaseFragment {

    private static final String ARG_PRODUCT_ID = "product_id";
    public static CreateVariantFragment newInstance(String productId){
        CreateVariantFragment f = new CreateVariantFragment();
        Bundle b = new Bundle(); b.putString(ARG_PRODUCT_ID, productId); f.setArguments(b); return f;
    }

    private FragmentCreateVariantBinding binding;
    private CreateVariantViewModel viewModel;

    private ActivityResultLauncher<String> imagePicker;
    private Uri selectedImageUri;
    private String productId;

    private List<Color> colors = new ArrayList<>();
    private List<Size> sizes = new ArrayList<>();
    private ArrayAdapter<String> colorAdapter;
    private ArrayAdapter<String> sizeAdapter;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCreateVariantBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override protected void initViews(View view) {
        productId = getArguments()!=null? getArguments().getString(ARG_PRODUCT_ID):null;
        colorAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, new ArrayList<>());
        colorAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerColor.setAdapter(colorAdapter);

        sizeAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, new ArrayList<>());
        sizeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerSize.setAdapter(sizeAdapter);

        imagePicker = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if(uri!=null){ selectedImageUri = uri; ImageUtils.loadImageFromUri(requireContext(), uri, binding.ivImage);} });
    }

    @Override protected void setupListeners() {
        binding.btnPickImage.setOnClickListener(v -> imagePicker.launch("image/*"));
        binding.btnCreate.setOnClickListener(v -> createVariant());
    }

    @Override protected void observeViewModel() {
        viewModel = new ViewModelProvider(this, new CreateVariantViewModel.Factory(requireActivity().getApplication(), productId)).get(CreateVariantViewModel.class);
        viewModel.getColors().observe(getViewLifecycleOwner(), list -> {
            colors = list; List<String> names = new ArrayList<>(); for(Color c: list) names.add(c.getName());
            colorAdapter.clear(); colorAdapter.addAll(names); colorAdapter.notifyDataSetChanged();
        });
        viewModel.getSizes().observe(getViewLifecycleOwner(), list -> {
            sizes = list; List<String> names = new ArrayList<>(); for(Size s: list) names.add(s.getName());
            sizeAdapter.clear(); sizeAdapter.addAll(names); sizeAdapter.notifyDataSetChanged();
        });
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), l -> binding.btnCreate.setEnabled(!l));
        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), this::showToast);
        viewModel.getCreateSuccess().observe(getViewLifecycleOwner(), s -> { if(Boolean.TRUE.equals(s)){ showToast("Tạo thành công"); requireActivity().finish(); }});
    }

    private void createVariant(){
        String priceStr = binding.etPrice.getText()!=null? binding.etPrice.getText().toString().trim():"";
        String stockStr = binding.etStock.getText()!=null? binding.etStock.getText().toString().trim():"";
        if(TextUtils.isEmpty(priceStr)){ binding.tilPrice.setError("Nhập giá"); return; } else binding.tilPrice.setError(null);
        if(TextUtils.isEmpty(stockStr)){ binding.tilStock.setError("Nhập kho"); return; } else binding.tilStock.setError(null);
        BigDecimal price = new BigDecimal(priceStr);
        int stock = Integer.parseInt(stockStr);
        int colorPos = binding.spinnerColor.getSelectedItemPosition();
        int sizePos = binding.spinnerSize.getSelectedItemPosition();
        if(colorPos<0 || colorPos>=colors.size()){ showToast("Chọn màu"); return; }
        if(sizePos<0 || sizePos>=sizes.size()){ showToast("Chọn size"); return; }
        String colorId = colors.get(colorPos).getId();
        String sizeId = sizes.get(sizePos).getId();
        String status = binding.switchStatus.isChecked()?"active":"inactive";

        viewModel.createVariant(price, "VND", status, stock, colorId, sizeId, selectedImageUri);
    }

    @Override public void onDestroyView(){ super.onDestroyView(); binding=null; }
} 