package com.example.clothingshop.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.clothingshop.domain.model.InvoiceItem;

import java.util.List;

@Dao
public interface InvoiceItemDao {
    @Query("SELECT * FROM InvoiceItems")
    List<InvoiceItem> getAllInvoiceItems();

    @Query("SELECT * FROM InvoiceItems WHERE Id = :id")
    InvoiceItem getInvoiceItemById(String id);

    @Query("SELECT * FROM InvoiceItems WHERE InvoiceId = :invoiceId")
    List<InvoiceItem> getInvoiceItemsByInvoiceId(String invoiceId);

    @Insert
    void insert(InvoiceItem invoiceItem);

    @Insert
    void insertAll(List<InvoiceItem> invoiceItems);

    @Update
    void update(InvoiceItem invoiceItem);

    @Delete
    void delete(InvoiceItem invoiceItem);
}