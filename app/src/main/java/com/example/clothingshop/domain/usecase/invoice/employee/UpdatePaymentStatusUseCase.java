package com.example.clothingshop.domain.usecase.invoice.employee;

import com.example.clothingshop.data.repository.InvoiceRepository;
import com.example.clothingshop.data.repository.OrderRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Invoice;
import com.example.clothingshop.domain.model.Order;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

public class UpdatePaymentStatusUseCase {
    private final InvoiceRepository invoiceRepository;
    private final OrderRepository orderRepository;

    // Định nghĩa các trạng thái thanh toán hợp lệ
    private static final List<String> VALID_PAYMENT_STATUSES = Arrays.asList(
            "Unpaid", "Paid", "Partially Paid", "Refunded", "Cancelled");

    public UpdatePaymentStatusUseCase(InvoiceRepository invoiceRepository, OrderRepository orderRepository) {
        this.invoiceRepository = invoiceRepository;
        this.orderRepository = orderRepository;
    }

    /**
     * Cập nhật trạng thái thanh toán của hóa đơn
     * @param invoiceId ID của hóa đơn
     * @param newPaymentStatus Trạng thái thanh toán mới
     * @param paymentDate Ngày thanh toán (có thể null nếu trạng thái là Unpaid)
     * @param callback Callback để trả về kết quả
     */
    public void execute(String invoiceId, String newPaymentStatus, Date paymentDate, final UseCaseCallback<Void> callback) {
        if (invoiceId == null || invoiceId.isEmpty()) {
            callback.onError("ID hóa đơn không hợp lệ");
            return;
        }

        if (newPaymentStatus == null || newPaymentStatus.isEmpty() ||
                !VALID_PAYMENT_STATUSES.contains(newPaymentStatus)) {
            callback.onError("Trạng thái thanh toán không hợp lệ. Trạng thái hợp lệ: "
                    + String.join(", ", VALID_PAYMENT_STATUSES));
            return;
        }

        // Kiểm tra ngày thanh toán
        if ("Paid".equals(newPaymentStatus) && paymentDate == null) {
            paymentDate = new Date(); // Sử dụng thời gian hiện tại nếu không cung cấp
        }

        final Date finalPaymentDate = paymentDate;

        invoiceRepository.getInvoiceById(invoiceId, new RepositoryCallback<Invoice>() {
            @Override
            public void onSuccess(Invoice invoice) {
                if (invoice == null) {
                    callback.onError("Không tìm thấy hóa đơn");
                    return;
                }

                // Cập nhật trạng thái thanh toán hóa đơn
                invoice.setPaymentStatus(newPaymentStatus);
                invoice.setPaymentDate(finalPaymentDate);

                invoiceRepository.updateInvoice(invoice, new RepositoryCallback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        // Cập nhật trạng thái thanh toán đơn hàng tương ứng
                        orderRepository.getOrderById(invoice.getOrderId(), new RepositoryCallback<Order>() {
                            @Override
                            public void onSuccess(Order order) {
                                if (order != null) {
                                    order.setPaymentStatus(newPaymentStatus);
                                    order.setModifiedOn(new Date());

                                    orderRepository.updateOrder(order, new RepositoryCallback<Void>() {
                                        @Override
                                        public void onSuccess(Void result) {
                                            callback.onSuccess(null);
                                        }

                                        @Override
                                        public void onError(String message) {
                                            // Vẫn thành công dù không cập nhật được đơn hàng
                                            callback.onSuccess(null);
                                        }
                                    });
                                } else {
                                    callback.onSuccess(null);
                                }
                            }

                            @Override
                            public void onError(String message) {
                                // Vẫn thành công dù không cập nhật được đơn hàng
                                callback.onSuccess(null);
                            }
                        });
                    }

                    @Override
                    public void onError(String message) {
                        callback.onError("Không thể cập nhật hóa đơn: " + message);
                    }
                });
            }

            @Override
            public void onError(String message) {
                callback.onError("Không thể tìm hóa đơn: " + message);
            }
        });
    }

    public interface UseCaseCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }
}