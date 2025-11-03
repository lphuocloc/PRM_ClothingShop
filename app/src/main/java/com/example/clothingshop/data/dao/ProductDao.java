package com.example.clothingshop.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.example.clothingshop.domain.model.Product;
import com.example.clothingshop.domain.model.ProductWithVariants;

import java.util.List;

@Dao
public interface ProductDao {
    @Query("SELECT * FROM Products")
    List<Product> getAllProducts();

    @Query("SELECT * FROM Products WHERE Id = :id")
    Product getProductById(String id);

    @Query("SELECT * FROM Products WHERE CategoryId = :categoryId")
    List<Product> getProductsByCategoryId(String categoryId);

    @Query("SELECT * FROM Products WHERE Name LIKE '%' || :searchQuery || '%' OR Description LIKE '%' || :searchQuery || '%'")
    List<Product> searchProducts(String searchQuery);

    @Transaction
    @Query("SELECT * FROM Products WHERE Id = :id")
    ProductWithVariants getProductWithVariants(String id);

    @Insert
    void insert(Product product);

    @Update
    void update(Product product);

    @Delete
    void delete(Product product);
}