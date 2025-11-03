package com.example.clothingshop.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.example.clothingshop.domain.model.Order;
import com.example.clothingshop.domain.model.OrderWithItems;

import java.util.List;

@Dao
public interface OrderDao {
    @Query("SELECT * FROM Orders")
    List<Order> getAllOrders();

    @Query("SELECT * FROM Orders WHERE Id = :id")
    Order getOrderById(String id);

    @Query("SELECT * FROM Orders WHERE CustomerId = :customerId")
    List<Order> getOrdersByCustomerId(String customerId);

    @Transaction
    @Query("SELECT * FROM Orders WHERE Id = :id")
    OrderWithItems getOrderWithItems(String id);

    @Insert
    void insert(Order order);

    @Update
    void update(Order order);

    @Delete
    void delete(Order order);
}