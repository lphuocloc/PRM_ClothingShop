package com.example.clothingshop.data.repository;

import android.content.Context;

import com.example.clothingshop.data.dao.ColorDao;
import com.example.clothingshop.data.database.ClothingDatabase;
import com.example.clothingshop.data.database.DatabaseProvider;
import com.example.clothingshop.domain.model.Color;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class ColorRepository {
    private final ColorDao colorDao;
    private final Executor executor;

    public ColorRepository(Context context) {
        ClothingDatabase database = DatabaseProvider.getInstance(context);
        colorDao = database.colorDao();
        executor = Executors.newSingleThreadExecutor();
    }

    public void getAllColors(RepositoryCallback<List<Color>> callback) {
        executor.execute(() -> {
            try {
                List<Color> colors = colorDao.getAllColors();
                callback.onSuccess(colors);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void getColorById(String id, RepositoryCallback<Color> callback) {
        executor.execute(() -> {
            try {
                Color color = colorDao.getColorById(id);
                callback.onSuccess(color);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void insertColor(Color color, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                if (color.getId() == null) {
                    color.setId(UUID.randomUUID().toString());
                }
                colorDao.insert(color);
                callback.onSuccess(null);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void updateColor(Color color, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                colorDao.update(color);
                callback.onSuccess(null);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void deleteColor(Color color, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                colorDao.delete(color);
                callback.onSuccess(null);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }
}