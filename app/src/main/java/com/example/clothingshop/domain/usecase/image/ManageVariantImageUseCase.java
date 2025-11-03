package com.example.clothingshop.domain.usecase.image;

import com.example.clothingshop.data.repository.VariantRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.VariantImage;

import java.util.List;

public class ManageVariantImageUseCase {
    private final VariantRepository variantRepository;

    public ManageVariantImageUseCase(VariantRepository variantRepository) {
        this.variantRepository = variantRepository;
    }

    public void execute(String variantId, List<String> imageUrls, final UseCaseCallback<Void> callback) {
        // Tạo danh sách hình ảnh từ URLs
        List<VariantImage> images = new java.util.ArrayList<>();
        for (String url : imageUrls) {
            VariantImage image = new VariantImage();
            image.setUrl(url);
            image.setVariantId(variantId);
            images.add(image);
        }

        variantRepository.updateVariantImages(variantId, images, new RepositoryCallback<Void>() {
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

    public void getVariantImages(String variantId, final UseCaseCallback<List<VariantImage>> callback) {
        variantRepository.getVariantImages(variantId, new RepositoryCallback<List<VariantImage>>() {
            @Override
            public void onSuccess(List<VariantImage> images) {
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