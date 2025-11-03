package com.example.clothingshop.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.clothingshop.domain.model.Position;

import java.util.List;

@Dao
public interface PositionDao {
    @Query("SELECT * FROM Positions")
    List<Position> getAllPositions();

    @Query("SELECT * FROM Positions WHERE Id = :id")
    Position getPositionById(String id);

    @Insert
    void insert(Position position);

    @Update
    void update(Position position);

    @Delete
    void delete(Position position);
}