package com.example.clothingshop.domain.usecase.order.employee;

import com.example.clothingshop.data.repository.OrderRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Order;

import java.util.ArrayList;
import java.util.List;

public class SearchOrdersByPhoneUseCase {
    private final OrderRepository orderRepository;

    public SearchOrdersByPhoneUseCase(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    /**
     * Tìm kiếm đơn hàng theo số điện thoại
     * @param phone Số điện thoại cần tìm
     * @param callback Callback để trả về kết quả
     */
    public void execute(String phone, final UseCaseCallback<List<Order>> callback) {
        if (phone == null || phone.isEmpty()) {
            callback.onError("Vui lòng nhập số điện thoại");
            return;
        }

        // Chuẩn hóa số điện thoại (loại bỏ khoảng trắng, gạch ngang, v.v.)
        String normalizedPhone = normalizePhone(phone);

        orderRepository.getAllOrders(new RepositoryCallback<List<Order>>() {
            @Override
            public void onSuccess(List<Order> orders) {
                List<Order> result = new ArrayList<>();

                for (Order order : orders) {
                    // Tìm kiếm theo số điện thoại người nhận
                    String recipientPhone = normalizePhone(order.getRecipientPhone());
                    if (recipientPhone.contains(normalizedPhone)) {
                        result.add(order);
                    }
                }

                // Sắp xếp kết quả theo thứ tự thời gian mới nhất
                result.sort((o1, o2) -> o2.getOrderDate().compareTo(o1.getOrderDate()));

                callback.onSuccess(result);
            }

            @Override
            public void onError(String message) {
                callback.onError("Không thể tìm kiếm đơn hàng: " + message);
            }
        });
    }

    /**
     * Chuẩn hóa số điện thoại (loại bỏ các ký tự không phải số)
     * @param phone Số điện thoại cần chuẩn hóa
     * @return Số điện thoại đã chuẩn hóa
     */
    private String normalizePhone(String phone) {
        if (phone == null) {
            return "";
        }
        return phone.replaceAll("[^0-9]", "");
    }

    public interface UseCaseCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }
}