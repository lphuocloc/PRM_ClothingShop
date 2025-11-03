package com.example.clothingshop.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.example.clothingshop.domain.model.Invoice;
import com.example.clothingshop.domain.model.InvoiceWithItems;

import java.util.List;

@Dao
public interface InvoiceDao {
    @Query("SELECT * FROM Invoices")
    List<Invoice> getAllInvoices();

    @Query("SELECT * FROM Invoices WHERE Id = :id")
    Invoice getInvoiceById(String id);

    @Query("SELECT * FROM Invoices WHERE OrderId = :orderId")
    Invoice getInvoiceByOrderId(String orderId);

    @Transaction
    @Query("SELECT * FROM Invoices WHERE Id = :id")
    InvoiceWithItems getInvoiceWithItems(String id);

    @Insert
    void insert(Invoice invoice);

    @Update
    void update(Invoice invoice);

    @Delete
    void delete(Invoice invoice);
}