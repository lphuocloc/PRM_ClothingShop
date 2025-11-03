package com.example.clothingshop.domain.usecase.order.customer;

import com.example.clothingshop.data.repository.OrderRepository;
import com.example.clothingshop.data.repository.ProductRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.data.repository.VariantRepository;
import com.example.clothingshop.domain.model.OrderItem;
import com.example.clothingshop.domain.model.OrderWithItems;
import com.example.clothingshop.domain.model.Product;
import com.example.clothingshop.domain.model.ProductVariant;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

public class GetOrderDetailsUseCase {
    private final OrderRepository orderRepository;
    private final VariantRepository variantRepository;
    private final ProductRepository productRepository;

    public GetOrderDetailsUseCase(OrderRepository orderRepository,
                                  VariantRepository variantRepository,
                                  ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.variantRepository = variantRepository;
        this.productRepository = productRepository;
    }

    /**
     * Lấy thông tin chi tiết của một đơn hàng
     * @param orderId ID của đơn hàng
     * @param customerId ID của khách hàng (để xác minh đơn hàng thuộc về khách hàng này)
     * @param callback Callback để trả về kết quả
     */
    public void execute(String orderId, String customerId, final UseCaseCallback<OrderWithItems> callback) {
        if (orderId == null || orderId.isEmpty()) {
            callback.onError("ID đơn hàng không hợp lệ");
            return;
        }

        orderRepository.getOrderWithItems(orderId, new RepositoryCallback<OrderWithItems>() {
            @Override
            public void onSuccess(OrderWithItems orderWithItems) {
                if (orderWithItems == null) {
                    callback.onError("Không tìm thấy đơn hàng");
                    return;
                }

                // Xác minh đơn hàng thuộc về khách hàng này
                if (customerId != null && !customerId.isEmpty() &&
                        !customerId.equals(orderWithItems.order.getCustomerId())) {
                    callback.onError("Bạn không có quyền xem đơn hàng này");
                    return;
                }

                // Nếu không có item nào, trả về kết quả luôn
                if (orderWithItems.items == null || orderWithItems.items.isEmpty()) {
                    callback.onSuccess(orderWithItems);
                    return;
                }

                // Lấy thêm thông tin sản phẩm và biến thể cho mỗi OrderItem
                enrichOrderItems(orderWithItems, callback);
            }

            @Override
            public void onError(String message) {
                callback.onError("Không thể tải chi tiết đơn hàng: " + message);
            }
        });
    }

    /**
     * Lấy thông tin chi tiết của một đơn hàng mà không kiểm tra quyền sở hữu
     * @param orderId ID của đơn hàng
     * @param callback Callback để trả về kết quả
     */
    public void executeWithoutVerification(String orderId, final UseCaseCallback<OrderWithItems> callback) {
        execute(orderId, null, callback);
    }

    /**
     * Bổ sung thông tin sản phẩm và biến thể cho mỗi OrderItem
     */
    private void enrichOrderItems(OrderWithItems orderWithItems, final UseCaseCallback<OrderWithItems> callback) {
        CountDownLatch latch = new CountDownLatch(orderWithItems.items.size() * 2);  // Mỗi item cần truy vấn cả variant và product
        AtomicInteger errorCount = new AtomicInteger(0);

        for (OrderItem item : orderWithItems.items) {
            // Lấy thông tin biến thể
            variantRepository.getVariantById(item.getProductVariantId(), new RepositoryCallback<ProductVariant>() {
                @Override
                public void onSuccess(ProductVariant variant) {
                    if (variant != null) {
                        // Đặt các thông tin biến thể vào một extension của OrderItem
                        item.setVariant(variant);

                        // Tiếp tục lấy thông tin sản phẩm
                        productRepository.getProductById(variant.getProductId(), new RepositoryCallback<Product>() {
                            @Override
                            public void onSuccess(Product product) {
                                if (product != null) {
                                    // Đặt thông tin sản phẩm vào extension của OrderItem
                                    item.setProduct(product);
                                }
                                latch.countDown();  // Đếm 1 lần cho product
                            }

                            @Override
                            public void onError(String message) {
                                errorCount.incrementAndGet();
                                latch.countDown();  // Vẫn phải đếm mặc dù có lỗi
                            }
                        });
                    } else {
                        latch.countDown();  // Đếm 1 lần cho product nếu không có variant
                    }

                    latch.countDown();  // Đếm 1 lần cho variant
                }

                @Override
                public void onError(String message) {
                    errorCount.incrementAndGet();
                    latch.countDown();  // Đếm 1 lần cho variant
                    latch.countDown();  // Đếm 1 lần cho product dù không lấy được
                }
            });
        }

        // Chờ tất cả các lệnh gọi API hoàn thành
        new Thread(() -> {
            try {
                latch.await();
                if (errorCount.get() > 0) {
                    // Vẫn trả về dữ liệu dù có một số lỗi
                    callback.onSuccess(orderWithItems);
                } else {
                    callback.onSuccess(orderWithItems);
                }
            } catch (InterruptedException e) {
                callback.onError("Lỗi khi lấy thông tin chi tiết đơn hàng");
            }
        }).start();
    }

    public interface UseCaseCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }
}