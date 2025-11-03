package com.example.clothingshop.domain.usecase.order.admin;

import com.example.clothingshop.data.repository.OrderRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Order;

public class DeleteOrderUseCase {
    private final OrderRepository orderRepository;

    public DeleteOrderUseCase(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    /**
     * Xóa đơn hàng khỏi hệ thống (chỉ dành cho admin)
     * @param orderId ID của đơn hàng cần xóa
     * @param callback Callback để trả về kết quả
     */
    public void execute(String orderId, final UseCaseCallback<Void> callback) {
        if (orderId == null || orderId.isEmpty()) {
            callback.onError("ID đơn hàng không hợp lệ");
            return;
        }

        orderRepository.getOrderById(orderId, new RepositoryCallback<Order>() {
            @Override
            public void onSuccess(Order order) {
                if (order == null) {
                    callback.onError("Không tìm thấy đơn hàng");
                    return;
                }

                // Kiểm tra trạng thái đơn hàng trước khi xóa
                if ("Processing".equals(order.getStatus()) ||
                        "Shipped".equals(order.getStatus())) {
                    callback.onError("Không thể xóa đơn hàng đang được xử lý hoặc đã giao");
                    return;
                }

                // Thực hiện xóa đơn hàng
                orderRepository.deleteOrder(order, new RepositoryCallback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        callback.onSuccess(null);
                    }

                    @Override
                    public void onError(String message) {
                        callback.onError("Không thể xóa đơn hàng: " + message);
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