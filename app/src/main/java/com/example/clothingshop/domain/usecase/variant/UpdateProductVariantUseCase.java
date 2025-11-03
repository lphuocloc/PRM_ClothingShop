package com.example.clothingshop.domain.usecase.variant;

import com.example.clothingshop.data.repository.VariantRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Money;
import com.example.clothingshop.domain.model.ProductVariant;

import java.math.BigDecimal;
import java.util.Date;

public class UpdateProductVariantUseCase {
    private final VariantRepository variantRepository;

    public UpdateProductVariantUseCase(VariantRepository variantRepository) {
        this.variantRepository = variantRepository;
    }

    public void execute(String id, BigDecimal price, String currency, String status,
                        int quantityInStock, String colorId, String sizeId, final UseCaseCallback<Void> callback) {

        variantRepository.getVariantById(id, new RepositoryCallback<ProductVariant>() {
            @Override
            public void onSuccess(ProductVariant variant) {
                if (variant != null) {
                    variant.setPrice(new Money(price, currency));
                    variant.setStatus(status);
                    variant.setQuantityInStock(quantityInStock);
                    variant.setColorId(colorId);
                    variant.setSizeId(sizeId);
                    variant.setModifiedOn(new Date());

                    variantRepository.updateVariant(variant, new RepositoryCallback<Void>() {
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