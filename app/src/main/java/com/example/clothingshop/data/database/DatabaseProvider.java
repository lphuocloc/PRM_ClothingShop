package com.example.clothingshop.data.database;

import android.content.Context;

import androidx.room.Room;

public class DatabaseProvider {
    private static volatile ClothingDatabase INSTANCE;

    public static ClothingDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (DatabaseProvider.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    ClothingDatabase.class,
                                    "clothing.db")
                            .fallbackToDestructiveMigration(true)
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}