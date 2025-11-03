package com.example.clothingshop.ui.admin.product.edit;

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

import com.example.clothingshop.databinding.FragmentEditProductBinding;
import com.example.clothingshop.domain.model.Category;
import com.example.clothingshop.domain.model.Product;
import com.example.clothingshop.ui.common.fragment.BaseFragment;
import com.example.clothingshop.ui.common.util.ImageUtils;

import java.util.ArrayList;
import java.util.List;

public class EditProductFragment extends BaseFragment {

    private static final String ARG_PRODUCT_ID = "arg_product_id";

    public static EditProductFragment newInstance(String productId){
        Bundle args = new Bundle();
        args.putString(ARG_PRODUCT_ID, productId);
        EditProductFragment fragment = new EditProductFragment();
        fragment.setArguments(args);
        return fragment;
    }

    private FragmentEditProductBinding binding;
    private EditProductViewModel viewModel;

    private ActivityResultLauncher<String> imagePickerLauncher;
    private Uri selectedImageUri;

    private List<Category> categoryList = new ArrayList<>();
    private ArrayAdapter<String> categoryAdapter;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentEditProductBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override protected void initViews(View view) {
        categoryAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, new ArrayList<>());
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerCategory.setAdapter(categoryAdapter);

        imagePickerLauncher = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if(uri!=null){
                selectedImageUri = uri;
                ImageUtils.loadImageFromUri(requireContext(), uri, binding.ivProductImage);
            }
        });
    }

    @Override protected void setupListeners() {
        binding.btnPickImage.setOnClickListener(v -> imagePickerLauncher.launch("image/*"));
        binding.btnUpdate.setOnClickListener(v -> updateProduct());
    }

    @Override protected void observeViewModel() {
        String productId = getArguments()!=null? getArguments().getString(ARG_PRODUCT_ID):null;
        viewModel = new ViewModelProvider(this, new EditProductViewModel.Factory(requireActivity().getApplication(), productId)).get(EditProductViewModel.class);

        viewModel.getProduct().observe(getViewLifecycleOwner(), this::populateProduct);
        viewModel.getCategories().observe(getViewLifecycleOwner(), cats -> {
            categoryList = cats;
            List<String> names = new ArrayList<>();
            for(Category c: cats) names.add(c.getName());
            categoryAdapter.clear(); categoryAdapter.addAll(names); categoryAdapter.notifyDataSetChanged();
            // Sau khi cập nhật categories, đặt selection
            Product p = viewModel.getProduct().getValue();
            if(p!=null) selectCategory(p.getCategoryId());
        });
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), l -> binding.btnUpdate.setEnabled(!l));
        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), this::showToast);
        viewModel.getUpdateSuccess().observe(getViewLifecycleOwner(), success -> {
            if(Boolean.TRUE.equals(success)){
                showToast("Cập nhật thành công");
                requireActivity().finish();
            }
        });
    }

    private void populateProduct(Product p){
        if(p==null) return;
        binding.etName.setText(p.getName());
        binding.etDescription.setText(p.getDescription());
        binding.switchStatus.setChecked("active".equalsIgnoreCase(p.getStatus()));
        binding.etBrandId.setText(p.getBrandId()!=null? p.getBrandId():"");
        if(p.getImageUrl()!=null) ImageUtils.loadImage(requireContext(), p.getImageUrl(), binding.ivProductImage);
        selectCategory(p.getCategoryId());
    }

    private void selectCategory(String categoryId){
        if(categoryId==null || categoryList.isEmpty()) return;
        for(int i=0;i<categoryList.size();i++){
            if(categoryId.equals(categoryList.get(i).getId())){
                binding.spinnerCategory.setSelection(i); break; }
        }
    }

    private void updateProduct(){
        Product current = viewModel.getProduct().getValue();
        if(current==null) return;

        String name = binding.etName.getText()!=null?binding.etName.getText().toString().trim():"";
        String desc = binding.etDescription.getText()!=null?binding.etDescription.getText().toString().trim():"";
        String status = binding.switchStatus.isChecked()?"active":"inactive";
        String brandId = binding.etBrandId.getText()!=null?binding.etBrandId.getText().toString().trim():"";
        int catPos = binding.spinnerCategory.getSelectedItemPosition();
        if(catPos<0 || catPos>=categoryList.size()){ showToast("Chưa chọn danh mục"); return; }
        String categoryId = categoryList.get(catPos).getId();

        if(TextUtils.isEmpty(name)){
            binding.tilName.setError("Không được để trống"); return;
        } else binding.tilName.setError(null);

        viewModel.updateProduct(current.getId(), name, desc, status, brandId, categoryId, selectedImageUri);
    }

    @Override public void onDestroyView(){ super.onDestroyView(); binding=null; }
} 