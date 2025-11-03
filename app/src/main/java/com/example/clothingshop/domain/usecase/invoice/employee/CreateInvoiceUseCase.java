package com.example.clothingshop.domain.usecase.invoice.employee;

import com.example.clothingshop.data.repository.InvoiceRepository;
import com.example.clothingshop.data.repository.OrderRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Invoice;
import com.example.clothingshop.domain.model.InvoiceItem;
import com.example.clothingshop.domain.model.Order;
import com.example.clothingshop.domain.model.OrderItem;
import com.example.clothingshop.domain.model.OrderWithItems;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class CreateInvoiceUseCase {
    private final OrderRepository orderRepository;
    private final InvoiceRepository invoiceRepository;

    public CreateInvoiceUseCase(OrderRepository orderRepository, InvoiceRepository invoiceRepository) {
        this.orderRepository = orderRepository;
        this.invoiceRepository = invoiceRepository;
    }

    /**
     * Tạo hóa đơn cho đơn hàng
     * @param orderId ID của đơn hàng cần tạo hóa đơn
     * @param callback Callback để trả về kết quả
     */
    public void execute(String orderId, final UseCaseCallback<String> callback) {
        if (orderId == null || orderId.isEmpty()) {
            callback.onError("ID đơn hàng không hợp lệ");
            return;
        }

        // Kiểm tra xem đơn hàng đã có hóa đơn chưa
        invoiceRepository.getInvoiceByOrderId(orderId, new RepositoryCallback<Invoice>() {
            @Override
            public void onSuccess(Invoice existingInvoice) {
                if (existingInvoice != null) {
                    callback.onError("Đơn hàng này đã có hóa đơn");
                    return;
                }

                // Lấy thông tin đơn hàng và các mục đơn hàng
                orderRepository.getOrderWithItems(orderId, new RepositoryCallback<OrderWithItems>() {
                    @Override
                    public void onSuccess(OrderWithItems orderWithItems) {
                        if (orderWithItems == null || orderWithItems.order == null) {
                            callback.onError("Không tìm thấy đơn hàng");
                            return;
                        }

                        Order order = orderWithItems.order;

                        // Kiểm tra trạng thái đơn hàng
                        if (!isValidOrderStatusForInvoice(order.getStatus())) {
                            callback.onError("Không thể tạo hóa đơn cho đơn hàng có trạng thái " + order.getStatus());
                            return;
                        }

                        // Tạo hóa đơn mới
                        Invoice invoice = new Invoice();
                        invoice.setInvoiceNumber(generateInvoiceNumber(order.getId()));
                        invoice.setPaymentStatus(order.getPaymentStatus());
                        invoice.setPaymentDate(order.getPaymentStatus().equals("Paid") ? new Date() : null);
                        invoice.setInvoiceDate(new Date());
                        invoice.setTotalAmount(order.getTotalAmount());
                        invoice.setOrderId(order.getId());
                        invoice.setCreatedOn(new Date());

                        // Tạo các mục hóa đơn từ các mục đơn hàng
                        List<InvoiceItem> invoiceItems = new ArrayList<>();
                        for (OrderItem orderItem : orderWithItems.items) {
                            InvoiceItem invoiceItem = new InvoiceItem();
                            invoiceItem.setQuantity(orderItem.getQuantity());
                            invoiceItem.setUnitPrice(orderItem.getUnitPrice());
                            invoiceItem.setTotalPrice(orderItem.getTotalPrice());
                            invoiceItem.setProductVariantId(orderItem.getProductVariantId());
                            invoiceItem.setCreatedOn(new Date());
                            invoiceItems.add(invoiceItem);
                        }

                        // Lưu hóa đơn và các mục hóa đơn
                        invoiceRepository.insertInvoice(invoice, invoiceItems, new RepositoryCallback<String>() {
                            @Override
                            public void onSuccess(String invoiceId) {
                                callback.onSuccess(invoiceId);
                            }

                            @Override
                            public void onError(String message) {
                                callback.onError("Không thể tạo hóa đơn: " + message);
                            }
                        });
                    }

                    @Override
                    public void onError(String message) {
                        callback.onError("Không thể tìm đơn hàng: " + message);
                    }
                });
            }

            @Override
            public void onError(String message) {
                callback.onError("Lỗi khi kiểm tra hóa đơn hiện có: " + message);
            }
        });
    }

    /**
     * Kiểm tra xem có thể tạo hóa đơn cho đơn hàng với trạng thái hiện tại không
     * @param orderStatus Trạng thái đơn hàng
     * @return true nếu có thể tạo hóa đơn
     */
    private boolean isValidOrderStatusForInvoice(String orderStatus) {
        // Có thể tạo hóa đơn cho đơn hàng đã xử lý, đã giao hoặc đã hoàn thành
        return "Processing".equals(orderStatus) ||
                "Shipped".equals(orderStatus) ||
                "Completed".equals(orderStatus);
    }

    /**
     * Tạo mã hóa đơn mới dựa trên ID đơn hàng và thời gian hiện tại
     * @param orderId ID đơn hàng
     * @return Mã hóa đơn mới
     */
    private String generateInvoiceNumber(String orderId) {
        String timestamp = String.valueOf(new Date().getTime());
        String orderSuffix = orderId.substring(Math.max(0, orderId.length() - 6));
        return "INV" + timestamp.substring(timestamp.length() - 6) + orderSuffix;
    }

    public interface UseCaseCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }
}