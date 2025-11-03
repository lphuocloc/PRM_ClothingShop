package com.example.clothingshop.domain.usecase.invoice.employee;

import com.example.clothingshop.data.repository.InvoiceRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Invoice;

public class GetInvoiceByOrderUseCase {
    private final InvoiceRepository invoiceRepository;

    public GetInvoiceByOrderUseCase(InvoiceRepository invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }

    /**
     * Lấy hóa đơn theo ID đơn hàng
     * @param orderId ID của đơn hàng
     * @param callback Callback để trả về kết quả
     */
    public void execute(String orderId, final UseCaseCallback<Invoice> callback) {
        if (orderId == null || orderId.isEmpty()) {
            callback.onError("ID đơn hàng không hợp lệ");
            return;
        }

        invoiceRepository.getInvoiceByOrderId(orderId, new RepositoryCallback<Invoice>() {
            @Override
            public void onSuccess(Invoice invoice) {
                if (invoice == null) {
                    callback.onError("Không tìm thấy hóa đơn cho đơn hàng này");
                    return;
                }
                callback.onSuccess(invoice);
            }

            @Override
            public void onError(String message) {
                callback.onError("Không thể tìm hóa đơn: " + message);
            }
        });
    }

    public interface UseCaseCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }
}