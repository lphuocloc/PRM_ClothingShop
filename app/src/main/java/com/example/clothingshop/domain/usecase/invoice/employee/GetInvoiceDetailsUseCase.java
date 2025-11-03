package com.example.clothingshop.domain.usecase.invoice.employee;

import com.example.clothingshop.data.repository.InvoiceRepository;
import com.example.clothingshop.data.repository.OrderRepository;
import com.example.clothingshop.data.repository.ProductRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.data.repository.VariantRepository;
import com.example.clothingshop.domain.model.InvoiceItem;
import com.example.clothingshop.domain.model.InvoiceWithItems;
import com.example.clothingshop.domain.model.Order;
import com.example.clothingshop.domain.model.Product;
import com.example.clothingshop.domain.model.ProductVariant;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

public class GetInvoiceDetailsUseCase {
    private final InvoiceRepository invoiceRepository;
    private final OrderRepository orderRepository;
    private final VariantRepository variantRepository;
    private final ProductRepository productRepository;

    public GetInvoiceDetailsUseCase(InvoiceRepository invoiceRepository,
                                    OrderRepository orderRepository,
                                    VariantRepository variantRepository,
                                    ProductRepository productRepository) {
        this.invoiceRepository = invoiceRepository;
        this.orderRepository = orderRepository;
        this.variantRepository = variantRepository;
        this.productRepository = productRepository;
    }

    /**
     * Lấy chi tiết hóa đơn theo ID hóa đơn
     * @param invoiceId ID của hóa đơn
     * @param callback Callback để trả về kết quả
     */
    public void execute(String invoiceId, final UseCaseCallback<InvoiceDetailsResult> callback) {
        if (invoiceId == null || invoiceId.isEmpty()) {
            callback.onError("ID hóa đơn không hợp lệ");
            return;
        }

        invoiceRepository.getInvoiceWithItems(invoiceId, new RepositoryCallback<InvoiceWithItems>() {
            @Override
            public void onSuccess(InvoiceWithItems invoiceWithItems) {
                if (invoiceWithItems == null || invoiceWithItems.invoice == null) {
                    callback.onError("Không tìm thấy hóa đơn");
                    return;
                }

                // Lấy thông tin đơn hàng liên quan
                orderRepository.getOrderById(invoiceWithItems.invoice.getOrderId(), new RepositoryCallback<Order>() {
                    @Override
                    public void onSuccess(Order order) {
                        // Nếu không có mục hóa đơn hoặc không tìm thấy đơn hàng
                        if (invoiceWithItems.items == null || invoiceWithItems.items.isEmpty() || order == null) {
                            InvoiceDetailsResult result = new InvoiceDetailsResult(invoiceWithItems, order, null);
                            callback.onSuccess(result);
                            return;
                        }

                        // Bổ sung thông tin sản phẩm và biến thể cho mỗi mục hóa đơn
                        enrichInvoiceItems(invoiceWithItems, order, callback);
                    }

                    @Override
                    public void onError(String message) {
                        // Vẫn trả về hóa đơn nhưng không có đơn hàng
                        InvoiceDetailsResult result = new InvoiceDetailsResult(invoiceWithItems, null, null);
                        callback.onSuccess(result);
                    }
                });
            }

            @Override
            public void onError(String message) {
                callback.onError("Không thể tải chi tiết hóa đơn: " + message);
            }
        });
    }

    /**
     * Bổ sung thông tin sản phẩm và biến thể cho mỗi mục hóa đơn
     */
    private void enrichInvoiceItems(InvoiceWithItems invoiceWithItems, Order order,
                                    final UseCaseCallback<InvoiceDetailsResult> callback) {
        CountDownLatch latch = new CountDownLatch(invoiceWithItems.items.size() * 2);
        AtomicInteger errorCount = new AtomicInteger(0);

        for (InvoiceItem item : invoiceWithItems.items) {
            // Lấy thông tin biến thể
            variantRepository.getVariantById(item.getProductVariantId(), new RepositoryCallback<ProductVariant>() {
                @Override
                public void onSuccess(ProductVariant variant) {
                    if (variant != null) {
                        // Đặt thông tin biến thể vào extension của InvoiceItem
                        item.setVariant(variant);

                        // Tiếp tục lấy thông tin sản phẩm
                        productRepository.getProductById(variant.getProductId(), new RepositoryCallback<Product>() {
                            @Override
                            public void onSuccess(Product product) {
                                if (product != null) {
                                    // Đặt thông tin sản phẩm vào extension của InvoiceItem
                                    item.setProduct(product);
                                }
                                latch.countDown(); // Đếm cho product
                            }

                            @Override
                            public void onError(String message) {
                                errorCount.incrementAndGet();
                                latch.countDown(); // Vẫn đếm dù có lỗi
                            }
                        });
                    } else {
                        latch.countDown(); // Đếm cho product nếu không có variant
                    }

                    latch.countDown(); // Đếm cho variant
                }

                @Override
                public void onError(String message) {
                    errorCount.incrementAndGet();
                    latch.countDown(); // Đếm cho variant
                    latch.countDown(); // Đếm cho product dù không lấy được
                }
            });
        }

        // Chờ tất cả các lệnh gọi API hoàn thành
        new Thread(() -> {
            try {
                latch.await();
                InvoiceDetailsResult result = new InvoiceDetailsResult(
                        invoiceWithItems,
                        order,
                        errorCount.get() > 0 ? "Một số thông tin chi tiết không thể tải" : null
                );
                callback.onSuccess(result);
            } catch (InterruptedException e) {
                callback.onError("Lỗi khi lấy thông tin chi tiết hóa đơn");
            }
        }).start();
    }

    /**
     * Lớp kết quả chứa đầy đủ thông tin chi tiết hóa đơn
     */
    public static class InvoiceDetailsResult {
        private final InvoiceWithItems invoiceWithItems;
        private final Order order;
        private final String warningMessage;

        public InvoiceDetailsResult(InvoiceWithItems invoiceWithItems, Order order, String warningMessage) {
            this.invoiceWithItems = invoiceWithItems;
            this.order = order;
            this.warningMessage = warningMessage;
        }

        public InvoiceWithItems getInvoiceWithItems() { return invoiceWithItems; }
        public Order getOrder() { return order; }
        public String getWarningMessage() { return warningMessage; }
    }

    public interface UseCaseCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }
}