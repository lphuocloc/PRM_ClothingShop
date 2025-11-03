package com.example.clothingshop.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.clothingshop.domain.model.ProductImage;

import java.util.List;

@Dao
public interface ProductImageDao {
    @Query("SELECT * FROM ProductImages WHERE ProductId = :productId")
    List<ProductImage> getImagesByProductId(String productId);

    @Insert
    void insert(ProductImage productImage);

    @Insert
    void insertAll(List<ProductImage> productImages);

    @Delete
    void delete(ProductImage productImage);

    @Query("DELETE FROM ProductImages WHERE ProductId = :productId")
    void deleteByProductId(String productId);
}