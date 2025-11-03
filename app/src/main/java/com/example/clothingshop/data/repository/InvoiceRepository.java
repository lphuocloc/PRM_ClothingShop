package com.example.clothingshop.data.repository;

import android.content.Context;

import com.example.clothingshop.data.dao.InvoiceDao;
import com.example.clothingshop.data.dao.InvoiceItemDao;
import com.example.clothingshop.data.database.ClothingDatabase;
import com.example.clothingshop.data.database.DatabaseProvider;
import com.example.clothingshop.domain.model.Invoice;
import com.example.clothingshop.domain.model.InvoiceItem;
import com.example.clothingshop.domain.model.InvoiceWithItems;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class InvoiceRepository {
    private final InvoiceDao invoiceDao;
    private final InvoiceItemDao invoiceItemDao;
    private final Executor executor;

    public InvoiceRepository(Context context) {
        ClothingDatabase database = DatabaseProvider.getInstance(context);
        invoiceDao = database.invoiceDao();
        invoiceItemDao = database.invoiceItemDao();
        executor = Executors.newSingleThreadExecutor();
    }

    public void getAllInvoices(RepositoryCallback<List<Invoice>> callback) {
        executor.execute(() -> {
            try {
                List<Invoice> invoices = invoiceDao.getAllInvoices();
                callback.onSuccess(invoices);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void getInvoiceById(String id, RepositoryCallback<Invoice> callback) {
        executor.execute(() -> {
            try {
                Invoice invoice = invoiceDao.getInvoiceById(id);
                callback.onSuccess(invoice);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void getInvoiceByOrderId(String orderId, RepositoryCallback<Invoice> callback) {
        executor.execute(() -> {
            try {
                Invoice invoice = invoiceDao.getInvoiceByOrderId(orderId);
                callback.onSuccess(invoice);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void getInvoiceWithItems(String id, RepositoryCallback<InvoiceWithItems> callback) {
        executor.execute(() -> {
            try {
                InvoiceWithItems invoiceWithItems = invoiceDao.getInvoiceWithItems(id);
                callback.onSuccess(invoiceWithItems);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void insertInvoice(Invoice invoice, List<InvoiceItem> items, RepositoryCallback<String> callback) {
        executor.execute(() -> {
            try {
                if (invoice.getId() == null) {
                    invoice.setId(UUID.randomUUID().toString());
                }
                invoiceDao.insert(invoice);

                if (items != null && !items.isEmpty()) {
                    for (InvoiceItem item : items) {
                        if (item.getId() == null) {
                            item.setId(UUID.randomUUID().toString());
                        }
                        item.setInvoiceId(invoice.getId());
                    }
                    invoiceItemDao.insertAll(items);
                }

                callback.onSuccess(invoice.getId());
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void updateInvoice(Invoice invoice, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                invoiceDao.update(invoice);
                callback.onSuccess(null);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void deleteInvoice(Invoice invoice, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                invoiceDao.delete(invoice);
                callback.onSuccess(null);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void getInvoiceItems(String invoiceId, RepositoryCallback<List<InvoiceItem>> callback) {
        executor.execute(() -> {
            try {
                List<InvoiceItem> items = invoiceItemDao.getInvoiceItemsByInvoiceId(invoiceId);
                callback.onSuccess(items);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }
}