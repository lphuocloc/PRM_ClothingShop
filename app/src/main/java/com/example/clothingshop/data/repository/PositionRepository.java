package com.example.clothingshop.data.repository;

import android.content.Context;

import com.example.clothingshop.data.dao.PositionDao;
import com.example.clothingshop.data.database.ClothingDatabase;
import com.example.clothingshop.data.database.DatabaseProvider;
import com.example.clothingshop.domain.model.Position;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class PositionRepository {
    private final PositionDao positionDao;
    private final Executor executor;

    public PositionRepository(Context context) {
        ClothingDatabase database = DatabaseProvider.getInstance(context);
        positionDao = database.positionDao();
        executor = Executors.newSingleThreadExecutor();
    }

    public void getAllPositions(RepositoryCallback<List<Position>> callback) {
        executor.execute(() -> {
            try {
                List<Position> positions = positionDao.getAllPositions();
                callback.onSuccess(positions);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void getPositionById(String id, RepositoryCallback<Position> callback) {
        executor.execute(() -> {
            try {
                Position position = positionDao.getPositionById(id);
                callback.onSuccess(position);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void insertPosition(Position position, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                if (position.getId() == null) {
                    position.setId(UUID.randomUUID().toString());
                }
                positionDao.insert(position);
                callback.onSuccess(null);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void updatePosition(Position position, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                positionDao.update(position);
                callback.onSuccess(null);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void deletePosition(Position position, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                positionDao.delete(position);
                callback.onSuccess(null);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }
}