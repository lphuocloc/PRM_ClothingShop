package com.example.clothingshop.ui.customer.product.detail;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.appcompat.app.AlertDialog;

import com.example.clothingshop.R;
import com.example.clothingshop.databinding.FragmentProductDetailBinding;
import com.example.clothingshop.domain.model.Color;
import com.example.clothingshop.domain.model.ProductImage;
import com.example.clothingshop.domain.model.ProductVariant;
import com.example.clothingshop.domain.model.ProductWithVariants;
import com.example.clothingshop.domain.model.Size;
import com.example.clothingshop.ui.common.adapter.ColorAdapter;
import com.example.clothingshop.ui.common.adapter.SizeAdapter;
import com.example.clothingshop.ui.customer.cart.CartActivity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Locale;
import java.util.List;

public class ProductDetailFragment extends Fragment {
    private static final String ARG_PRODUCT_ID = "product_id";

    private FragmentProductDetailBinding binding;
    private ProductDetailViewModel viewModel;
    private String productId;
    private ProductImagePagerAdapter pagerAdapter;
    private ColorAdapter colorAdapter;
    private SizeAdapter sizeAdapter;

    public static ProductDetailFragment newInstance(String productId) {
        ProductDetailFragment fragment = new ProductDetailFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PRODUCT_ID, productId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            productId = getArguments().getString(ARG_PRODUCT_ID);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProductDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupViewModel();
        setupUI();
        observeViewModel();
        loadData();
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this, 
                new ProductDetailViewModel.Factory(requireContext()))
                .get(ProductDetailViewModel.class);
        binding.setViewModel(viewModel);
        binding.setLifecycleOwner(getViewLifecycleOwner());
    }

    private void setupUI() {
        // Setup ViewPager cho hình ảnh
        pagerAdapter = new ProductImagePagerAdapter(this, new ArrayList<>());
        binding.viewPagerImages.setAdapter(pagerAdapter);

        // Setup adapter cho màu sắc và kích cỡ
        colorAdapter = new ColorAdapter(new ArrayList<>(), this::onColorSelected);
        binding.rvColors.setAdapter(colorAdapter);

        sizeAdapter = new SizeAdapter(new ArrayList<>(), this::onSizeSelected);
        binding.rvSizes.setAdapter(sizeAdapter);

        // Setup view chọn số lượng
        binding.quantitySelection.setOnIncreaseClickListener(v -> viewModel.incrementQuantity());
        binding.quantitySelection.setOnDecreaseClickListener(v -> viewModel.decrementQuantity());

        // Setup nút thêm vào giỏ hàng
        binding.btnAddToCart.setOnClickListener(v -> viewModel.addToCart());
    }

    private void observeViewModel() {
        viewModel.getProductDetails().observe(getViewLifecycleOwner(), this::displayProductDetails);
        
        viewModel.getImages().observe(getViewLifecycleOwner(), images -> {
            pagerAdapter.updateData(images);
            if(images!=null && !images.isEmpty()){
                binding.viewPagerImages.setCurrentItem(0,false);
            }
        });
        
        viewModel.getSelectedVariant().observe(getViewLifecycleOwner(), variant -> {
            if (variant != null) {
                binding.tvPrice.setText(String.format(Locale.getDefault(), 
                        "%,.0f đ", variant.getPrice().getAmount()));
            }
        });
        
        viewModel.getQuantity().observe(getViewLifecycleOwner(), quantity -> {
            binding.quantitySelection.setQuantity(quantity);
        });
        
        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), errorMsg -> {
            if (errorMsg != null && !errorMsg.isEmpty()) {
                Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_SHORT).show();
            }
        });
        
        viewModel.getAddToCartSuccess().observe(getViewLifecycleOwner(), success -> {
            if (success) {
                Toast.makeText(requireContext(), "Đã thêm vào giỏ hàng", Toast.LENGTH_SHORT).show();
                viewModel.resetAddToCartSuccess();
                
                // Show dialog to choose continue shopping or go to cart
                showAddToCartDialog();
            }
        });
        
        // Quan sát trạng thái canBePurchased để cập nhật UI
        viewModel.getCanBePurchased().observe(getViewLifecycleOwner(), canBePurchased -> {
            // Hiển thị hoặc ẩn các phần tử UI dựa trên khả năng mua
            binding.quantitySelection.setVisibility(canBePurchased ? View.VISIBLE : View.GONE);
            binding.btnAddToCart.setVisibility(canBePurchased ? View.VISIBLE : View.GONE);
            
            // Cập nhật hiển thị giá
            if (!canBePurchased) {
                binding.tvPrice.setText("Liên hệ");
            }
        });
    }

    private void displayProductDetails(ProductWithVariants productWithVariants) {
        if (productWithVariants != null && productWithVariants.product != null) {
            binding.tvProductName.setText(productWithVariants.product.getName());
            binding.tvDescription.setText(productWithVariants.product.getDescription());
            
            boolean hasVariants = productWithVariants.variants != null && !productWithVariants.variants.isEmpty();
            
            if (hasVariants) {
                List<Color> colors = extractColors(productWithVariants.variants);
                colorAdapter.updateData(colors);

                List<Size> sizes = extractSizes(productWithVariants.variants);
                sizeAdapter.updateData(sizes);

                // Tìm giá nhỏ nhất trong các variant
                BigDecimal minPrice = null;
                for (ProductVariant variant : productWithVariants.variants) {
                    if (variant.getPrice() != null && variant.getPrice().getAmount() != null) {
                        if (minPrice == null || variant.getPrice().getAmount().compareTo(minPrice) < 0) {
                            minPrice = variant.getPrice().getAmount();
                        }
                    }
                }
                if (minPrice != null) {
                    binding.tvPrice.setText(String.format(Locale.getDefault(), "%,.0f đ", minPrice.doubleValue()));
                } else {
                    binding.tvPrice.setText("Liên hệ");
                }
            } else {
                // Không có variant
                binding.tvPrice.setText("Liên hệ");
                colorAdapter.updateData(new ArrayList<>());
                sizeAdapter.updateData(new ArrayList<>());
            }
        }
    }

    private List<Color> extractColors(List<ProductVariant> variants) {
        List<Color> colors = new ArrayList<>();
        java.util.Set<String> added = new java.util.HashSet<>();
        for(ProductVariant v : variants){
            Color c = v.getColor();
            if(c!=null && !added.contains(c.getId())){
                colors.add(c);
                added.add(c.getId());
            }
        }
        return colors;
    }

    private List<Size> extractSizes(List<ProductVariant> variants) {
        List<Size> sizes = new ArrayList<>();
        java.util.Set<String> added = new java.util.HashSet<>();
        for(ProductVariant v : variants){
            Size s = v.getSize();
            if(s!=null && !added.contains(s.getId())){
                sizes.add(s);
                added.add(s.getId());
            }
        }
        return sizes;
    }

    private void onColorSelected(Color color) {
        // Tìm và chọn variant tương ứng với màu được chọn
        if (viewModel.getProductDetails().getValue() != null) {
            // Lấy size hiện tại nếu có
            ProductVariant currentVariant = viewModel.getSelectedVariant().getValue();
            String currentSizeId = currentVariant != null ? currentVariant.getSizeId() : null;
            
            // Tìm variant có màu được chọn và size hiện tại (nếu có)
            ProductVariant selectedVariant = null;
            for (ProductVariant variant : viewModel.getProductDetails().getValue().variants) {
                if (variant.getColorId().equals(color.getId())) {
                    if (currentSizeId != null && variant.getSizeId().equals(currentSizeId)) {
                        selectedVariant = variant;
                        break;
                    } else if (selectedVariant == null) {
                        selectedVariant = variant; // Fallback đến variant đầu tiên có màu này
                    }
                }
            }
            
            if (selectedVariant != null) {
                viewModel.selectVariant(selectedVariant);
                updatePriceDisplay(selectedVariant);
                colorAdapter.setSelectedColor(color);
            }
        }
    }

    private void onSizeSelected(Size size) {
        // Tìm và chọn variant tương ứng với size được chọn
        if (viewModel.getProductDetails().getValue() != null) {
            // Lấy màu hiện tại nếu có
            ProductVariant currentVariant = viewModel.getSelectedVariant().getValue();
            String currentColorId = currentVariant != null ? currentVariant.getColorId() : null;
            
            // Tìm variant có size được chọn và màu hiện tại (nếu có)
            ProductVariant selectedVariant = null;
            for (ProductVariant variant : viewModel.getProductDetails().getValue().variants) {
                if (variant.getSizeId().equals(size.getId())) {
                    if (currentColorId != null && variant.getColorId().equals(currentColorId)) {
                        selectedVariant = variant;
                        break;
                    } else if (selectedVariant == null) {
                        selectedVariant = variant; // Fallback đến variant đầu tiên có size này
                    }
                }
            }
            
            if (selectedVariant != null) {
                viewModel.selectVariant(selectedVariant);
                updatePriceDisplay(selectedVariant);
                sizeAdapter.setSelectedSize(size);
            }
        }
    }

    private void updatePriceDisplay(ProductVariant variant) {
        if (variant != null && binding != null) {
            binding.tvPrice.setText(String.format(Locale.getDefault(), 
                    "%,.0f đ", variant.getPrice().getAmount()));
            
            // Hiển thị thông tin variant được chọn
            String variantInfo = "Đã chọn: ";
            if (variant.getColorId() != null) {
                variantInfo += "Màu " + getColorName(variant.getColorId());
            }
            if (variant.getSizeId() != null) {
                variantInfo += ", Size " + getSizeName(variant.getSizeId());
            }
            
            // Có thể thêm TextView để hiển thị thông tin variant
            Toast.makeText(requireContext(), variantInfo, Toast.LENGTH_SHORT).show();
        }
    }

    private String getColorName(String colorId) {
        // Tìm tên màu từ danh sách màu
        if (colorAdapter != null) {
            for (Color color : colorAdapter.getColors()) {
                if (color.getId().equals(colorId)) {
                    return color.getName();
                }
            }
        }
        return "N/A";
    }

    private String getSizeName(String sizeId) {
        // Tìm tên size từ danh sách size
        if (sizeAdapter != null) {
            for (Size size : sizeAdapter.getSizes()) {
                if (size.getId().equals(sizeId)) {
                    return size.getName();
                }
            }
        }
        return "N/A";
    }

    private void loadData() {
        if (productId != null && !productId.isEmpty()) {
            viewModel.loadProductDetails(productId);
        }
    }

    private void showAddToCartDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Đã thêm vào giỏ hàng")
                .setMessage("Bạn muốn tiếp tục mua sắm hay đi tới giỏ hàng?")
                .setPositiveButton("Đi tới giỏ hàng", (dialog, which) -> {
                    // Gửi broadcast để MainActivity refresh cart badge
                    refreshMainActivityCartBadge();
                    Intent intent = CartActivity.createIntent(requireContext());
                    startActivity(intent);
                })
                .setNegativeButton("Tiếp tục mua sắm", (dialog, which) -> {
                    dialog.dismiss();
                    // Gửi broadcast để MainActivity refresh cart badge
                    refreshMainActivityCartBadge();
                })
                .setIcon(android.R.drawable.ic_dialog_info)
                .show();
    }

    /**
     * Gửi broadcast để MainActivity refresh cart badge
     */
    private void refreshMainActivityCartBadge() {
        Intent refreshIntent = new Intent("com.example.clothingshop.REFRESH_CART_BADGE");
        requireContext().sendBroadcast(refreshIntent);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    // Adapter cho ViewPager hiển thị ảnh sản phẩm
    private static class ProductImagePagerAdapter extends FragmentStateAdapter {
        private List<ProductImage> images;

        public ProductImagePagerAdapter(Fragment fragment, List<ProductImage> images) {
            super(fragment);
            this.images = images;
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            return ProductImageFragment.newInstance(images.get(position).getImageUrl());
        }

        @Override
        public int getItemCount() {
            return images.size();
        }

        public void updateData(List<ProductImage> newImages) {
            this.images = newImages;
            notifyDataSetChanged();
        }
    }
} 