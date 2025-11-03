package com.example.clothingshop.domain.usecase.order.admin;

import com.example.clothingshop.data.repository.OrderRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Order;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GetOrderReportUseCase {
    private final OrderRepository orderRepository;

    public GetOrderReportUseCase(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    /**
     * Lấy báo cáo đơn hàng trong khoảng thời gian
     * @param startDate Ngày bắt đầu
     * @param endDate Ngày kết thúc
     * @param callback Callback để trả về kết quả
     */
    public void execute(Date startDate, Date endDate, final UseCaseCallback<OrderReport> callback) {
        if (startDate != null && endDate != null && startDate.after(endDate)) {
            callback.onError("Ngày bắt đầu không thể sau ngày kết thúc");
            return;
        }

        orderRepository.getAllOrders(new RepositoryCallback<List<Order>>() {
            @Override
            public void onSuccess(List<Order> orders) {
                // Tạo đối tượng báo cáo
                OrderReport report = new OrderReport();

                // Lọc đơn hàng trong khoảng thời gian
                for (Order order : orders) {
                    Date orderDate = order.getOrderDate();
                    if (orderDate == null) continue;

                    boolean matchesStartDate = startDate == null || !orderDate.before(startDate);
                    boolean matchesEndDate = endDate == null || !orderDate.after(endDate);

                    if (matchesStartDate && matchesEndDate) {
                        // Thêm vào thống kê
                        report.totalOrders++;

                        BigDecimal amount = order.getTotalAmount().getAmount();
                        report.totalRevenue = report.totalRevenue.add(amount);

                        // Thống kê theo trạng thái
                        String status = order.getStatus();
                        Integer statusCount = report.ordersByStatus.getOrDefault(status, 0);
                        report.ordersByStatus.put(status, statusCount + 1);

                        // Thống kê theo phương thức thanh toán
                        String paymentMethod = order.getPaymentMethod();
                        Integer paymentCount = report.ordersByPaymentMethod.getOrDefault(paymentMethod, 0);
                        report.ordersByPaymentMethod.put(paymentMethod, paymentCount + 1);

                        // Thống kê doanh thu theo ngày
                        Calendar cal = Calendar.getInstance();
                        cal.setTime(orderDate);
                        int year = cal.get(Calendar.YEAR);
                        int month = cal.get(Calendar.MONTH);
                        int day = cal.get(Calendar.DAY_OF_MONTH);

                        String dateKey = year + "-" + (month + 1) + "-" + day;
                        BigDecimal dailyRevenue = report.revenueByDay.getOrDefault(dateKey, BigDecimal.ZERO);
                        report.revenueByDay.put(dateKey, dailyRevenue.add(amount));
                    }
                }

                // Tính trung bình giá trị đơn hàng
                if (report.totalOrders > 0) {
                    report.averageOrderValue = report.totalRevenue.divide(
                            new BigDecimal(report.totalOrders),
                            2, BigDecimal.ROUND_HALF_UP
                    );
                }

                callback.onSuccess(report);
            }

            @Override
            public void onError(String message) {
                callback.onError("Không thể tạo báo cáo: " + message);
            }
        });
    }

    /**
     * Lấy báo cáo tháng hiện tại
     * @param callback Callback để trả về kết quả
     */
    public void executeForCurrentMonth(final UseCaseCallback<OrderReport> callback) {
        Calendar cal = Calendar.getInstance();
        Date endDate = cal.getTime();

        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date startDate = cal.getTime();

        execute(startDate, endDate, callback);
    }

    /**
     * Lấy báo cáo 7 ngày gần nhất
     * @param callback Callback để trả về kết quả
     */
    public void executeForLastWeek(final UseCaseCallback<OrderReport> callback) {
        Calendar cal = Calendar.getInstance();
        Date endDate = cal.getTime();

        cal.add(Calendar.DAY_OF_MONTH, -7);
        Date startDate = cal.getTime();

        execute(startDate, endDate, callback);
    }

    public static class OrderReport {
        private int totalOrders = 0;
        private BigDecimal totalRevenue = BigDecimal.ZERO;
        private BigDecimal averageOrderValue = BigDecimal.ZERO;
        private Map<String, Integer> ordersByStatus = new HashMap<>();
        private Map<String, Integer> ordersByPaymentMethod = new HashMap<>();
        private Map<String, BigDecimal> revenueByDay = new HashMap<>();

        // Getters
        public int getTotalOrders() { return totalOrders; }
        public BigDecimal getTotalRevenue() { return totalRevenue; }
        public BigDecimal getAverageOrderValue() { return averageOrderValue; }
        public Map<String, Integer> getOrdersByStatus() { return ordersByStatus; }
        public Map<String, Integer> getOrdersByPaymentMethod() { return ordersByPaymentMethod; }
        public Map<String, BigDecimal> getRevenueByDay() { return revenueByDay; }
    }

    public interface UseCaseCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }
}