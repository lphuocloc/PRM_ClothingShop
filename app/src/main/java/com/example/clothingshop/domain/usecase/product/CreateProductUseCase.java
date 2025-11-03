package com.example.clothingshop.domain.usecase.product;

import com.example.clothingshop.data.repository.ProductRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Product;
import com.example.clothingshop.domain.model.ProductImage;

import java.util.Date;
import java.util.List;

public class CreateProductUseCase {
    private final ProductRepository productRepository;

    public CreateProductUseCase(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public void execute(String name, String description, String status, String brandId,
                        String categoryId, List<String> imageUrls, final UseCaseCallback<Void> callback) {

        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setStatus(status);
        product.setBrandId(brandId);
        product.setCategoryId(categoryId);
        product.setCreatedOn(new Date());

        // Tạo danh sách hình ảnh sản phẩm từ URL
        List<ProductImage> productImages = null;
        if (imageUrls != null && !imageUrls.isEmpty()) {
            productImages = new java.util.ArrayList<>();
            for (String url : imageUrls) {
                ProductImage image = new ProductImage();
                image.setUrl(url);
                productImages.add(image);
            }
            // Đặt ảnh đại diện cho sản phẩm là ảnh đầu tiên
            product.setImageUrl(imageUrls.get(0));
        }

        productRepository.insertProduct(product, productImages, new RepositoryCallback<Void>() {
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