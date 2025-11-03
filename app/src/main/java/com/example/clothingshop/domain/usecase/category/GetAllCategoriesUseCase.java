package com.example.clothingshop.domain.usecase.category;

import com.example.clothingshop.data.repository.CategoryRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Category;

import java.util.List;

public class GetAllCategoriesUseCase {
    private final CategoryRepository categoryRepository;

    public GetAllCategoriesUseCase(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public void execute(final UseCaseCallback<List<Category>> callback) {
        categoryRepository.getAllCategories(new RepositoryCallback<List<Category>>() {
            @Override
            public void onSuccess(List<Category> categories) {
                callback.onSuccess(categories);
            }

            @Override
            public void onError(String message) {
                callback.onError(message);
            }
        });
    }

    public interface UseCaseCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }
}