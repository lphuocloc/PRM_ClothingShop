package com.example.clothingshop.domain.usecase.order.customer;

import com.example.clothingshop.data.repository.OrderRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Order;

import java.util.List;

public class GetCustomerOrdersUseCase {
    private final OrderRepository orderRepository;

    public GetCustomerOrdersUseCase(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    /**
     * Lấy danh sách đơn hàng của khách hàng
     * @param customerId ID của khách hàng
     * @param callback Callback để trả về kết quả
     */
    public void execute(String customerId, final UseCaseCallback<List<Order>> callback) {
        if (customerId == null || customerId.isEmpty()) {
            callback.onError("ID khách hàng không hợp lệ");
            return;
        }

        orderRepository.getOrdersByCustomerId(customerId, new RepositoryCallback<List<Order>>() {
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
     * Lọc đơn hàng theo trạng thái
     * @param customerId ID của khách hàng
     * @param status Trạng thái đơn hàng cần lọc (ví dụ: "Pending", "Processing", "Shipped", "Completed")
     * @param callback Callback để trả về kết quả
     */
    public void executeWithFilter(String customerId, String status, final UseCaseCallback<List<Order>> callback) {
        if (customerId == null || customerId.isEmpty()) {
            callback.onError("ID khách hàng không hợp lệ");
            return;
        }

        orderRepository.getOrdersByCustomerId(customerId, new RepositoryCallback<List<Order>>() {
            @Override
            public void onSuccess(List<Order> orders) {
                // Lọc theo trạng thái nếu có yêu cầu
                List<Order> filteredOrders;
                if (status != null && !status.isEmpty()) {
                    filteredOrders = new java.util.ArrayList<>();
                    for (Order order : orders) {
                        if (status.equals(order.getStatus())) {
                            filteredOrders.add(order);
                        }
                    }
                } else {
                    filteredOrders = orders;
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
     * Lấy đơn hàng theo khoảng thời gian
     * @param customerId ID của khách hàng
     * @param startDate Ngày bắt đầu
     * @param endDate Ngày kết thúc
     * @param callback Callback để trả về kết quả
     */
    public void executeWithDateRange(String customerId, java.util.Date startDate, java.util.Date endDate,
                                     final UseCaseCallback<List<Order>> callback) {
        if (customerId == null || customerId.isEmpty()) {
            callback.onError("ID khách hàng không hợp lệ");
            return;
        }

        orderRepository.getOrdersByCustomerId(customerId, new RepositoryCallback<List<Order>>() {
            @Override
            public void onSuccess(List<Order> orders) {
                // Lọc theo khoảng thời gian
                List<Order> filteredOrders = new java.util.ArrayList<>();
                for (Order order : orders) {
                    if (order.getOrderDate() != null) {
                        if ((startDate == null || !order.getOrderDate().before(startDate)) &&
                                (endDate == null || !order.getOrderDate().after(endDate))) {
                            filteredOrders.add(order);
                        }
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

    public interface UseCaseCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }
}