package com.example.clothingshop.ui.customer.product.detail;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.databinding.DataBindingUtil;

import com.example.clothingshop.R;
import com.example.clothingshop.databinding.FragmentProductImageBinding;
import com.example.clothingshop.ui.common.util.ImageUtils;

public class ProductImageFragment extends Fragment {
    private static final String ARG_IMAGE_URL = "image_url";
    private FragmentProductImageBinding binding;
    private String imageUrl;

    public static ProductImageFragment newInstance(String imageUrl) {
        ProductImageFragment fragment = new ProductImageFragment();
        Bundle args = new Bundle();
        args.putString(ARG_IMAGE_URL, imageUrl);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            imageUrl = getArguments().getString(ARG_IMAGE_URL);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_product_image, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        // Load ảnh vào ImageView
        if (imageUrl != null && !imageUrl.isEmpty()) {
            ImageUtils.loadImage(requireContext(), imageUrl, binding.ivProductImage);
        } else {
            // Hiển thị placeholder nếu không có ảnh
            binding.ivProductImage.setImageResource(R.drawable.placeholder_product);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
} 