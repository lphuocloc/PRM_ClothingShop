package com.example.clothingshop.ui.admin.variant.edit;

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
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Color;
import com.example.clothingshop.domain.model.ProductVariant;
import com.example.clothingshop.domain.model.Size;
import com.example.clothingshop.domain.usecase.color.GetAllColorsUseCase;
import com.example.clothingshop.domain.usecase.size.GetAllSizesUseCase;
import com.example.clothingshop.domain.usecase.variant.UpdateProductVariantUseCase;
import com.example.clothingshop.domain.usecase.image.ManageVariantImageUseCase;
import com.example.clothingshop.ui.common.util.FirebaseStorageHelper;
import com.example.clothingshop.ui.common.viewmodel.BaseViewModel;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class EditVariantViewModel extends BaseViewModel {

    private final GetAllColorsUseCase getColorsUseCase;
    private final GetAllSizesUseCase getSizesUseCase;
    private final UpdateProductVariantUseCase updateVariantUseCase;
    private final ManageVariantImageUseCase manageImageUseCase;
    private final VariantRepository variantRepository;
    private final String variantId;

    private final MutableLiveData<ProductVariant> variant = new MutableLiveData<>();
    private final MutableLiveData<List<Color>> colors = new MutableLiveData<>();
    private final MutableLiveData<List<Size>> sizes = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> updateSuccess = new MutableLiveData<>();

    public EditVariantViewModel(@NonNull Application application, String variantId) {
        super(application);
        this.variantId = variantId;
        ColorRepository colorRepo = new ColorRepository(application);
        SizeRepository sizeRepo = new SizeRepository(application);
        variantRepository = new VariantRepository(application);
        getColorsUseCase = new GetAllColorsUseCase(colorRepo);
        getSizesUseCase = new GetAllSizesUseCase(sizeRepo);
        updateVariantUseCase = new UpdateProductVariantUseCase(variantRepository);
        manageImageUseCase = new ManageVariantImageUseCase(variantRepository);
        loadColors(); loadSizes(); loadVariant();
    }

    private void loadVariant(){ variantRepository.getVariantById(variantId, new RepositoryCallback<ProductVariant>() {
        @Override public void onSuccess(ProductVariant result) { updateLiveData(variant,result);} @Override public void onError(String message) { updateLiveData(errorMessage,message);} }); }
    private void loadColors(){ getColorsUseCase.execute(new GetAllColorsUseCase.UseCaseCallback<List<Color>>() {
        @Override public void onSuccess(List<Color> result) { updateLiveData(colors,result);} @Override public void onError(String message) { updateLiveData(errorMessage,message);} }); }
    private void loadSizes(){ getSizesUseCase.execute(new GetAllSizesUseCase.UseCaseCallback<List<Size>>() {
        @Override public void onSuccess(List<Size> result) { updateLiveData(sizes,result);} @Override public void onError(String message) { updateLiveData(errorMessage,message);} }); }

    public void updateVariant(BigDecimal price,String currency,String status,int stock,String colorId,String sizeId, Uri newImage){
        updateLiveData(isLoading,true);
        updateVariantUseCase.execute(variantId, price,currency,status,stock,colorId,sizeId,new UpdateProductVariantUseCase.UseCaseCallback<Void>() {
            @Override public void onSuccess(Void result) {
                if(newImage!=null){ FirebaseStorageHelper.uploadImage(newImage, "variant_images", new FirebaseStorageHelper.UploadCallback() {
                    @Override public void onSuccess(String downloadUrl) { List<String> urls=new ArrayList<>(); urls.add(downloadUrl); manageImageUseCase.execute(variantId, urls, new ManageVariantImageUseCase.UseCaseCallback<Void>() {
                        @Override public void onSuccess(Void result) { finishSuccess(); }
                        @Override public void onError(String message) { finishError(message);} }); }
                    @Override public void onError(String message) { finishError(message);} }); }
                else finishSuccess(); }
            @Override public void onError(String message) { finishError(message);} });
    }

    private void finishSuccess(){ updateLiveData(isLoading,false); updateLiveData(updateSuccess,true);} private void finishError(String m){ updateLiveData(isLoading,false); updateLiveData(errorMessage,m);}    

    public LiveData<ProductVariant> getVariant(){ return variant; }
    public LiveData<List<Color>> getColors(){ return colors; }
    public LiveData<List<Size>> getSizes(){ return sizes; }
    public LiveData<Boolean> getIsLoading(){ return isLoading; }
    public LiveData<String> getErrorMessage(){ return errorMessage; }
    public LiveData<Boolean> getUpdateSuccess(){ return updateSuccess; }

    public static class Factory implements ViewModelProvider.Factory {
        private final Application app; private final String id; public Factory(Application a,String id){ app=a; this.id=id;} @NonNull @Override public <T extends ViewModel> T create(@NonNull Class<T> modelClass){ return (T) new EditVariantViewModel(app,id);} }
} 