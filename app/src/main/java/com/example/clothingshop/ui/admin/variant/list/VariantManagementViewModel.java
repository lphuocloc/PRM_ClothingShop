package com.example.clothingshop.ui.admin.variant.list;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.clothingshop.data.repository.VariantRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.ProductVariant;
import com.example.clothingshop.domain.usecase.variant.DeleteProductVariantUseCase;
import com.example.clothingshop.domain.usecase.variant.GetProductVariantsUseCase;
import com.example.clothingshop.ui.common.viewmodel.BaseViewModel;

import java.util.List;

public class VariantManagementViewModel extends BaseViewModel {

    private final GetProductVariantsUseCase getVariantsUseCase;
    private final DeleteProductVariantUseCase deleteVariantUseCase;
    private final String productId;

    private final MutableLiveData<List<ProductVariant>> variants = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    public VariantManagementViewModel(@NonNull Application application, String productId) {
        super(application);
        this.productId = productId;
        VariantRepository repo = new VariantRepository(application);
        getVariantsUseCase = new GetProductVariantsUseCase(repo);
        deleteVariantUseCase = new DeleteProductVariantUseCase(repo);
        loadVariants();
    }

    public void loadVariants(){
        updateLiveData(isLoading,true);
        getVariantsUseCase.execute(productId, new GetProductVariantsUseCase.UseCaseCallback<List<ProductVariant>>() {
            @Override public void onSuccess(List<ProductVariant> result) {
                updateLiveData(variants,result);
                updateLiveData(isLoading,false);
            }
            @Override public void onError(String message) { updateLiveData(errorMessage,message); updateLiveData(isLoading,false); }
        });
    }

    public void deleteVariant(String variantId){
        updateLiveData(isLoading,true);
        deleteVariantUseCase.execute(variantId, new DeleteProductVariantUseCase.UseCaseCallback<Void>() {
            @Override public void onSuccess(Void result) { loadVariants(); }
            @Override public void onError(String message) { updateLiveData(errorMessage,message); updateLiveData(isLoading,false); }
        });
    }

    public LiveData<List<ProductVariant>> getVariants(){ return variants; }
    public LiveData<Boolean> getIsLoading(){ return isLoading; }
    public LiveData<String> getErrorMessage(){ return errorMessage; }

    public static class Factory implements ViewModelProvider.Factory {
        private final Application app; private final String productId;
        public Factory(Application a, String p){ app=a; productId=p; }
        @NonNull @Override public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            return (T) new VariantManagementViewModel(app, productId);
        }
    }
} 