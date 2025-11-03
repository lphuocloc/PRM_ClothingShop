package com.example.clothingshop.domain.usecase.variant;

import com.example.clothingshop.data.repository.VariantRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.ProductVariant;

import java.util.List;

public class GetProductVariantsUseCase {
    private final VariantRepository variantRepository;

    public GetProductVariantsUseCase(VariantRepository variantRepository) {
        this.variantRepository = variantRepository;
    }

    public void execute(String productId, final UseCaseCallback<List<ProductVariant>> callback) {
        variantRepository.getVariantsByProductId(productId, new RepositoryCallback<List<ProductVariant>>() {
            @Override
            public void onSuccess(List<ProductVariant> variants) {
                callback.onSuccess(variants);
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