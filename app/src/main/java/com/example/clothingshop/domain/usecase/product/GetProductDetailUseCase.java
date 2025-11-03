package com.example.clothingshop.domain.usecase.product;

import com.example.clothingshop.data.repository.ProductRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.ProductWithVariants;

public class GetProductDetailUseCase {
    private final ProductRepository productRepository;

    public GetProductDetailUseCase(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public void execute(String productId, final UseCaseCallback<ProductWithVariants> callback) {
        productRepository.getProductWithVariants(productId, new RepositoryCallback<ProductWithVariants>() {
            @Override
            public void onSuccess(ProductWithVariants productWithVariants) {
                callback.onSuccess(productWithVariants);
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