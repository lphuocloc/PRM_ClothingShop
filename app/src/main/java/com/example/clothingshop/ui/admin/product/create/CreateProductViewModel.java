package com.example.clothingshop.ui.admin.product.create;

import android.app.Application;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.clothingshop.data.repository.CategoryRepository;
import com.example.clothingshop.data.repository.ProductRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Category;
import com.example.clothingshop.domain.usecase.category.GetAllCategoriesUseCase;
import com.example.clothingshop.domain.usecase.product.CreateProductUseCase;
import com.example.clothingshop.ui.common.viewmodel.BaseViewModel;
import com.example.clothingshop.ui.common.util.FirebaseStorageHelper;

import java.util.ArrayList;
import java.util.List;

public class CreateProductViewModel extends BaseViewModel {

    private final GetAllCategoriesUseCase getAllCategoriesUseCase;
    private final CreateProductUseCase createProductUseCase;

    private final MutableLiveData<List<Category>> categories = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> createSuccess = new MutableLiveData<>();

    public CreateProductViewModel(@NonNull Application application) {
        super(application);
        CategoryRepository categoryRepository = new CategoryRepository(application);
        ProductRepository productRepository = new ProductRepository(application);
        getAllCategoriesUseCase = new GetAllCategoriesUseCase(categoryRepository);
        createProductUseCase = new CreateProductUseCase(productRepository);
        loadCategories();
    }

    public void loadCategories(){
        getAllCategoriesUseCase.execute(new GetAllCategoriesUseCase.UseCaseCallback<List<Category>>() {
            @Override public void onSuccess(List<Category> result) { updateLiveData(categories, result); }
            @Override public void onError(String message) { updateLiveData(errorMessage, message); }
        });
    }

    public void createProduct(String name, String desc, String status, String brandId, String categoryId, Uri imageUri){
        updateLiveData(isLoading, true);

        if(imageUri!=null){
            FirebaseStorageHelper.uploadImage(imageUri, "product_images", new FirebaseStorageHelper.UploadCallback() {
                @Override public void onSuccess(String downloadUrl) {
                    List<String> urls = new ArrayList<>(); urls.add(downloadUrl);
                    proceedCreate(name, desc, status, brandId, categoryId, urls);
                }
                @Override public void onError(String message) {
                    finishError(message);
                }
            });
        } else {
            proceedCreate(name, desc, status, brandId, categoryId, null);
        }
    }

    private void proceedCreate(String name, String desc, String status, String brandId, String categoryId, List<String> imageUrls){
        createProductUseCase.execute(name, desc, status, brandId, categoryId, imageUrls, new CreateProductUseCase.UseCaseCallback<Void>() {
            @Override public void onSuccess(Void result) { finishSuccess(); }
            @Override public void onError(String message) { finishError(message); }
        });
    }

    private void finishSuccess(){ updateLiveData(isLoading,false); updateLiveData(createSuccess,true); }
    private void finishError(String msg){ updateLiveData(isLoading,false); updateLiveData(errorMessage,msg);}

    public LiveData<List<Category>> getCategories(){return categories;}
    public LiveData<Boolean> getIsLoading(){return isLoading;}
    public LiveData<String> getErrorMessage(){return errorMessage;}
    public LiveData<Boolean> getCreateSuccess(){return createSuccess;}
} 