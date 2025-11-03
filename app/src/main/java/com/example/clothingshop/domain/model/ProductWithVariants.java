package com.example.clothingshop.domain.model;

import androidx.room.Embedded;
import androidx.room.Relation;

import java.util.List;

public class ProductWithVariants {
    @Embedded
    public Product product;

    @Relation(
            parentColumn = "Id",
            entityColumn = "ProductId"
    )
    public List<ProductVariant> variants;

    @Relation(
            parentColumn = "Id",
            entityColumn = "ProductId"
    )
    public List<ProductImage> images;
}