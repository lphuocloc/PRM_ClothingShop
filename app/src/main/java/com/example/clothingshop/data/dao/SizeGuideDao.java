package com.example.clothingshop.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.clothingshop.domain.model.chat.SizeGuide;
import java.util.List;

@Dao
public interface SizeGuideDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<SizeGuide> guides);

    @Query("SELECT * FROM size_guide")
    List<SizeGuide> getAll();

    @Query("SELECT COUNT(*) FROM size_guide")
    int count();
} 