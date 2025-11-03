package com.example.clothingshop.domain.usecase.variant;

import com.example.clothingshop.data.repository.VariantRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.ProductVariant;

public class DeleteProductVariantUseCase {
    private final VariantRepository variantRepository;

    public DeleteProductVariantUseCase(VariantRepository variantRepository) {
        this.variantRepository = variantRepository;
    }

    public void execute(String id, final UseCaseCallback<Void> callback) {
        variantRepository.getVariantById(id, new RepositoryCallback<ProductVariant>() {
            @Override
            public void onSuccess(ProductVariant variant) {
                if (variant != null) {
                    variantRepository.deleteVariant(variant, new RepositoryCallback<Void>() {
                        @Override
                        public void onSuccess(Void result) {
                            callback.onSuccess(result);
                        }

                        @Override
                        public void onError(String message) {
                            callback.onError(message);
                        }
                    });
                } else {
                    callback.onError("Variant not found");
                }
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