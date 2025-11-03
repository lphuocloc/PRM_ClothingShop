package com.example.clothingshop.ui.admin.category.edit;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.clothingshop.databinding.FragmentEditCategoryBinding;
import com.example.clothingshop.ui.common.fragment.BaseFragment;

public class EditCategoryFragment extends BaseFragment {

    private static final String ARG_CATEGORY_ID = "category_id";

    public static EditCategoryFragment newInstance(String categoryId) {
        EditCategoryFragment f = new EditCategoryFragment();
        Bundle b = new Bundle();
        b.putString(ARG_CATEGORY_ID, categoryId);
        f.setArguments(b);
        return f;
    }

    private FragmentEditCategoryBinding binding;
    private String categoryId;
    private EditCategoryViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentEditCategoryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    protected void initViews(View view) {
        categoryId = getArguments() != null ? getArguments().getString(ARG_CATEGORY_ID) : null;

        viewModel = new androidx.lifecycle.ViewModelProvider(this).get(EditCategoryViewModel.class);
        if (categoryId != null) {
            viewModel.loadCategory(categoryId);
        }
    }

    @Override
    protected void setupListeners() {
        binding.btnUpdate.setOnClickListener(v -> {
            if (categoryId == null) return;
            String name = binding.etName.getText() != null ? binding.etName.getText().toString() : "";
            String desc = binding.etDesc.getText() != null ? binding.etDesc.getText().toString() : "";
            // TODO: xử lý ảnh; ở đây tạm giữ nguyên imageUrl null
            viewModel.updateCategory(categoryId, name, desc, null);
        });
    }

    @Override
    protected void observeViewModel() {
        viewModel.getCategory().observe(getViewLifecycleOwner(), cat -> {
            if (cat != null) {
                binding.etName.setText(cat.getName());
                binding.etDesc.setText(cat.getDescription());
                // hiển thị ảnh (Glide) nếu có
                if (cat.getImageUrl() != null) {
                    com.bumptech.glide.Glide.with(this).load(cat.getImageUrl()).into(binding.ivImage);
                }
            }
        });

        viewModel.getLoading().observe(getViewLifecycleOwner(), isLoading -> {
            binding.btnUpdate.setEnabled(!Boolean.TRUE.equals(isLoading));
        });

        viewModel.getUpdateSuccess().observe(getViewLifecycleOwner(), success -> {
            if (Boolean.TRUE.equals(success)) {
                android.widget.Toast.makeText(requireContext(), "Cập nhật thành công", android.widget.Toast.LENGTH_SHORT).show();
                requireActivity().onBackPressed();
            }
        });

        viewModel.getError().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null) {
                android.widget.Toast.makeText(requireContext(), msg, android.widget.Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
} 