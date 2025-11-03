package com.example.clothingshop.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.clothingshop.domain.model.VariantImage;

import java.util.List;

@Dao
public interface VariantImageDao {
    @Query("SELECT * FROM VariantImages WHERE VariantId = :variantId")
    List<VariantImage> getImagesByVariantId(String variantId);

    @Insert
    void insert(VariantImage variantImage);

    @Insert
    void insertAll(List<VariantImage> variantImages);

    @Delete
    void delete(VariantImage variantImage);

    @Query("DELETE FROM VariantImages WHERE VariantId = :variantId")
    void deleteByVariantId(String variantId);
}