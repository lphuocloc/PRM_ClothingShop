package com.example.clothingshop.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.clothingshop.domain.model.chat.FAQItem;

import java.util.List;

@Dao
public interface FAQDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<FAQItem> items);

    @Query("SELECT * FROM faq")
    List<FAQItem> getAll();

    @Query("SELECT COUNT(*) FROM faq")
    int count();
} 