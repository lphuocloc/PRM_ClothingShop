package com.example.clothingshop.domain.usecase.cart;

import com.example.clothingshop.data.repository.CartRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Cart;
import com.example.clothingshop.domain.model.CartItem;

import java.math.BigDecimal;

public class CalculateCartTotalUseCase {
    private final CartRepository cartRepository;

    public CalculateCartTotalUseCase(CartRepository cartRepository) {
        this.cartRepository = cartRepository;
    }

    public void execute(String userId, final UseCaseCallback<CartTotal> callback) {
        cartRepository.getCart(userId, new RepositoryCallback<Cart>() {
            @Override
            public void onSuccess(Cart cart) {
                int itemCount = cart.getItemCount();
                int totalQuantity = cart.getTotalItemQuantity();
                BigDecimal subtotal = cart.getTotalPrice();

                // Có thể tính thêm thuế, phí vận chuyển, v.v.
                BigDecimal shippingFee = BigDecimal.ZERO; // Phí vận chuyển, có thể dựa vào logic nghiệp vụ
                BigDecimal tax = BigDecimal.ZERO; // Thuế, có thể dựa vào logic nghiệp vụ

                BigDecimal total = subtotal.add(shippingFee).add(tax);

                CartTotal cartTotal = new CartTotal(
                        itemCount,
                        totalQuantity,
                        subtotal,
                        shippingFee,
                        tax,
                        total,
                        cart.getItems().isEmpty() ? "" : cart.getItems().get(0).getCurrency()
                );

                callback.onSuccess(cartTotal);
            }

            @Override
            public void onError(String message) {
                callback.onError("Không thể tính tổng giỏ hàng: " + message);
            }
        });
    }

    public static class CartTotal {
        private final int itemCount;
        private final int totalQuantity;
        private final BigDecimal subtotal;
        private final BigDecimal shippingFee;
        private final BigDecimal tax;
        private final BigDecimal total;
        private final String currency;

        public CartTotal(int itemCount, int totalQuantity, BigDecimal subtotal,
                         BigDecimal shippingFee, BigDecimal tax, BigDecimal total,
                         String currency) {
            this.itemCount = itemCount;
            this.totalQuantity = totalQuantity;
            this.subtotal = subtotal;
            this.shippingFee = shippingFee;
            this.tax = tax;
            this.total = total;
            this.currency = currency;
        }

        public int getItemCount() { return itemCount; }
        public int getTotalQuantity() { return totalQuantity; }
        public BigDecimal getSubtotal() { return subtotal; }
        public BigDecimal getShippingFee() { return shippingFee; }
        public BigDecimal getTax() { return tax; }
        public BigDecimal getTotal() { return total; }
        public String getCurrency() { return currency; }
    }

    public interface UseCaseCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }
}