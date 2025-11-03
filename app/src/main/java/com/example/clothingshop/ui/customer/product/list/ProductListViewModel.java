package com.example.clothingshop.ui.customer.product.list;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.clothingshop.data.repository.ProductRepository;
import com.example.clothingshop.domain.model.Product;
import com.example.clothingshop.domain.usecase.product.GetProductsByCategoryUseCase;
import com.example.clothingshop.domain.usecase.product.GetAllProductsUseCase;

import java.util.List;

public class ProductListViewModel extends ViewModel {
    private final GetProductsByCategoryUseCase getProductsByCategoryUseCase;
    private final GetAllProductsUseCase getAllProductsUseCase;
    private final MutableLiveData<List<Product>> products = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    public ProductListViewModel(Context context) {
        ProductRepository productRepository = new ProductRepository(context);
        getProductsByCategoryUseCase = new GetProductsByCategoryUseCase(productRepository);
        getAllProductsUseCase = new GetAllProductsUseCase(productRepository);
    }

    public void loadProductsByCategory(String categoryId) {
        isLoading.setValue(true);
        getProductsByCategoryUseCase.execute(categoryId, new GetProductsByCategoryUseCase.UseCaseCallback<List<Product>>() {
            @Override
            public void onSuccess(List<Product> result) {
                products.postValue(result);
                isLoading.postValue(false);
            }

            @Override
            public void onError(String message) {
                errorMessage.postValue(message);
                isLoading.postValue(false);
            }
        });
    }

    public void loadAllProducts() {
        isLoading.setValue(true);
        getAllProductsUseCase.execute(new GetAllProductsUseCase.UseCaseCallback<List<Product>>() {
            @Override
            public void onSuccess(List<Product> result) {
                products.postValue(result);
                isLoading.postValue(false);
            }

            @Override
            public void onError(String message) {
                errorMessage.postValue(message);
                isLoading.postValue(false);
            }
        });
    }

    public LiveData<List<Product>> getProducts() {
        return products;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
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
            if (modelClass.isAssignableFrom(ProductListViewModel.class)) {
                return (T) new ProductListViewModel(context);
            }
            throw new IllegalArgumentException("Unknown ViewModel class");
        }
    }
} 