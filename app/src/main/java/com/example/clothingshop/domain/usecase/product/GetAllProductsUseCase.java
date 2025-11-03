package com.example.clothingshop.domain.usecase.product;

import com.example.clothingshop.data.repository.ProductRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Product;

import java.util.List;

public class GetAllProductsUseCase {
    private final ProductRepository productRepository;

    public GetAllProductsUseCase(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public void execute(final UseCaseCallback<List<Product>> callback) {
        productRepository.getAllProducts(new RepositoryCallback<List<Product>>() {
            @Override
            public void onSuccess(List<Product> products) {
                callback.onSuccess(products);
            }

            @Override
            public void onError(String message) {
                callback.onError(message);
            }
        });
    }

    public interface UseCaseCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }
} 