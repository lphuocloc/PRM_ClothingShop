package com.example.clothingshop.domain.usecase.order.employee;

import com.example.clothingshop.data.repository.OrderRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Order;

import java.util.List;

public class GetAllOrdersUseCase {
    private final OrderRepository orderRepository;

    public GetAllOrdersUseCase(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    /**
     * Lấy tất cả đơn hàng trong hệ thống
     * @param callback Callback để trả về kết quả
     */
    public void execute(final UseCaseCallback<List<Order>> callback) {
        orderRepository.getAllOrders(new RepositoryCallback<List<Order>>() {
            @Override
            public void onSuccess(List<Order> orders) {
                // Sắp xếp đơn hàng theo thứ tự thời gian mới nhất đến cũ nhất
                orders.sort((o1, o2) -> o2.getOrderDate().compareTo(o1.getOrderDate()));
                callback.onSuccess(orders);
            }

            @Override
            public void onError(String message) {
                callback.onError("Không thể tải danh sách đơn hàng: " + message);
            }
        });
    }

    /**
     * Lấy đơn hàng theo trạng thái
     * @param status Trạng thái đơn hàng (Pending, Processing, Shipped, Completed)
     * @param callback Callback để trả về kết quả
     */
    public void executeWithStatus(String status, final UseCaseCallback<List<Order>> callback) {
        orderRepository.getAllOrders(new RepositoryCallback<List<Order>>() {
            @Override
            public void onSuccess(List<Order> orders) {
                // Lọc theo trạng thái
                List<Order> filteredOrders = new java.util.ArrayList<>();
                for (Order order : orders) {
                    if (status.equals(order.getStatus())) {
                        filteredOrders.add(order);
                    }
                }

                // Sắp xếp đơn hàng theo thứ tự thời gian mới nhất đến cũ nhất
                filteredOrders.sort((o1, o2) -> o2.getOrderDate().compareTo(o1.getOrderDate()));
                callback.onSuccess(filteredOrders);
            }

            @Override
            public void onError(String message) {
                callback.onError("Không thể tải danh sách đơn hàng: " + message);
            }
        });
    }

    /**
     * Phân trang kết quả
     * @param page Số trang
     * @param size Kích thước trang
     * @param callback Callback để trả về kết quả
     */
    public void executeWithPagination(int page, int size, final UseCaseCallback<List<Order>> callback) {
        orderRepository.getAllOrders(new RepositoryCallback<List<Order>>() {
            @Override
            public void onSuccess(List<Order> orders) {
                // Sắp xếp đơn hàng theo thứ tự thời gian mới nhất đến cũ nhất
                orders.sort((o1, o2) -> o2.getOrderDate().compareTo(o1.getOrderDate()));

                // Thực hiện phân trang
                int start = page * size;
                if (start >= orders.size()) {
                    callback.onSuccess(new java.util.ArrayList<>());
                    return;
                }

                int end = Math.min(start + size, orders.size());
                List<Order> pageOrders = orders.subList(start, end);

                callback.onSuccess(pageOrders);
            }

            @Override
            public void onError(String message) {
                callback.onError("Không thể tải danh sách đơn hàng: " + message);
            }
        });
    }

    public interface UseCaseCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }
}