package com.example.clothingshop.ui.admin.product.list;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.clothingshop.data.repository.ProductRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Product;
import com.example.clothingshop.domain.usecase.product.DeleteProductUseCase;
import com.example.clothingshop.domain.usecase.product.GetAllProductsUseCase;
import com.example.clothingshop.ui.common.viewmodel.BaseViewModel;

import java.util.List;

public class ProductManagementViewModel extends BaseViewModel {

    private final GetAllProductsUseCase getAllProductsUseCase;
    private final DeleteProductUseCase deleteProductUseCase;

    private final MutableLiveData<List<Product>> products = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> deleteSuccess = new MutableLiveData<>();

    public ProductManagementViewModel(@NonNull Application application) {
        super(application);
        ProductRepository productRepository = new ProductRepository(application);
        getAllProductsUseCase = new GetAllProductsUseCase(productRepository);
        deleteProductUseCase = new DeleteProductUseCase(productRepository);
        loadProducts();
    }

    public void loadProducts() {
        updateLiveData(isLoading, true);
        getAllProductsUseCase.execute(new GetAllProductsUseCase.UseCaseCallback<List<Product>>() {
            @Override public void onSuccess(List<Product> result) {
                updateLiveData(products, result);
                updateLiveData(isLoading, false);
            }
            @Override public void onError(String message) {
                updateLiveData(errorMessage, message);
                updateLiveData(isLoading, false);
            }
        });
    }

    public void deleteProduct(String productId){
        updateLiveData(isLoading,true);
        deleteProductUseCase.execute(productId, new DeleteProductUseCase.UseCaseCallback<Void>() {
            @Override public void onSuccess(Void result) {
                updateLiveData(deleteSuccess,true);
                loadProducts();
            }
            @Override public void onError(String message) {
                updateLiveData(errorMessage,message);
                updateLiveData(isLoading,false);
            }
        });
    }

    public LiveData<List<Product>> getProducts(){return products;}
    public LiveData<Boolean> getIsLoading(){return isLoading;}
    public LiveData<String> getErrorMessage(){return errorMessage;}
    public LiveData<Boolean> getDeleteSuccess(){return deleteSuccess;}
} 