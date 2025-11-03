package com.example.clothingshop.domain.usecase.cart;

import com.example.clothingshop.data.repository.CartRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.data.repository.VariantRepository;
import com.example.clothingshop.domain.model.Cart;
import com.example.clothingshop.domain.model.CartItem;
import com.example.clothingshop.domain.model.ProductVariant;

public class UpdateCartItemQuantityUseCase {
    private final CartRepository cartRepository;
    private final VariantRepository variantRepository;

    public UpdateCartItemQuantityUseCase(CartRepository cartRepository, VariantRepository variantRepository) {
        this.cartRepository = cartRepository;
        this.variantRepository = variantRepository;
    }

    public void execute(String userId, String cartItemId, int newQuantity, final UseCaseCallback<Void> callback) {
        if (newQuantity <= 0) {
            callback.onError("Số lượng phải lớn hơn 0");
            return;
        }

        cartRepository.getCart(userId, new RepositoryCallback<Cart>() {
            @Override
            public void onSuccess(Cart cart) {
                // Tìm item trong giỏ hàng
                CartItem targetItem = null;
                for (CartItem item : cart.getItems()) {
                    if (item.getId().equals(cartItemId)) {
                        targetItem = item;
                        break;
                    }
                }

                if (targetItem == null) {
                    callback.onError("Không tìm thấy sản phẩm trong giỏ hàng");
                    return;
                }

                // Kiểm tra tồn kho
                variantRepository.getVariantById(targetItem.getVariantId(), new RepositoryCallback<ProductVariant>() {
                    @Override
                    public void onSuccess(ProductVariant variant) {
                        if (variant == null) {
                            callback.onError("Không tìm thấy biến thể sản phẩm");
                            return;
                        }

                        if (variant.getQuantityInStock() < newQuantity) {
                            callback.onError("Số lượng yêu cầu vượt quá số lượng có sẵn");
                            return;
                        }

                        // Cập nhật số lượng
                        cartRepository.updateCartItemQuantity(userId, cartItemId, newQuantity, new RepositoryCallback<Void>() {
                            @Override
                            public void onSuccess(Void result) {
                                callback.onSuccess(null);
                            }

                            @Override
                            public void onError(String message) {
                                callback.onError("Không thể cập nhật số lượng: " + message);
                            }
                        });
                    }

                    @Override
                    public void onError(String message) {
                        callback.onError("Lỗi khi kiểm tra tồn kho: " + message);
                    }
                });
            }

            @Override
            public void onError(String message) {
                callback.onError("Không thể tải giỏ hàng: " + message);
            }
        });
    }

    public interface UseCaseCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }
}