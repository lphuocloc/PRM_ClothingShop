package com.example.clothingshop.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.clothingshop.domain.model.OrderItem;

import java.util.List;

@Dao
public interface OrderItemDao {
    @Query("SELECT * FROM OrderItems")
    List<OrderItem> getAllOrderItems();

    @Query("SELECT * FROM OrderItems WHERE Id = :id")
    OrderItem getOrderItemById(String id);

    @Query("SELECT * FROM OrderItems WHERE OrderId = :orderId")
    List<OrderItem> getOrderItemsByOrderId(String orderId);

    @Insert
    void insert(OrderItem orderItem);

    @Insert
    void insertAll(List<OrderItem> orderItems);

    @Update
    void update(OrderItem orderItem);

    @Delete
    void delete(OrderItem orderItem);
}