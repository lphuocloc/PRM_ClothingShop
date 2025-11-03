package com.example.clothingshop.domain.usecase.invoice.admin;

import com.example.clothingshop.data.repository.InvoiceRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Invoice;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GetInvoiceReportUseCase {
    private final InvoiceRepository invoiceRepository;

    public GetInvoiceReportUseCase(InvoiceRepository invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }

    /**
     * Lấy báo cáo hóa đơn trong khoảng thời gian
     * @param startDate Ngày bắt đầu
     * @param endDate Ngày kết thúc
     * @param callback Callback để trả về kết quả
     */
    public void execute(Date startDate, Date endDate, final UseCaseCallback<InvoiceReport> callback) {
        if (startDate != null && endDate != null && startDate.after(endDate)) {
            callback.onError("Ngày bắt đầu không thể sau ngày kết thúc");
            return;
        }

        invoiceRepository.getAllInvoices(new RepositoryCallback<List<Invoice>>() {
            @Override
            public void onSuccess(List<Invoice> invoices) {
                // Tạo đối tượng báo cáo
                InvoiceReport report = new InvoiceReport();

                // Lọc hóa đơn trong khoảng thời gian
                for (Invoice invoice : invoices) {
                    Date invoiceDate = invoice.getInvoiceDate();
                    if (invoiceDate == null) continue;

                    boolean matchesStartDate = startDate == null || !invoiceDate.before(startDate);
                    boolean matchesEndDate = endDate == null || !invoiceDate.after(endDate);

                    if (matchesStartDate && matchesEndDate) {
                        // Thêm vào thống kê
                        report.totalInvoices++;

                        BigDecimal amount = invoice.getTotalAmount().getAmount();

                        // Chỉ tính doanh thu cho hóa đơn đã thanh toán
                        if ("Paid".equals(invoice.getPaymentStatus())) {
                            report.totalRevenue = report.totalRevenue.add(amount);
                            report.paidInvoices++;
                        } else if ("Partially Paid".equals(invoice.getPaymentStatus())) {
                            // Có thể tính một phần doanh thu nếu biết số tiền đã thanh toán
                            // Ở đây giả sử chúng ta không có thông tin về số tiền đã thanh toán một phần
                            report.partiallyPaidInvoices++;
                        } else if ("Unpaid".equals(invoice.getPaymentStatus())) {
                            report.unpaidInvoices++;
                            report.unpaidAmount = report.unpaidAmount.add(amount);
                        }

                        // Thống kê theo trạng thái thanh toán
                        String paymentStatus = invoice.getPaymentStatus();
                        Integer statusCount = report.invoicesByPaymentStatus.getOrDefault(paymentStatus, 0);
                        report.invoicesByPaymentStatus.put(paymentStatus, statusCount + 1);

                        // Thống kê doanh thu theo ngày
                        Calendar cal = Calendar.getInstance();
                        cal.setTime(invoiceDate);
                        int year = cal.get(Calendar.YEAR);
                        int month = cal.get(Calendar.MONTH);
                        int day = cal.get(Calendar.DAY_OF_MONTH);

                        String dateKey = year + "-" + (month + 1) + "-" + day;

                        // Chỉ tính doanh thu cho hóa đơn đã thanh toán
                        if ("Paid".equals(invoice.getPaymentStatus())) {
                            BigDecimal dailyRevenue = report.revenueByDay.getOrDefault(dateKey, BigDecimal.ZERO);
                            report.revenueByDay.put(dateKey, dailyRevenue.add(amount));
                        }

                        // Thống kê số lượng hóa đơn theo ngày
                        Integer dailyCount = report.invoicesByDay.getOrDefault(dateKey, 0);
                        report.invoicesByDay.put(dateKey, dailyCount + 1);
                    }
                }

                // Tính trung bình giá trị hóa đơn đã thanh toán
                if (report.paidInvoices > 0) {
                    report.averageInvoiceValue = report.totalRevenue.divide(
                            new BigDecimal(report.paidInvoices),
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
    public void executeForCurrentMonth(final UseCaseCallback<InvoiceReport> callback) {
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
    public void executeForLastWeek(final UseCaseCallback<InvoiceReport> callback) {
        Calendar cal = Calendar.getInstance();
        Date endDate = cal.getTime();

        cal.add(Calendar.DAY_OF_MONTH, -7);
        Date startDate = cal.getTime();

        execute(startDate, endDate, callback);
    }

    /**
     * Lấy báo cáo quý hiện tại
     * @param callback Callback để trả về kết quả
     */
    public void executeForCurrentQuarter(final UseCaseCallback<InvoiceReport> callback) {
        Calendar cal = Calendar.getInstance();
        Date endDate = cal.getTime();

        // Xác định tháng đầu tiên của quý hiện tại
        int currentMonth = cal.get(Calendar.MONTH);
        int quarterStartMonth = currentMonth - (currentMonth % 3);

        cal.set(Calendar.MONTH, quarterStartMonth);
        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date startDate = cal.getTime();

        execute(startDate, endDate, callback);
    }

    public static class InvoiceReport {
        private int totalInvoices = 0;
        private int paidInvoices = 0;
        private int partiallyPaidInvoices = 0;
        private int unpaidInvoices = 0;
        private BigDecimal totalRevenue = BigDecimal.ZERO;
        private BigDecimal unpaidAmount = BigDecimal.ZERO;
        private BigDecimal averageInvoiceValue = BigDecimal.ZERO;
        private Map<String, Integer> invoicesByPaymentStatus = new HashMap<>();
        private Map<String, Integer> invoicesByDay = new HashMap<>();
        private Map<String, BigDecimal> revenueByDay = new HashMap<>();

        // Getters
        public int getTotalInvoices() { return totalInvoices; }
        public int getPaidInvoices() { return paidInvoices; }
        public int getPartiallyPaidInvoices() { return partiallyPaidInvoices; }
        public int getUnpaidInvoices() { return unpaidInvoices; }
        public BigDecimal getTotalRevenue() { return totalRevenue; }
        public BigDecimal getUnpaidAmount() { return unpaidAmount; }
        public BigDecimal getAverageInvoiceValue() { return averageInvoiceValue; }
        public Map<String, Integer> getInvoicesByPaymentStatus() { return invoicesByPaymentStatus; }
        public Map<String, Integer> getInvoicesByDay() { return invoicesByDay; }
        public Map<String, BigDecimal> getRevenueByDay() { return revenueByDay; }

        /**
         * Tỷ lệ thanh toán (số hóa đơn đã thanh toán / tổng số hóa đơn)
         * @return Tỷ lệ thanh toán dưới dạng phần trăm
         */
        public double getPaymentRate() {
            if (totalInvoices == 0) return 0;
            return (double) paidInvoices / totalInvoices * 100;
        }

        /**
         * Số tiền còn phải thu
         * @return Tổng số tiền chưa thanh toán
         */
        public BigDecimal getAmountReceivable() {
            return unpaidAmount;
        }
    }

    public interface UseCaseCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }
}