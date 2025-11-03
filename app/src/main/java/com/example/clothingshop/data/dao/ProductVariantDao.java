package com.example.clothingshop.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.example.clothingshop.domain.model.ProductVariant;
import com.example.clothingshop.domain.model.VariantWithImages;

import java.util.List;

@Dao
public interface ProductVariantDao {
    @Query("SELECT * FROM ProductVariants")
    List<ProductVariant> getAllProductVariants();

    @Query("SELECT * FROM ProductVariants WHERE Id = :id")
    ProductVariant getProductVariantById(String id);

    @Query("SELECT * FROM ProductVariants WHERE ProductId = :productId")
    List<ProductVariant> getVariantsByProductId(String productId);

    @Query("SELECT * FROM ProductVariants WHERE ProductId = :productId AND ColorId = :colorId AND SizeId = :sizeId")
    ProductVariant getVariantByAttributes(String productId, String colorId, String sizeId);

    @Transaction
    @Query("SELECT * FROM ProductVariants WHERE Id = :id")
    VariantWithImages getVariantWithImages(String id);

    @Insert
    void insert(ProductVariant productVariant);

    @Update
    void update(ProductVariant productVariant);

    @Delete
    void delete(ProductVariant productVariant);
}