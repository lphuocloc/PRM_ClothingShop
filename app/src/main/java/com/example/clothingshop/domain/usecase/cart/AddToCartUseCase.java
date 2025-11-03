package com.example.clothingshop.domain.usecase.cart;

import com.example.clothingshop.data.repository.CartRepository;
import com.example.clothingshop.data.repository.ProductRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.data.repository.VariantRepository;
import com.example.clothingshop.domain.model.CartItem;
import com.example.clothingshop.domain.model.Color;
import com.example.clothingshop.domain.model.Product;
import com.example.clothingshop.domain.model.ProductVariant;
import com.example.clothingshop.domain.model.Size;

public class AddToCartUseCase {
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final VariantRepository variantRepository;

    public AddToCartUseCase(CartRepository cartRepository,
                            ProductRepository productRepository,
                            VariantRepository variantRepository) {
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
        this.variantRepository = variantRepository;
    }

    public void execute(String userId, String variantId, int quantity, final UseCaseCallback<Void> callback) {
        // Kiểm tra số lượng
        if (quantity <= 0) {
            callback.onError("Số lượng phải lớn hơn 0");
            return;
        }

        // Lấy thông tin biến thể sản phẩm
        variantRepository.getVariantById(variantId, new RepositoryCallback<ProductVariant>() {
            @Override
            public void onSuccess(ProductVariant variant) {
                if (variant == null) {
                    callback.onError("Không tìm thấy biến thể sản phẩm");
                    return;
                }

                if (variant.getQuantityInStock() < quantity) {
                    callback.onError("Số lượng yêu cầu vượt quá số lượng có sẵn");
                    return;
                }

                // Lấy thông tin sản phẩm
                productRepository.getProductById(variant.getProductId(), new RepositoryCallback<Product>() {
                    @Override
                    public void onSuccess(Product product) {
                        if (product == null) {
                            callback.onError("Không tìm thấy sản phẩm");
                            return;
                        }

                        // Tạo CartItem
                        CartItem cartItem = new CartItem();
                        cartItem.setVariantId(variant.getId());
                        cartItem.setProductId(product.getId());
                        cartItem.setProductName(product.getName());
                        cartItem.setQuantity(quantity);
                        cartItem.setUnitPrice(variant.getPrice().getAmount());
                        cartItem.setCurrency(variant.getPrice().getCurrency());
                        cartItem.setColorId(variant.getColorId());
                        cartItem.setSizeId(variant.getSizeId());

                        // Thêm vào giỏ hàng
                        cartRepository.addToCart(userId, cartItem, new RepositoryCallback<Void>() {
                            @Override
                            public void onSuccess(Void result) {
                                callback.onSuccess(null);
                            }

                            @Override
                            public void onError(String message) {
                                callback.onError("Không thể thêm vào giỏ hàng: " + message);
                            }
                        });
                    }

                    @Override
                    public void onError(String message) {
                        callback.onError("Lỗi khi lấy thông tin sản phẩm: " + message);
                    }
                });
            }

            @Override
            public void onError(String message) {
                callback.onError("Lỗi khi lấy thông tin biến thể: " + message);
            }
        });
    }

    public interface UseCaseCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }
}