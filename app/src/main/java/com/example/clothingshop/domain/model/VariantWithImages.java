package com.example.clothingshop.domain.model;

import androidx.room.Embedded;
import androidx.room.Relation;

import java.util.List;

public class VariantWithImages {
    @Embedded
    public ProductVariant variant;

    @Relation(
            parentColumn = "Id",
            entityColumn = "VariantId"
    )
    public List<VariantImage> images;
}