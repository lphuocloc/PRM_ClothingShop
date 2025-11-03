package com.example.clothingshop.domain.model;

import androidx.room.Embedded;
import androidx.room.Relation;

import java.util.List;

public class InvoiceWithItems {
    @Embedded
    public Invoice invoice;

    @Relation(
            parentColumn = "Id",
            entityColumn = "InvoiceId"
    )
    public List<InvoiceItem> items;
}