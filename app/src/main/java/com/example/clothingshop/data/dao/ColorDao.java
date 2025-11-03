package com.example.clothingshop.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.clothingshop.domain.model.Color;

import java.util.List;

@Dao
public interface ColorDao {
    @Query("SELECT * FROM Colors")
    List<Color> getAllColors();

    @Query("SELECT * FROM Colors WHERE Id = :id")
    Color getColorById(String id);

    @Insert
    void insert(Color color);

    @Update
    void update(Color color);

    @Delete
    void delete(Color color);
}