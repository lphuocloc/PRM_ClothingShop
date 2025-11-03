package com.example.clothingshop.ui.admin.category.list;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.clothingshop.data.repository.CategoryRepository;
import com.example.clothingshop.domain.model.Category;
import com.example.clothingshop.domain.usecase.category.DeleteCategoryUseCase;
import com.example.clothingshop.domain.usecase.category.GetAllCategoriesUseCase;
import com.example.clothingshop.ui.common.viewmodel.BaseViewModel;

import java.util.List;

public class CategoryManagementViewModel extends BaseViewModel {

    private final GetAllCategoriesUseCase getAllCategoriesUseCase;
    private final DeleteCategoryUseCase deleteCategoryUseCase;

    private final MutableLiveData<List<Category>> categories = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    public CategoryManagementViewModel(@NonNull Application application) {
        super(application);
        CategoryRepository repo = new CategoryRepository(application);
        getAllCategoriesUseCase = new GetAllCategoriesUseCase(repo);
        deleteCategoryUseCase = new DeleteCategoryUseCase(repo);
        loadCategories();
    }

    public void loadCategories(){ updateLiveData(isLoading,true);
        getAllCategoriesUseCase.execute(new GetAllCategoriesUseCase.UseCaseCallback<List<Category>>() {
            @Override public void onSuccess(List<Category> result) { updateLiveData(categories,result); updateLiveData(isLoading,false);} @Override public void onError(String message) { updateLiveData(errorMessage,message); updateLiveData(isLoading,false);} }); }

    public void deleteCategory(String id){ updateLiveData(isLoading,true);
        deleteCategoryUseCase.execute(id, new DeleteCategoryUseCase.UseCaseCallback<Void>() {
            @Override public void onSuccess(Void result) { loadCategories(); }
            @Override public void onError(String message) { updateLiveData(errorMessage,message); updateLiveData(isLoading,false);} }); }

    public LiveData<List<Category>> getCategories(){ return categories; }
    public LiveData<Boolean> getIsLoading(){ return isLoading; }
    public LiveData<String> getErrorMessage(){ return errorMessage; }
} 