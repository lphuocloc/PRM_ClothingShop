package com.example.clothingshop.domain.usecase.chat;

import com.example.clothingshop.data.repository.OrderRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Order;

public class TrackOrderUseCase {
    private final OrderRepository orderRepository;

    public TrackOrderUseCase(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public void execute(String orderId, UseCaseCallback<String> callback) {
        orderRepository.getOrderTimeline(orderId, new com.example.clothingshop.data.repository.RepositoryCallback<java.util.List<String>>() {
            @Override
            public void onSuccess(java.util.List<String> timeline) {
                if (timeline == null || timeline.isEmpty()) {
                    callback.onError("Không tìm thấy trạng thái đơn hàng");
                } else {
                    String latest = timeline.get(timeline.size() - 1);
                    callback.onSuccess("Đơn " + orderId + " đang ở trạng thái: " + latest);
                }
            }

            @Override
            public void onError(String message) {
                callback.onError(message);
            }
        });
    }

    public interface UseCaseCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }
} 