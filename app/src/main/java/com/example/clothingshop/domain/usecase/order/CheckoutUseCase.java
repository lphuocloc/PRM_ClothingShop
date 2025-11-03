package com.example.clothingshop.domain.usecase.order;

import com.example.clothingshop.data.repository.CartRepository;
import com.example.clothingshop.data.repository.CustomerRepository;
import com.example.clothingshop.data.repository.OrderRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.data.repository.VariantRepository;
import com.example.clothingshop.domain.model.Address;
import com.example.clothingshop.domain.model.Cart;
import com.example.clothingshop.domain.model.CartItem;
import com.example.clothingshop.domain.model.Customer;
import com.example.clothingshop.domain.model.Money;
import com.example.clothingshop.domain.model.Order;
import com.example.clothingshop.domain.model.OrderItem;
import com.example.clothingshop.domain.model.ProductVariant;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

public class CheckoutUseCase {
    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final VariantRepository variantRepository;

    public CheckoutUseCase(CartRepository cartRepository,
                           OrderRepository orderRepository,
                           CustomerRepository customerRepository,
                           VariantRepository variantRepository) {
        this.cartRepository = cartRepository;
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.variantRepository = variantRepository;
    }

    public void execute(String customerId, String paymentMethod, String deliveryPhoneNumber, Address deliveryAddress, final UseCaseCallback<String> callback) {
        if (customerId == null || customerId.isEmpty()) {
            callback.onError("Khách hàng chưa đăng nhập");
            return;
        }

        // Lấy thông tin khách hàng
        customerRepository.getCustomerById(customerId, new RepositoryCallback<Customer>() {
            @Override
            public void onSuccess(Customer customer) {
                if (customer == null) {
                    callback.onError("Không tìm thấy thông tin khách hàng");
                    return;
                }

                // Lấy giỏ hàng
                cartRepository.getCart(customerId, new RepositoryCallback<Cart>() {
                    @Override
                    public void onSuccess(Cart cart) {
                        if (cart.getItems().isEmpty()) {
                            callback.onError("Giỏ hàng trống");
                            return;
                        }

                        // Kiểm tra tồn kho
                        checkInventory(cart.getItems(), new InventoryCheckCallback() {
                            @Override
                            public void onSuccess() {
                                // Tạo đơn hàng
                                Order order = new Order();
                                order.setCustomerId(customerId);
                                order.setRecipientName(customer.getFirstName() + " " + customer.getLastName());
                                // Sử dụng địa chỉ giao hàng mới nếu có, nếu không thì lấy từ customer
                                if (deliveryAddress != null) {
                                    order.setRecipientAddress(deliveryAddress);
                                } else {
                                order.setRecipientAddress(customer.getAddress());
                                }

                                if (deliveryPhoneNumber != null) {
                                    order.setRecipientPhone(deliveryPhoneNumber);
                                }

                                order.setOrderDate(new Date());
                                order.setStatus("Pending");
                                order.setPaymentMethod(paymentMethod);
                                order.setPaymentStatus("Unpaid");

                                // Tính tổng tiền
                                BigDecimal total = cart.getTotalPrice();
                                String currency = cart.getItems().get(0).getCurrency();
                                order.setTotalAmount(new Money(total, currency));

                                order.setCreatedOn(new Date());

                                // Tạo danh sách OrderItem từ CartItem
                                List<OrderItem> orderItems = new ArrayList<>();
                                for (CartItem cartItem : cart.getItems()) {
                                    OrderItem orderItem = new OrderItem();
                                    orderItem.setProductVariantId(cartItem.getVariantId());
                                    orderItem.setQuantity(cartItem.getQuantity());

                                    Money unitPrice = new Money(cartItem.getUnitPrice(), cartItem.getCurrency());
                                    orderItem.setUnitPrice(unitPrice);

                                    Money totalPrice = new Money(cartItem.getTotalPrice(), cartItem.getCurrency());
                                    orderItem.setTotalPrice(totalPrice);

                                    orderItem.setCreatedOn(new Date());
                                    orderItems.add(orderItem);
                                }

                                // Lưu đơn hàng và các mục đơn hàng
                                orderRepository.insertOrder(order, orderItems, new RepositoryCallback<String>() {
                                    @Override
                                    public void onSuccess(String orderId) {
                                        // Cập nhật tồn kho
                                        updateInventory(cart.getItems(), new InventoryUpdateCallback() {
                                            @Override
                                            public void onSuccess() {
                                                // Xóa giỏ hàng
                                                cartRepository.clearCart(customerId, new RepositoryCallback<Void>() {
                                                    @Override
                                                    public void onSuccess(Void result) {
                                                        callback.onSuccess(orderId);
                                                    }

                                                    @Override
                                                    public void onError(String message) {
                                                        callback.onSuccess(orderId); // Vẫn trả về thành công dù không xóa được giỏ hàng
                                                    }
                                                });
                                            }

                                            @Override
                                            public void onError(String message) {
                                                callback.onError("Đã tạo đơn hàng nhưng không cập nhật được tồn kho: " + message);
                                            }
                                        });
                                    }

                                    @Override
                                    public void onError(String message) {
                                        callback.onError("Không thể tạo đơn hàng: " + message);
                                    }
                                });
                            }

                            @Override
                            public void onError(String message) {
                                callback.onError(message);
                            }
                        });
                    }

                    @Override
                    public void onError(String message) {
                        callback.onError("Không thể lấy giỏ hàng: " + message);
                    }
                });
            }

            @Override
            public void onError(String message) {
                callback.onError("Không thể lấy thông tin khách hàng: " + message);
            }
        });
    }

