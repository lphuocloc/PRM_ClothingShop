package com.example.clothingshop.ui.admin.category.edit;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.clothingshop.data.repository.CategoryRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Category;
import com.example.clothingshop.domain.usecase.category.GetAllCategoriesUseCase;
import com.example.clothingshop.domain.usecase.category.UpdateCategoryUseCase;
import com.example.clothingshop.ui.common.viewmodel.BaseViewModel;

public class EditCategoryViewModel extends BaseViewModel {

    private final CategoryRepository repository;
    private final UpdateCategoryUseCase updateUseCase;

    private final MutableLiveData<Category> categoryLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<Boolean> updateSuccess = new MutableLiveData<>();

    public EditCategoryViewModel(@NonNull Application application) {
        super(application);
        repository = new CategoryRepository(application);
        updateUseCase = new UpdateCategoryUseCase(repository);
    }

    public void loadCategory(String id) {
        updateLiveData(loading, true);
        repository.getCategoryById(id, new RepositoryCallback<Category>() {
            @Override
            public void onSuccess(Category result) {
                updateLiveData(categoryLiveData, result);
                updateLiveData(loading, false);
            }

            @Override
            public void onError(String message) {
                updateLiveData(error, message);
                updateLiveData(loading, false);
            }
        });
    }

    public void updateCategory(String id, String name, String desc, String imageUrl) {
        updateLiveData(loading, true);
        updateUseCase.execute(id, name, desc, imageUrl, new UpdateCategoryUseCase.UseCaseCallback<Void>() {
            @Override public void onSuccess(Void result) { updateLiveData(updateSuccess, true); updateLiveData(loading, false);} @Override public void onError(String message) { updateLiveData(error, message); updateLiveData(loading, false);} }); }

    public LiveData<Category> getCategory() { return categoryLiveData; }
    public LiveData<Boolean> getLoading() { return loading; }
    public LiveData<String> getError() { return error; }
    public LiveData<Boolean> getUpdateSuccess() { return updateSuccess; }
} 