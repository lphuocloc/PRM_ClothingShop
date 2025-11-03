package com.example.clothingshop.domain.usecase.order.employee;

import com.example.clothingshop.data.repository.OrderRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Order;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

public class UpdateOrderStatusUseCase {
    private final OrderRepository orderRepository;

    // Định nghĩa các trạng thái hợp lệ và thứ tự của chúng
    private static final List<String> VALID_STATUSES = Arrays.asList(
            "Pending", "Processing", "Shipped", "Completed", "Cancelled");

    public UpdateOrderStatusUseCase(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    /**
     * Cập nhật trạng thái đơn hàng
     * @param orderId ID của đơn hàng
     * @param newStatus Trạng thái mới
     * @param callback Callback để trả về kết quả
     */
    public void execute(String orderId, String newStatus, final UseCaseCallback<Void> callback) {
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

                String currentStatus = order.getStatus();

                // Kiểm tra tính hợp lệ của chuyển trạng thái
                if (!isValidStatusTransition(currentStatus, newStatus)) {
                    callback.onError("Không thể chuyển từ trạng thái '" + currentStatus +
                            "' sang '" + newStatus + "'");
                    return;
                }

                // Cập nhật trạng thái
                order.setStatus(newStatus);
                order.setModifiedOn(new Date());

                // Nếu hoàn thành, cập nhật thêm các trạng thái liên quan
                if ("Completed".equals(newStatus)) {
                    // Có thể cập nhật thêm trạng thái thanh toán nếu có liên kết với thanh toán
                    order.setPaymentStatus("Paid");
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

    /**
     * Kiểm tra tính hợp lệ của việc chuyển trạng thái
     * @param currentStatus Trạng thái hiện tại
     * @param newStatus Trạng thái mới
     * @return true nếu chuyển trạng thái hợp lệ
     */
    private boolean isValidStatusTransition(String currentStatus, String newStatus) {
        // Đơn hàng đã hủy không thể chuyển sang trạng thái khác
        if ("Cancelled".equals(currentStatus)) {
            return false;
        }

        // Đơn hàng đã hoàn thành không thể chuyển sang trạng thái khác ngoại trừ bị hủy
        if ("Completed".equals(currentStatus) && !"Cancelled".equals(newStatus)) {
            return false;
        }

        // Đối với các trạng thái khác, chỉ được chuyển tiếp hoặc hủy
        int currentIndex = VALID_STATUSES.indexOf(currentStatus);
        int newIndex = VALID_STATUSES.indexOf(newStatus);

        // Hủy đơn luôn được phép
        if ("Cancelled".equals(newStatus)) {
            return true;
        }

        // Chỉ được chuyển tiếp một bước
        return newIndex == currentIndex + 1;
    }

    public interface UseCaseCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }
}