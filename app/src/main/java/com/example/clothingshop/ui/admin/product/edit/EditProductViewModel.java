package com.example.clothingshop.ui.admin.product.edit;

import android.app.Application;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.clothingshop.data.repository.CategoryRepository;
import com.example.clothingshop.data.repository.ProductRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Category;
import com.example.clothingshop.domain.model.Product;
import com.example.clothingshop.domain.usecase.category.GetAllCategoriesUseCase;
import com.example.clothingshop.domain.usecase.image.ManageProductImageUseCase;
import com.example.clothingshop.domain.usecase.product.UpdateProductUseCase;
import com.example.clothingshop.ui.common.viewmodel.BaseViewModel;
import com.example.clothingshop.ui.common.util.FirebaseStorageHelper;

import java.util.ArrayList;
import java.util.List;

public class EditProductViewModel extends BaseViewModel {

    private final GetAllCategoriesUseCase getAllCategoriesUseCase;
    private final UpdateProductUseCase updateProductUseCase;
    private final ManageProductImageUseCase manageProductImageUseCase;
    private final ProductRepository productRepository;

    private final MutableLiveData<Product> product = new MutableLiveData<>();
    private final MutableLiveData<List<Category>> categories = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> updateSuccess = new MutableLiveData<>();

    private final String productId;

    public EditProductViewModel(@NonNull Application application, String productId) {
        super(application);
        this.productId = productId;
        CategoryRepository categoryRepository = new CategoryRepository(application);
        productRepository = new ProductRepository(application);
        getAllCategoriesUseCase = new GetAllCategoriesUseCase(categoryRepository);
        updateProductUseCase = new UpdateProductUseCase(productRepository);
        manageProductImageUseCase = new ManageProductImageUseCase(productRepository);

        loadCategories();
        loadProductDetails();
    }

    private void loadCategories(){
        getAllCategoriesUseCase.execute(new GetAllCategoriesUseCase.UseCaseCallback<List<Category>>() {
            @Override public void onSuccess(List<Category> result) { updateLiveData(categories, result); }
            @Override public void onError(String message) { updateLiveData(errorMessage, message); }
        });
    }

    private void loadProductDetails(){
        productRepository.getProductById(productId, new RepositoryCallback<Product>() {
            @Override public void onSuccess(Product result) { updateLiveData(product, result); }
            @Override public void onError(String message) { updateLiveData(errorMessage, message); }
        });
    }

    public void updateProduct(String id, String name, String desc, String status, String brandId, String categoryId, Uri newImageUri){
        updateLiveData(isLoading,true);
        updateProductUseCase.execute(id, name, desc, status, brandId, categoryId, new UpdateProductUseCase.UseCaseCallback<Void>() {
            @Override public void onSuccess(Void result) {
                if(newImageUri!=null){
                    FirebaseStorageHelper.uploadImage(newImageUri, "product_images", new FirebaseStorageHelper.UploadCallback() {
                        @Override public void onSuccess(String downloadUrl) {
                            List<String> urls = new ArrayList<>(); urls.add(downloadUrl);
                            proceedUpdateImages(id, urls);
                        }
                        @Override public void onError(String message) { finishError(message); }
                    });
                } else {
                    finishSuccess();
                }
            }
            @Override public void onError(String message) { finishError(message); }
        });
    }

    private void proceedUpdateImages(String productId, List<String> urls){
        manageProductImageUseCase.execute(productId, urls, new ManageProductImageUseCase.UseCaseCallback<Void>() {
            @Override public void onSuccess(Void result) { finishSuccess(); }
            @Override public void onError(String message) { finishError(message); }
        });
    }

    private void finishSuccess(){
        updateLiveData(isLoading,false);
        updateLiveData(updateSuccess,true);
    }
    private void finishError(String msg){
        updateLiveData(isLoading,false);
        updateLiveData(errorMessage,msg);
    }

    // LiveData getters
    public LiveData<Product> getProduct(){return product;}
    public LiveData<List<Category>> getCategories(){return categories;}
    public LiveData<Boolean> getIsLoading(){return isLoading;}
    public LiveData<String> getErrorMessage(){return errorMessage;}
    public LiveData<Boolean> getUpdateSuccess(){return updateSuccess;}

    // Factory để truyền productId vào ViewModel
    public static class Factory implements ViewModelProvider.Factory {
        private final Application app; private final String productId;
        public Factory(Application application, String productId){ this.app=application; this.productId=productId; }
        @NonNull @Override public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            return (T) new EditProductViewModel(app, productId);
        }
    }
} 