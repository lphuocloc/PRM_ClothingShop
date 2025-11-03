package com.example.clothingshop.domain.usecase.image;

import com.example.clothingshop.data.repository.ProductRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.ProductImage;

import java.util.List;

public class ManageProductImageUseCase {
    private final ProductRepository productRepository;

    public ManageProductImageUseCase(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public void execute(String productId, List<String> imageUrls, final UseCaseCallback<Void> callback) {
        // Tạo danh sách hình ảnh từ URLs
        List<ProductImage> images = new java.util.ArrayList<>();
        for (String url : imageUrls) {
            ProductImage image = new ProductImage();
            image.setUrl(url);
            image.setProductId(productId);
            images.add(image);
        }

        productRepository.updateProductImages(productId, images, new RepositoryCallback<Void>() {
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

    public void getProductImages(String productId, final UseCaseCallback<List<ProductImage>> callback) {
        productRepository.getProductImages(productId, new RepositoryCallback<List<ProductImage>>() {
            @Override
            public void onSuccess(List<ProductImage> images) {
                callback.onSuccess(images);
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