    // Kiểm tra tồn kho cho tất cả các sản phẩm trong giỏ hàng
    private void checkInventory(List<CartItem> items, InventoryCheckCallback callback) {
        CountDownLatch latch = new CountDownLatch(items.size());
        AtomicBoolean hasError = new AtomicBoolean(false);
        AtomicReference<String> errorMessage = new AtomicReference<>("");

        for (CartItem item : items) {
            variantRepository.getVariantById(item.getVariantId(), new RepositoryCallback<ProductVariant>() {
                @Override
                public void onSuccess(ProductVariant variant) {
                    if (variant == null) {
                        hasError.set(true);
                        errorMessage.set("Sản phẩm không tồn tại: " + item.getProductName());
                    } else if (variant.getQuantityInStock() < item.getQuantity()) {
                        hasError.set(true);
                        errorMessage.set("Không đủ tồn kho cho sản phẩm: " + item.getProductName());
                    }
                    latch.countDown();
                }

                @Override
                public void onError(String message) {
                    hasError.set(true);
                    errorMessage.set("Lỗi kiểm tra tồn kho: " + message);
                    latch.countDown();
                }
            });
        }

        new Thread(() -> {
            try {
                latch.await();
                if (hasError.get()) {
                    callback.onError(errorMessage.get());
                } else {
                    callback.onSuccess();
                }
            } catch (InterruptedException e) {
                callback.onError("Lỗi kiểm tra tồn kho");
            }
        }).start();
    }

    // Cập nhật tồn kho sau khi đặt hàng
    private void updateInventory(List<CartItem> items, InventoryUpdateCallback callback) {
        CountDownLatch latch = new CountDownLatch(items.size());
        AtomicBoolean hasError = new AtomicBoolean(false);
        AtomicReference<String> errorMessage = new AtomicReference<>("");

        for (CartItem item : items) {
            variantRepository.getVariantById(item.getVariantId(), new RepositoryCallback<ProductVariant>() {
                @Override
                public void onSuccess(ProductVariant variant) {
                    if (variant != null) {
                        int newQuantity = variant.getQuantityInStock() - item.getQuantity();
                        variant.setQuantityInStock(newQuantity);
                        variant.setModifiedOn(new Date());

                        variantRepository.updateVariant(variant, new RepositoryCallback<Void>() {
                            @Override
                            public void onSuccess(Void result) {
                                latch.countDown();
                            }

                            @Override
                            public void onError(String message) {
                                hasError.set(true);
                                errorMessage.set("Không thể cập nhật tồn kho: " + message);
                                latch.countDown();
                            }
                        });
                    } else {
                        hasError.set(true);
                        errorMessage.set("Không tìm thấy sản phẩm");
                        latch.countDown();
                    }
                }

                @Override
                public void onError(String message) {
                    hasError.set(true);
                    errorMessage.set("Lỗi cập nhật tồn kho: " + message);
                    latch.countDown();
                }
            });
        }

        new Thread(() -> {
            try {
                latch.await();
                if (hasError.get()) {
                    callback.onError(errorMessage.get());
                } else {
                    callback.onSuccess();
                }
            } catch (InterruptedException e) {
                callback.onError("Lỗi cập nhật tồn kho");
            }
        }).start();
    }

    public interface UseCaseCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }

    private interface InventoryCheckCallback {
        void onSuccess();
        void onError(String message);
    }

    private interface InventoryUpdateCallback {
        void onSuccess();
        void onError(String message);
    }
}