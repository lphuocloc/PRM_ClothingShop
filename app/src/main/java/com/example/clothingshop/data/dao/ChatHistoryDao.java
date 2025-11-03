package com.example.clothingshop.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.clothingshop.domain.model.chat.ChatMessage;

import java.util.List;

@Dao
public interface ChatHistoryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(ChatMessage message);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<ChatMessage> messages);

    @Query("SELECT * FROM chat_messages ORDER BY time ASC")
    List<ChatMessage> getAll();

    @Query("SELECT * FROM chat_messages ORDER BY time DESC LIMIT :limit")
    List<ChatMessage> getLastMessages(int limit);

    @Query("DELETE FROM chat_messages")
    void clear();
} 