package com.example.clothingshop.ui.admin.variant.create;

import android.app.Application;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.clothingshop.data.repository.ColorRepository;
import com.example.clothingshop.data.repository.SizeRepository;
import com.example.clothingshop.data.repository.VariantRepository;
import com.example.clothingshop.domain.model.Color;
import com.example.clothingshop.domain.model.Size;
import com.example.clothingshop.domain.usecase.color.GetAllColorsUseCase;
import com.example.clothingshop.domain.usecase.size.GetAllSizesUseCase;
import com.example.clothingshop.domain.usecase.variant.CreateProductVariantUseCase;
import com.example.clothingshop.ui.common.util.FirebaseStorageHelper;
import com.example.clothingshop.ui.common.viewmodel.BaseViewModel;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class CreateVariantViewModel extends BaseViewModel {

    private final GetAllColorsUseCase getColorsUseCase;
    private final GetAllSizesUseCase getSizesUseCase;
    private final CreateProductVariantUseCase createVariantUseCase;
    private final String productId;

    private final MutableLiveData<List<Color>> colors = new MutableLiveData<>();
    private final MutableLiveData<List<Size>> sizes = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> createSuccess = new MutableLiveData<>();

    public CreateVariantViewModel(@NonNull Application application, String productId) {
        super(application);
        this.productId = productId;
        ColorRepository colorRepo = new ColorRepository(application);
        SizeRepository sizeRepo = new SizeRepository(application);
        VariantRepository variantRepo = new VariantRepository(application);
        getColorsUseCase = new GetAllColorsUseCase(colorRepo);
        getSizesUseCase = new GetAllSizesUseCase(sizeRepo);
        createVariantUseCase = new CreateProductVariantUseCase(variantRepo);
        loadColors(); loadSizes();
    }

    private void loadColors(){
        getColorsUseCase.execute(new GetAllColorsUseCase.UseCaseCallback<List<Color>>() {
            @Override public void onSuccess(List<Color> result) { updateLiveData(colors, result); }
            @Override public void onError(String message) { updateLiveData(errorMessage, message); }
        });
    }
    private void loadSizes(){
        getSizesUseCase.execute(new GetAllSizesUseCase.UseCaseCallback<List<Size>>() {
            @Override public void onSuccess(List<Size> result) { updateLiveData(sizes, result); }
            @Override public void onError(String message) { updateLiveData(errorMessage, message); }
        });
    }

    public void createVariant(BigDecimal price, String currency, String status, int stock, String colorId, String sizeId, Uri imageUri){
        updateLiveData(isLoading,true);
        if(imageUri!=null){
            FirebaseStorageHelper.uploadImage(imageUri, "variant_images", new FirebaseStorageHelper.UploadCallback() {
                @Override public void onSuccess(String downloadUrl) {
                    List<String> urls = new ArrayList<>(); urls.add(downloadUrl);
                    proceedCreate(price,currency,status,stock,colorId,sizeId,urls);
                }
                @Override public void onError(String message) { finishError(message); }
            });
        } else {
            proceedCreate(price,currency,status,stock,colorId,sizeId,null);
        }
    }

    private void proceedCreate(BigDecimal price,String currency,String status,int stock,String colorId,String sizeId,List<String> imageUrls){
        createVariantUseCase.execute(price,currency,status,stock,productId,colorId,sizeId,imageUrls,new CreateProductVariantUseCase.UseCaseCallback<Void>() {
            @Override public void onSuccess(Void result) { finishSuccess(); }
            @Override public void onError(String message) { finishError(message); }
        });
    }

    private void finishSuccess(){ updateLiveData(isLoading,false); updateLiveData(createSuccess,true); }
    private void finishError(String msg){ updateLiveData(isLoading,false); updateLiveData(errorMessage,msg); }

    public LiveData<List<Color>> getColors(){ return colors; }
    public LiveData<List<Size>> getSizes(){ return sizes; }
    public LiveData<Boolean> getIsLoading(){ return isLoading; }
    public LiveData<String> getErrorMessage(){ return errorMessage; }
    public LiveData<Boolean> getCreateSuccess(){ return createSuccess; }

    public static class Factory implements ViewModelProvider.Factory {
        private final Application app; private final String productId;
        public Factory(Application a, String p){ app=a; productId=p; }
        @NonNull @Override public <T extends ViewModel> T create(@NonNull Class<T> modelClass) { return (T) new CreateVariantViewModel(app, productId); }
    }
} 