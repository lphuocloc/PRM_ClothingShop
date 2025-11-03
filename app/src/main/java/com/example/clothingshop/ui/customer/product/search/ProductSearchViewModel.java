package com.example.clothingshop.ui.customer.product.search;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.clothingshop.data.repository.ProductRepository;
import com.example.clothingshop.domain.model.Product;
import com.example.clothingshop.domain.usecase.product.SearchProductsUseCase;

import java.util.ArrayList;
import java.util.List;

public class ProductSearchViewModel extends ViewModel {
    private final SearchProductsUseCase searchProductsUseCase;
    private final MutableLiveData<List<Product>> searchResults = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isSearchPerformed = new MutableLiveData<>(false);

    public ProductSearchViewModel(Context context) {
        ProductRepository productRepository = new ProductRepository(context);
        searchProductsUseCase = new SearchProductsUseCase(productRepository);
    }

    public void searchProducts(String query) {
        if (query == null || query.trim().isEmpty()) {
            searchResults.setValue(new ArrayList<>());
            isSearchPerformed.setValue(false);
            return;
        }

        isLoading.setValue(true);
        isSearchPerformed.setValue(true);
        
        searchProductsUseCase.execute(query.trim(), new SearchProductsUseCase.UseCaseCallback<List<Product>>() {
            @Override
            public void onSuccess(List<Product> result) {
                searchResults.postValue(result);
                isLoading.postValue(false);
            }

            @Override
            public void onError(String message) {
                errorMessage.postValue(message);
                isLoading.postValue(false);
            }
        });
    }

    public LiveData<List<Product>> getSearchResults() {
        return searchResults;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }
    
    public LiveData<Boolean> getIsSearchPerformed() {
        return isSearchPerformed;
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
            if (modelClass.isAssignableFrom(ProductSearchViewModel.class)) {
                return (T) new ProductSearchViewModel(context);
            }
            throw new IllegalArgumentException("Unknown ViewModel class");
        }
    }
} 