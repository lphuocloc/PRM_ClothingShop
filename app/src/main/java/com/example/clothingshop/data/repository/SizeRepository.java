package com.example.clothingshop.data.repository;

import android.content.Context;

import com.example.clothingshop.data.dao.SizeDao;
import com.example.clothingshop.data.database.ClothingDatabase;
import com.example.clothingshop.data.database.DatabaseProvider;
import com.example.clothingshop.domain.model.Size;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class SizeRepository {
    private final SizeDao sizeDao;
    private final Executor executor;

    public SizeRepository(Context context) {
        ClothingDatabase database = DatabaseProvider.getInstance(context);
        sizeDao = database.sizeDao();
        executor = Executors.newSingleThreadExecutor();
    }

    public void getAllSizes(RepositoryCallback<List<Size>> callback) {
        executor.execute(() -> {
            try {
                List<Size> sizes = sizeDao.getAllSizes();
                callback.onSuccess(sizes);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void getSizeById(String id, RepositoryCallback<Size> callback) {
        executor.execute(() -> {
            try {
                Size size = sizeDao.getSizeById(id);
                callback.onSuccess(size);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void insertSize(Size size, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                if (size.getId() == null) {
                    size.setId(UUID.randomUUID().toString());
                }
                sizeDao.insert(size);
                callback.onSuccess(null);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void updateSize(Size size, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                sizeDao.update(size);
                callback.onSuccess(null);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void deleteSize(Size size, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                sizeDao.delete(size);
                callback.onSuccess(null);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }
}