package com.example.clothingshop.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.clothingshop.domain.model.OrderStatusHistory;

import java.util.List;

@Dao
public interface OrderStatusHistoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(OrderStatusHistory history);

    @Query("SELECT * FROM OrderStatusHistory WHERE OrderId = :orderId ORDER BY ChangedOnUtc ASC")
    List<OrderStatusHistory> getTimeline(String orderId);
} 