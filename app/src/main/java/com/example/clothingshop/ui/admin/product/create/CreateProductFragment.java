package com.example.clothingshop.ui.admin.product.create;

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

import com.example.clothingshop.databinding.FragmentCreateProductBinding;
import com.example.clothingshop.domain.model.Category;
import com.example.clothingshop.ui.common.fragment.BaseFragment;
import com.example.clothingshop.ui.common.util.ImageUtils;

import java.util.ArrayList;
import java.util.List;

public class CreateProductFragment extends BaseFragment {

    private FragmentCreateProductBinding binding;
    private CreateProductViewModel viewModel;

    private ActivityResultLauncher<String> imagePickerLauncher;
    private Uri selectedImageUri;

    private List<Category> categoryList = new ArrayList<>();
    private ArrayAdapter<String> categoryAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCreateProductBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    protected void initViews(View view) {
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

    @Override
    protected void setupListeners() {
        binding.btnPickImage.setOnClickListener(v -> imagePickerLauncher.launch("image/*"));
        binding.btnCreate.setOnClickListener(v -> createProduct());
    }

    @Override
    protected void observeViewModel() {
        viewModel = new ViewModelProvider(this).get(CreateProductViewModel.class);
        viewModel.getCategories().observe(getViewLifecycleOwner(), cats -> {
            categoryList = cats;
            List<String> names = new ArrayList<>();
            for(Category c: cats) names.add(c.getName());
            categoryAdapter.clear();
            categoryAdapter.addAll(names);
            categoryAdapter.notifyDataSetChanged();
        });
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), l -> binding.btnCreate.setEnabled(!l));
        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), this::showToast);
        viewModel.getCreateSuccess().observe(getViewLifecycleOwner(), success -> {
            if(Boolean.TRUE.equals(success)){
                showToast("Tạo sản phẩm thành công");
                requireActivity().finish();
            }
        });
    }

    private void createProduct(){
        String name = binding.etName.getText()!=null?binding.etName.getText().toString().trim():"";
        String desc = binding.etDescription.getText()!=null?binding.etDescription.getText().toString().trim():"";
        String status = binding.switchStatus.isChecked()?"active":"inactive";
        String brandId = binding.etBrandId.getText()!=null?binding.etBrandId.getText().toString().trim():"";
        int catPosition = binding.spinnerCategory.getSelectedItemPosition();
        if(catPosition<0 || catPosition>=categoryList.size()){
            showToast("Vui lòng chọn danh mục"); return;
        }
        String categoryId = categoryList.get(catPosition).getId();

        if(TextUtils.isEmpty(name)){
            binding.tilName.setError("Không được để trống"); return;
        } else { binding.tilName.setError(null);}        

        viewModel.createProduct(name, desc, status, brandId, categoryId, selectedImageUri);
    }

    @Override
    public void onDestroyView() { super.onDestroyView(); binding=null; }
} 