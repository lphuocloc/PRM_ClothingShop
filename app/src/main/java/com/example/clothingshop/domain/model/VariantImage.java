package com.example.clothingshop.domain.model;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;

@Entity(tableName = "VariantImages",
        primaryKeys = {"VariantId", "Url"},
        foreignKeys = @ForeignKey(
                entity = ProductVariant.class,
                parentColumns = "Id",
                childColumns = "VariantId",
                onDelete = ForeignKey.CASCADE))
public class VariantImage {
    @NonNull
    @ColumnInfo(name = "Url")
    private String url;

    @NonNull
    @ColumnInfo(name = "VariantId")
    private String variantId;

    // Getters and Setters
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public String getVariantId() { return variantId; }
    public void setVariantId(String variantId) { this.variantId = variantId; }
}