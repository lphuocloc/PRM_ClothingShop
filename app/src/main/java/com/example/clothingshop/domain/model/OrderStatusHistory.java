package com.example.clothingshop.domain.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.util.Date;
import java.util.UUID;

/**
 * Lưu lịch sử thay đổi trạng thái của đơn hàng (timeline).
 */
@Entity(tableName = "OrderStatusHistory",
        foreignKeys = @ForeignKey(entity = Order.class,
                parentColumns = "Id",
                childColumns = "OrderId",
                onDelete = ForeignKey.CASCADE),
        indices = {@Index("OrderId")})
public class OrderStatusHistory {
    @PrimaryKey
    @androidx.annotation.NonNull
    @ColumnInfo(name = "Id")
    public String id = "osh_" + UUID.randomUUID().toString();

    @ColumnInfo(name = "OrderId")
    public String orderId;

    @ColumnInfo(name = "Status")
    public String status;

    @ColumnInfo(name = "ChangedOnUtc")
    public Date changedOn;

    public OrderStatusHistory(String orderId, String status, Date changedOn) {
        this.orderId = orderId;
        this.status = status;
        this.changedOn = changedOn;
    }

    public OrderStatusHistory() {}

    @androidx.annotation.NonNull
    public String getId() { return id; }
    public void setId(@androidx.annotation.NonNull String id) { this.id = id; }
} 