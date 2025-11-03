package com.example.clothingshop.domain.usecase.product;

import com.example.clothingshop.data.repository.ProductRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Product;

import java.util.Date;

public class UpdateProductUseCase {
    private final ProductRepository productRepository;

    public UpdateProductUseCase(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public void execute(String id, String name, String description, String status,
                        String brandId, String categoryId, final UseCaseCallback<Void> callback) {

        productRepository.getProductById(id, new RepositoryCallback<Product>() {
            @Override
            public void onSuccess(Product product) {
                if (product != null) {
                    product.setName(name);
                    product.setDescription(description);
                    product.setStatus(status);
                    product.setBrandId(brandId);
                    product.setCategoryId(categoryId);
                    product.setModifiedOn(new Date());

                    productRepository.updateProduct(product, new RepositoryCallback<Void>() {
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
                    callback.onError("Product not found");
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