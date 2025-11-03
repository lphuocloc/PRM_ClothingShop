package com.example.clothingshop.domain.model.chat;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.annotation.NonNull;

@Entity(tableName = "chat_messages")
public class ChatMessage {
    @PrimaryKey
    @NonNull
    private String id;      // UUID hoặc key Room (không được null)
    private String role;    // "USER", "BOT", "SYSTEM"
    private String text;
    private long time;      // epoch millis

    public ChatMessage() {
    }

    public ChatMessage(String id, String role, String text, long time) {
        this.id = id;
        this.role = role;
        this.text = text;
        this.time = time;
    }

    @NonNull
    public String getId() {
        return id;
    }

    public void setId(@NonNull String id) {
        this.id = id;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public long getTime() {
        return time;
    }

    public void setTime(long time) {
        this.time = time;
    }
} 