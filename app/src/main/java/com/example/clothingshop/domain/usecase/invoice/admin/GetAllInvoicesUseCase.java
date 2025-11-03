package com.example.clothingshop.domain.usecase.invoice.admin;

import com.example.clothingshop.data.repository.InvoiceRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Invoice;

import java.util.Date;
import java.util.List;

public class GetAllInvoicesUseCase {
    private final InvoiceRepository invoiceRepository;

    public GetAllInvoicesUseCase(InvoiceRepository invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }

    /**
     * Lấy tất cả hóa đơn trong hệ thống
     * @param callback Callback để trả về kết quả
     */
    public void execute(final UseCaseCallback<List<Invoice>> callback) {
        invoiceRepository.getAllInvoices(new RepositoryCallback<List<Invoice>>() {
            @Override
            public void onSuccess(List<Invoice> invoices) {
                // Sắp xếp hóa đơn theo thứ tự thời gian mới nhất đến cũ nhất
                invoices.sort((i1, i2) -> i2.getInvoiceDate().compareTo(i1.getInvoiceDate()));
                callback.onSuccess(invoices);
            }

            @Override
            public void onError(String message) {
                callback.onError("Không thể tải danh sách hóa đơn: " + message);
            }
        });
    }

    /**
     * Lấy hóa đơn theo trạng thái thanh toán
     * @param paymentStatus Trạng thái thanh toán (Paid, Unpaid, Partially Paid, Refunded, Cancelled)
     * @param callback Callback để trả về kết quả
     */
    public void executeWithPaymentStatus(String paymentStatus, final UseCaseCallback<List<Invoice>> callback) {
        invoiceRepository.getAllInvoices(new RepositoryCallback<List<Invoice>>() {
            @Override
            public void onSuccess(List<Invoice> invoices) {
                // Lọc theo trạng thái thanh toán
                List<Invoice> filteredInvoices = new java.util.ArrayList<>();
                for (Invoice invoice : invoices) {
                    if (paymentStatus.equals(invoice.getPaymentStatus())) {
                        filteredInvoices.add(invoice);
                    }
                }

                // Sắp xếp hóa đơn theo thứ tự thời gian mới nhất đến cũ nhất
                filteredInvoices.sort((i1, i2) -> i2.getInvoiceDate().compareTo(i1.getInvoiceDate()));
                callback.onSuccess(filteredInvoices);
            }

            @Override
            public void onError(String message) {
                callback.onError("Không thể tải danh sách hóa đơn: " + message);
            }
        });
    }

    /**
     * Lấy hóa đơn trong khoảng thời gian
     * @param startDate Ngày bắt đầu
     * @param endDate Ngày kết thúc
     * @param callback Callback để trả về kết quả
     */
    public void executeWithDateRange(Date startDate, Date endDate, final UseCaseCallback<List<Invoice>> callback) {
        if (startDate != null && endDate != null && startDate.after(endDate)) {
            callback.onError("Ngày bắt đầu không thể sau ngày kết thúc");
            return;
        }

        invoiceRepository.getAllInvoices(new RepositoryCallback<List<Invoice>>() {
            @Override
            public void onSuccess(List<Invoice> invoices) {
                // Lọc theo khoảng thời gian
                List<Invoice> filteredInvoices = new java.util.ArrayList<>();
                for (Invoice invoice : invoices) {
                    Date invoiceDate = invoice.getInvoiceDate();
                    if (invoiceDate != null) {
                        if ((startDate == null || !invoiceDate.before(startDate)) &&
                                (endDate == null || !invoiceDate.after(endDate))) {
                            filteredInvoices.add(invoice);
                        }
                    }
                }

                // Sắp xếp hóa đơn theo thứ tự thời gian mới nhất đến cũ nhất
                filteredInvoices.sort((i1, i2) -> i2.getInvoiceDate().compareTo(i1.getInvoiceDate()));
                callback.onSuccess(filteredInvoices);
            }

            @Override
            public void onError(String message) {
                callback.onError("Không thể tải danh sách hóa đơn: " + message);
            }
        });
    }

    /**
     * Phân trang kết quả
     * @param page Số trang
     * @param size Kích thước trang
     * @param callback Callback để trả về kết quả
     */
    public void executeWithPagination(int page, int size, final UseCaseCallback<List<Invoice>> callback) {
        invoiceRepository.getAllInvoices(new RepositoryCallback<List<Invoice>>() {
            @Override
            public void onSuccess(List<Invoice> invoices) {
                // Sắp xếp hóa đơn theo thứ tự thời gian mới nhất đến cũ nhất
                invoices.sort((i1, i2) -> i2.getInvoiceDate().compareTo(i1.getInvoiceDate()));

                // Thực hiện phân trang
                int start = page * size;
                if (start >= invoices.size()) {
                    callback.onSuccess(new java.util.ArrayList<>());
                    return;
                }

                int end = Math.min(start + size, invoices.size());
                List<Invoice> pageInvoices = invoices.subList(start, end);

                callback.onSuccess(pageInvoices);
            }

            @Override
            public void onError(String message) {
                callback.onError("Không thể tải danh sách hóa đơn: " + message);
            }
        });
    }

    public interface UseCaseCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }
}