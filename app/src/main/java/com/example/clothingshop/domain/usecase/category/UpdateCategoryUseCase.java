package com.example.clothingshop.domain.usecase.category;

import com.example.clothingshop.data.repository.CategoryRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Category;

import java.util.Date;

public class UpdateCategoryUseCase {
    private final CategoryRepository categoryRepository;

    public UpdateCategoryUseCase(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public void execute(String id, String name, String description, String imageUrl, final UseCaseCallback<Void> callback) {
        categoryRepository.getCategoryById(id, new RepositoryCallback<Category>() {
            @Override
            public void onSuccess(Category category) {
                if (category != null) {
                    category.setName(name);
                    category.setDescription(description);
                    category.setImageUrl(imageUrl);
                    category.setModifiedOn(new Date());

                    categoryRepository.updateCategory(category, new RepositoryCallback<Void>() {
                        @Override
                        public void onSuccess(Void result) {
                            callback.onSuccess(result);
                        }

                        @Override
                        public void onError(String message) {
                            callback.onError(message);
                        }
                    });
                } else {
                    callback.onError("Category not found");
                }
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