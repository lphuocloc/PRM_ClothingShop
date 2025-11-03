package com.example.clothingshop.data.repository;

import android.content.Context;

import com.example.clothingshop.data.dao.CategoryDao;
import com.example.clothingshop.data.database.ClothingDatabase;
import com.example.clothingshop.data.database.DatabaseProvider;
import com.example.clothingshop.domain.model.Category;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class CategoryRepository {
    private final CategoryDao categoryDao;
    private final Executor executor;

    public CategoryRepository(Context context) {
        ClothingDatabase database = DatabaseProvider.getInstance(context);
        categoryDao = database.categoryDao();
        executor = Executors.newSingleThreadExecutor();
    }

    public void getAllCategories(RepositoryCallback<List<Category>> callback) {
        executor.execute(() -> {
            try {
                List<Category> categories = categoryDao.getAllCategories();
                callback.onSuccess(categories);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void getCategoryById(String id, RepositoryCallback<Category> callback) {
        executor.execute(() -> {
            try {
                Category category = categoryDao.getCategoryById(id);
                callback.onSuccess(category);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void insertCategory(Category category, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                if (category.getId() == null) {
                    category.setId(UUID.randomUUID().toString());
                }
                categoryDao.insert(category);
                callback.onSuccess(null);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void updateCategory(Category category, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                categoryDao.update(category);
                callback.onSuccess(null);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void deleteCategory(Category category, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                categoryDao.delete(category);
                callback.onSuccess(null);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }
}