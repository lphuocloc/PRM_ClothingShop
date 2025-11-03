package com.example.clothingshop.domain.model;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;

@Entity(tableName = "ProductImages",
        primaryKeys = {"ProductId", "Url"},
        foreignKeys = @ForeignKey(
                entity = Product.class,
                parentColumns = "Id",
                childColumns = "ProductId",
                onDelete = ForeignKey.CASCADE))
public class ProductImage {
    @NonNull
    @ColumnInfo(name = "Url")
    private String url;

    @NonNull
    @ColumnInfo(name = "ProductId")
    private String productId;

    // Getters and Setters
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }
    
    // Phương thức tiện ích
    public String getImageUrl() { return url; }
}