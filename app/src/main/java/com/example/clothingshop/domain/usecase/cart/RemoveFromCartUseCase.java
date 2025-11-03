package com.example.clothingshop.domain.usecase.cart;

import com.example.clothingshop.data.repository.CartRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;

public class RemoveFromCartUseCase {
    private final CartRepository cartRepository;

    public RemoveFromCartUseCase(CartRepository cartRepository) {
        this.cartRepository = cartRepository;
    }

    public void execute(String userId, String cartItemId, final UseCaseCallback<Void> callback) {
        cartRepository.removeFromCart(userId, cartItemId, new RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                callback.onSuccess(null);
            }

            @Override
            public void onError(String message) {
                callback.onError("Không thể xóa sản phẩm khỏi giỏ hàng: " + message);
            }
        });
    }

    public interface UseCaseCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }
}