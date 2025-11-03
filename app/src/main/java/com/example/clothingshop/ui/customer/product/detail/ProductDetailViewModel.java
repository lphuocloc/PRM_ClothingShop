package com.example.clothingshop.ui.customer.product.detail;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.clothingshop.data.local.SharedPreferencesHelper;
import com.example.clothingshop.data.repository.CartRepository;
import com.example.clothingshop.data.repository.ProductRepository;
import com.example.clothingshop.data.repository.VariantRepository;
import com.example.clothingshop.domain.model.Cart;
import com.example.clothingshop.domain.model.ProductImage;
import com.example.clothingshop.domain.model.ProductVariant;
import com.example.clothingshop.domain.model.ProductWithVariants;
import com.example.clothingshop.domain.usecase.cart.AddToCartUseCase;
import com.example.clothingshop.domain.usecase.product.GetProductDetailUseCase;

import java.util.ArrayList;
import java.util.List;

public class ProductDetailViewModel extends ViewModel {
    private final GetProductDetailUseCase getProductDetailUseCase;
    private final AddToCartUseCase addToCartUseCase;
    private final SharedPreferencesHelper preferencesHelper;
    private final VariantRepository variantRepository;
    
    private final MutableLiveData<ProductWithVariants> productDetails = new MutableLiveData<>();
    private final MutableLiveData<List<ProductImage>> images = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<ProductVariant> selectedVariant = new MutableLiveData<>();
    private final MutableLiveData<Integer> quantity = new MutableLiveData<>(1);
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> addToCartSuccess = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> canBePurchased = new MutableLiveData<>(false);

    public ProductDetailViewModel(Context context) {
        ProductRepository productRepository = new ProductRepository(context);
        CartRepository cartRepository = new CartRepository(context);
        this.variantRepository = new VariantRepository(context);
        preferencesHelper = new SharedPreferencesHelper(context);
        
        getProductDetailUseCase = new GetProductDetailUseCase(productRepository);
        addToCartUseCase = new AddToCartUseCase(cartRepository, productRepository, this.variantRepository);
    }

    public void loadProductDetails(String productId) {
        isLoading.setValue(true);
        getProductDetailUseCase.execute(productId, new GetProductDetailUseCase.UseCaseCallback<ProductWithVariants>() {
            @Override
            public void onSuccess(ProductWithVariants result) {
                productDetails.postValue(result);
                images.postValue(result.images);
                
                // Kiểm tra sản phẩm có variant hay không
                boolean hasVariants = result.variants != null && !result.variants.isEmpty();
                canBePurchased.postValue(hasVariants);
                
                // Mặc định chọn biến thể đầu tiên nếu có
                if (hasVariants) {
                    selectedVariant.postValue(result.variants.get(0));
                }
                
                isLoading.postValue(false);
            }

            @Override
            public void onError(String message) {
                errorMessage.postValue(message);
                isLoading.postValue(false);
            }
        });
    }

    public void selectVariant(ProductVariant variant) {
        selectedVariant.setValue(variant);
        if(variant!=null){
            if(variant.getImageUrl()!=null && !variant.getImageUrl().isEmpty()){
                updateImagesWithVariantUrl(variant.getImageUrl(), variant.getProductId());
            } else {
                // Thử lấy ảnh từ bảng VariantImages
                variantRepository.getVariantImages(variant.getId(), new com.example.clothingshop.data.repository.RepositoryCallback<java.util.List<com.example.clothingshop.domain.model.VariantImage>>() {
                    @Override public void onSuccess(java.util.List<com.example.clothingshop.domain.model.VariantImage> result) {
                        if(result!=null && !result.isEmpty()){
                            updateImagesWithVariantUrl(result.get(0).getUrl(), variant.getProductId());
                        }
                    }
                    @Override public void onError(String message) { /* ignore */ }
                });
            }
        }
    }

    private void updateImagesWithVariantUrl(String url, String productId){
        java.util.List<ProductImage> list = new java.util.ArrayList<>();
        ProductImage pi = new ProductImage();
        pi.setUrl(url);
        pi.setProductId(productId!=null? productId : "");
        list.add(pi);
        java.util.List<ProductImage> current = images.getValue();
        if(current!=null){
            for(ProductImage img: current){
                if(!img.getUrl().equals(url)) list.add(img);
            }
        }
        images.postValue(list);
    }

    public void incrementQuantity() {
        Integer current = quantity.getValue();
        if (current != null) {
            quantity.setValue(current + 1);
        }
    }

    public void decrementQuantity() {
        Integer current = quantity.getValue();
        if (current != null && current > 1) {
            quantity.setValue(current - 1);
        }
    }

    public void addToCart() {
        // Kiểm tra xem sản phẩm có thể mua hay không
        if (Boolean.FALSE.equals(canBePurchased.getValue())) {
            errorMessage.postValue("Sản phẩm này không thể mua");
            return;
        }
        
        ProductWithVariants product = productDetails.getValue();
        ProductVariant variant = selectedVariant.getValue();
        Integer qty = quantity.getValue();

        if (product != null && variant != null && qty != null) {
            String userId = preferencesHelper.getCurrentUserId();
            addToCartUseCase.execute(userId, variant.getId(), qty, new AddToCartUseCase.UseCaseCallback<Void>() {
                @Override
                public void onSuccess(Void result) {
                    addToCartSuccess.postValue(true);
                }

                @Override
                public void onError(String message) {
                    errorMessage.postValue(message);
                }
            });
        }
    }

    // Getter methods
    public LiveData<ProductWithVariants> getProductDetails() {
        return productDetails;
    }

    public LiveData<List<ProductImage>> getImages() {
        return images;
    }
    
    public LiveData<ProductVariant> getSelectedVariant() {
        return selectedVariant;
    }
    
    public LiveData<Integer> getQuantity() {
        return quantity;
    }
    
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }
    
    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }
    
    public LiveData<Boolean> getAddToCartSuccess() {
        return addToCartSuccess;
    }
    
    public LiveData<Boolean> getCanBePurchased() {
        return canBePurchased;
    }
    
    public void resetAddToCartSuccess() {
        addToCartSuccess.setValue(false);
    }

    public static class Factory implements ViewModelProvider.Factory {
        private final Context context;

        public Factory(Context context) {
            this.context = context;
        }

        @NonNull
        @Override
        @SuppressWarnings("unchecked")
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (modelClass.isAssignableFrom(ProductDetailViewModel.class)) {
                return (T) new ProductDetailViewModel(context);
            }
            throw new IllegalArgumentException("Unknown ViewModel class");
        }
    }
} 