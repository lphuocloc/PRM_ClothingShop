package com.example.clothingshop.domain.usecase.order.admin;

import com.example.clothingshop.data.repository.OrderRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Order;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

public class AdminUpdateOrderStatusUseCase {
    private final OrderRepository orderRepository;

    // Định nghĩa các trạng thái hợp lệ
    private static final List<String> VALID_STATUSES = Arrays.asList(
            "Pending", "Processing", "Shipped", "Completed", "Cancelled", "Refunded", "On Hold");

    public AdminUpdateOrderStatusUseCase(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    /**
     * Cập nhật trạng thái đơn hàng (dành cho admin - không có giới hạn về luồng trạng thái)
     * @param orderId ID của đơn hàng
     * @param newStatus Trạng thái mới
     * @param callback Callback để trả về kết quả
     */
    public void execute(String orderId, String newStatus,
                        final UseCaseCallback<Void> callback) {
        if (orderId == null || orderId.isEmpty()) {
            callback.onError("ID đơn hàng không hợp lệ");
            return;
        }

        if (newStatus == null || newStatus.isEmpty() || !VALID_STATUSES.contains(newStatus)) {
            callback.onError("Trạng thái không hợp lệ. Trạng thái hợp lệ: "
                    + String.join(", ", VALID_STATUSES));
            return;
        }

        orderRepository.getOrderById(orderId, new RepositoryCallback<Order>() {
            @Override
            public void onSuccess(Order order) {
                if (order == null) {
                    callback.onError("Không tìm thấy đơn hàng");
                    return;
                }

                // Admin có thể chuyển đơn hàng sang bất kỳ trạng thái nào mà không cần kiểm tra
                order.setStatus(newStatus);
                order.setModifiedOn(new Date());

                // Nếu đơn hàng hoàn thành, có thể cập nhật trạng thái thanh toán
                if ("Completed".equals(newStatus)) {
                    order.setPaymentStatus("Paid");
                }

                // Nếu đơn hàng bị hủy hoặc hoàn tiền, cập nhật trạng thái thanh toán
                if ("Cancelled".equals(newStatus)) {
                    order.setPaymentStatus("Cancelled");
                } else if ("Refunded".equals(newStatus)) {
                    order.setPaymentStatus("Refunded");
                }

                // Lưu vào cơ sở dữ liệu
                orderRepository.updateOrder(order, new RepositoryCallback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        callback.onSuccess(null);
                    }

                    @Override
                    public void onError(String message) {
                        callback.onError("Không thể cập nhật đơn hàng: " + message);
                    }
                });
            }

            @Override
            public void onError(String message) {
                callback.onError("Không thể tìm đơn hàng: " + message);
            }
        });
    }

    public interface UseCaseCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }
}