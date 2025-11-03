package com.example.clothingshop.domain.usecase.order.employee;

import com.example.clothingshop.data.repository.OrderRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Order;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class SearchOrdersByDateUseCase {
    private final OrderRepository orderRepository;

    public SearchOrdersByDateUseCase(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    /**
     * Tìm kiếm đơn hàng theo khoảng thời gian
     * @param startDate Ngày bắt đầu
     * @param endDate Ngày kết thúc
     * @param callback Callback để trả về kết quả
     */
    public void execute(Date startDate, Date endDate, final UseCaseCallback<List<Order>> callback) {
        if (startDate != null && endDate != null && startDate.after(endDate)) {
            callback.onError("Ngày bắt đầu không thể sau ngày kết thúc");
            return;
        }

        // Điều chỉnh endDate để bao gồm cả ngày kết thúc
        Date adjustedEndDate = null;
        if (endDate != null) {
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(endDate);
            calendar.add(Calendar.DAY_OF_MONTH, 1);
            calendar.add(Calendar.MILLISECOND, -1); // Kết thúc của ngày
            adjustedEndDate = calendar.getTime();
        }

        // Lưu lại biến cuối cùng để sử dụng trong lambda
        final Date finalEndDate = adjustedEndDate;

        orderRepository.getAllOrders(new RepositoryCallback<List<Order>>() {
            @Override
            public void onSuccess(List<Order> orders) {
                List<Order> result = new ArrayList<>();

                for (Order order : orders) {
                    Date orderDate = order.getOrderDate();
                    if (orderDate != null) {
                        boolean matchesStartDate = startDate == null || !orderDate.before(startDate);
                        boolean matchesEndDate = finalEndDate == null || !orderDate.after(finalEndDate);

                        if (matchesStartDate && matchesEndDate) {
                            result.add(order);
                        }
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
     * Tìm đơn hàng trong một ngày cụ thể
     * @param date Ngày cần tìm
     * @param callback Callback để trả về kết quả
     */
    public void executeForSingleDay(Date date, final UseCaseCallback<List<Order>> callback) {
        if (date == null) {
            callback.onError("Vui lòng chọn ngày");
            return;
        }

        // Đặt thời gian về đầu ngày
        Calendar startCal = Calendar.getInstance();
        startCal.setTime(date);
        startCal.set(Calendar.HOUR_OF_DAY, 0);
        startCal.set(Calendar.MINUTE, 0);
        startCal.set(Calendar.SECOND, 0);
        startCal.set(Calendar.MILLISECOND, 0);
        Date startDate = startCal.getTime();

        // Đặt thời gian về cuối ngày
        Calendar endCal = Calendar.getInstance();
        endCal.setTime(date);
        endCal.set(Calendar.HOUR_OF_DAY, 23);
        endCal.set(Calendar.MINUTE, 59);
        endCal.set(Calendar.SECOND, 59);
        endCal.set(Calendar.MILLISECOND, 999);
        Date endDate = endCal.getTime();

        execute(startDate, endDate, callback);
    }

    /**
     * Tìm đơn hàng trong 7 ngày gần nhất
     * @param callback Callback để trả về kết quả
     */
    public void executeForLastWeek(final UseCaseCallback<List<Order>> callback) {
        Calendar cal = Calendar.getInstance();
        Date endDate = cal.getTime();

        cal.add(Calendar.DAY_OF_MONTH, -7);
        Date startDate = cal.getTime();

        execute(startDate, endDate, callback);
    }

    /**
     * Tìm đơn hàng trong 30 ngày gần nhất
     * @param callback Callback để trả về kết quả
     */
    public void executeForLastMonth(final UseCaseCallback<List<Order>> callback) {
        Calendar cal = Calendar.getInstance();
        Date endDate = cal.getTime();

        cal.add(Calendar.DAY_OF_MONTH, -30);
        Date startDate = cal.getTime();

        execute(startDate, endDate, callback);
    }

    public interface UseCaseCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }
}