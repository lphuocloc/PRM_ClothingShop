package com.example.clothingshop.domain.usecase.invoice.admin;

import com.example.clothingshop.data.repository.InvoiceRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Invoice;

public class DeleteInvoiceUseCase {
    private final InvoiceRepository invoiceRepository;

    public DeleteInvoiceUseCase(InvoiceRepository invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }

    /**
     * Xóa hóa đơn khỏi hệ thống (chỉ dành cho admin)
     * @param invoiceId ID của hóa đơn cần xóa
     * @param callback Callback để trả về kết quả
     */
    public void execute(String invoiceId, final UseCaseCallback<Void> callback) {
        if (invoiceId == null || invoiceId.isEmpty()) {
            callback.onError("ID hóa đơn không hợp lệ");
            return;
        }

        invoiceRepository.getInvoiceById(invoiceId, new RepositoryCallback<Invoice>() {
            @Override
            public void onSuccess(Invoice invoice) {
                if (invoice == null) {
                    callback.onError("Không tìm thấy hóa đơn");
                    return;
                }

                // Kiểm tra trạng thái thanh toán của hóa đơn
                if ("Paid".equals(invoice.getPaymentStatus())) {
                    callback.onError("Không thể xóa hóa đơn đã thanh toán");
                    return;
                }

                // Thực hiện xóa hóa đơn
                invoiceRepository.deleteInvoice(invoice, new RepositoryCallback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        callback.onSuccess(null);
                    }

                    @Override
                    public void onError(String message) {
                        callback.onError("Không thể xóa hóa đơn: " + message);
                    }
                });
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