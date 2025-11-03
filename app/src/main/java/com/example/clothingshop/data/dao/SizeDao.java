package com.example.clothingshop.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.clothingshop.domain.model.Size;

import java.util.List;

@Dao
public interface SizeDao {
    @Query("SELECT * FROM Sizes")
    List<Size> getAllSizes();

    @Query("SELECT * FROM Sizes WHERE Id = :id")
    Size getSizeById(String id);

    @Insert
    void insert(Size size);

    @Update
    void update(Size size);

    @Delete
    void delete(Size size);
}