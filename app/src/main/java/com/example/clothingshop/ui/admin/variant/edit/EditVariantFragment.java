package com.example.clothingshop.ui.admin.variant.edit;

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

import com.example.clothingshop.databinding.FragmentEditVariantBinding;
import com.example.clothingshop.domain.model.Color;
import com.example.clothingshop.domain.model.ProductVariant;
import com.example.clothingshop.domain.model.Size;
import com.example.clothingshop.ui.common.fragment.BaseFragment;
import com.example.clothingshop.ui.common.util.ImageUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class EditVariantFragment extends BaseFragment {

    private static final String ARG_VARIANT_ID = "variant_id";
    public static EditVariantFragment newInstance(String variantId){ EditVariantFragment f = new EditVariantFragment(); Bundle b=new Bundle(); b.putString(ARG_VARIANT_ID,variantId); f.setArguments(b); return f; }

    private FragmentEditVariantBinding binding;
    private EditVariantViewModel viewModel;

    private List<Color> colors = new ArrayList<>();
    private List<Size> sizes = new ArrayList<>();
    private ArrayAdapter<String> colorAdapter; private ArrayAdapter<String> sizeAdapter;

    private ActivityResultLauncher<String> imagePicker; private Uri selectedImageUri;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentEditVariantBinding.inflate(inflater, container, false); return binding.getRoot(); }

    @Override protected void initViews(View view) {
        colorAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, new ArrayList<>());
        colorAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerColor.setAdapter(colorAdapter);

        sizeAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, new ArrayList<>());
        sizeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerSize.setAdapter(sizeAdapter);

        imagePicker = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> { if(uri!=null){ selectedImageUri=uri; ImageUtils.loadImageFromUri(requireContext(), uri, binding.ivImage);} });
    }

    @Override protected void setupListeners() {
        binding.btnPickImage.setOnClickListener(v -> imagePicker.launch("image/*"));
        binding.btnUpdate.setOnClickListener(v -> updateVariant());
    }

    @Override protected void observeViewModel() {
        String variantId = getArguments()!=null? getArguments().getString(ARG_VARIANT_ID):null;
        viewModel = new ViewModelProvider(this, new EditVariantViewModel.Factory(requireActivity().getApplication(), variantId)).get(EditVariantViewModel.class);
        viewModel.getVariant().observe(getViewLifecycleOwner(), this::populate);
        viewModel.getColors().observe(getViewLifecycleOwner(), list -> { colors=list; List<String> names=new ArrayList<>(); for(Color c:list) names.add(c.getName()); colorAdapter.clear(); colorAdapter.addAll(names); colorAdapter.notifyDataSetChanged(); selectColor(); });
        viewModel.getSizes().observe(getViewLifecycleOwner(), list -> { sizes=list; List<String> names=new ArrayList<>(); for(Size s:list) names.add(s.getName()); sizeAdapter.clear(); sizeAdapter.addAll(names); sizeAdapter.notifyDataSetChanged(); selectSize(); });
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), l -> binding.btnUpdate.setEnabled(!l));
        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), this::showToast);
        viewModel.getUpdateSuccess().observe(getViewLifecycleOwner(), s -> { if(Boolean.TRUE.equals(s)){ showToast("Cập nhật thành công"); requireActivity().finish(); }});
    }

    private void populate(ProductVariant v){ if(v==null) return; binding.etPrice.setText(v.getPrice()!=null? v.getPrice().getAmount().toPlainString():""); binding.etStock.setText(String.valueOf(v.getQuantityInStock())); binding.switchStatus.setChecked("active".equalsIgnoreCase(v.getStatus())); if(v.getImageUrl()!=null) ImageUtils.loadImage(requireContext(), v.getImageUrl(), binding.ivImage); selectColor(); selectSize(); }

    private void selectColor(){ ProductVariant v=viewModel.getVariant().getValue(); if(v==null||colors.isEmpty()) return; for(int i=0;i<colors.size();i++) if(colors.get(i).getId().equals(v.getColorId())){ binding.spinnerColor.setSelection(i); break; } }
    private void selectSize(){ ProductVariant v=viewModel.getVariant().getValue(); if(v==null||sizes.isEmpty()) return; for(int i=0;i<sizes.size();i++) if(sizes.get(i).getId().equals(v.getSizeId())){ binding.spinnerSize.setSelection(i); break; } }

    private void updateVariant(){ ProductVariant cur=viewModel.getVariant().getValue(); if(cur==null) return; String priceStr=binding.etPrice.getText()!=null?binding.etPrice.getText().toString().trim():""; String stockStr=binding.etStock.getText()!=null?binding.etStock.getText().toString().trim():""; if(TextUtils.isEmpty(priceStr)){ binding.tilPrice.setError("Nhập giá"); return;} else binding.tilPrice.setError(null); if(TextUtils.isEmpty(stockStr)){ binding.tilStock.setError("Nhập kho"); return;} else binding.tilStock.setError(null); BigDecimal price=new BigDecimal(priceStr); int stock=Integer.parseInt(stockStr); int colorPos=binding.spinnerColor.getSelectedItemPosition(); int sizePos=binding.spinnerSize.getSelectedItemPosition(); if(colorPos<0||colorPos>=colors.size()){ showToast("Chọn màu"); return;} if(sizePos<0||sizePos>=sizes.size()){ showToast("Chọn size"); return;} String colorId=colors.get(colorPos).getId(); String sizeId=sizes.get(sizePos).getId(); String status=binding.switchStatus.isChecked()?"active":"inactive"; viewModel.updateVariant(price,"VND",status,stock,colorId,sizeId,selectedImageUri); }

    @Override public void onDestroyView(){ super.onDestroyView(); binding=null; }
} 