package com.example.clothingshop.domain.model;

import androidx.room.Embedded;
import androidx.room.Relation;

import java.util.List;

public class OrderWithItems {
    @Embedded
    public Order order;

    @Relation(
            parentColumn = "Id",
            entityColumn = "OrderId"
    )
    public List<OrderItem> items;
}