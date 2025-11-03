package com.example.clothingshop.domain.usecase.variant;

import com.example.clothingshop.data.repository.VariantRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Money;
import com.example.clothingshop.domain.model.ProductVariant;
import com.example.clothingshop.domain.model.VariantImage;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

public class CreateProductVariantUseCase {
    private final VariantRepository variantRepository;

    public CreateProductVariantUseCase(VariantRepository variantRepository) {
        this.variantRepository = variantRepository;
    }

    public void execute(BigDecimal price, String currency, String status, int quantityInStock,
                        String productId, String colorId, String sizeId,
                        List<String> imageUrls, final UseCaseCallback<Void> callback) {

        ProductVariant variant = new ProductVariant();
        variant.setPrice(new Money(price, currency));
        variant.setStatus(status);
        variant.setQuantityInStock(quantityInStock);
        variant.setProductId(productId);
        variant.setColorId(colorId);
        variant.setSizeId(sizeId);
        variant.setCreatedOn(new Date());

        // Tạo danh sách hình ảnh biến thể từ URL
        List<VariantImage> variantImages = null;
        if (imageUrls != null && !imageUrls.isEmpty()) {
            variantImages = new java.util.ArrayList<>();
            for (String url : imageUrls) {
                VariantImage image = new VariantImage();
                image.setUrl(url);
                variantImages.add(image);
            }
            // Đặt ảnh đại diện cho biến thể là ảnh đầu tiên
            variant.setImageUrl(imageUrls.get(0));
        }

        variantRepository.insertVariant(variant, variantImages, new RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                callback.onSuccess(result);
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