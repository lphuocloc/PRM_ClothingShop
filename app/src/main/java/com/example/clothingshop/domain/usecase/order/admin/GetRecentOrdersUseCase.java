package com.example.clothingshop.domain.usecase.order.admin;

import com.example.clothingshop.data.repository.OrderRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Order;

import java.util.List;

/**
 * Use case để lấy danh sách đơn hàng gần đây
 */
public class GetRecentOrdersUseCase {
    private final OrderRepository orderRepository;

    public GetRecentOrdersUseCase(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    /**
     * Lấy danh sách đơn hàng gần đây với số lượng giới hạn
     * @param limit Số lượng đơn hàng tối đa cần lấy
     * @param callback Callback để trả kết quả
     */
    public void execute(int limit, UseCaseCallback<List<Order>> callback) {
        orderRepository.getRecentOrders(limit, new RepositoryCallback<List<Order>>() {
            @Override
            public void onSuccess(List<Order> result) {
                callback.onSuccess(result);
            }

            @Override
            public void onError(String message) {
                callback.onError(message);
            }
        });
    }

    /**
     * Interface callback để trả kết quả
     * @param <T> Kiểu dữ liệu trả về
     */
    public interface UseCaseCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }
} 