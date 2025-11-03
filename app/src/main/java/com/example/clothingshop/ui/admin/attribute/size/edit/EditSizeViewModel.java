package com.example.clothingshop.ui.admin.attribute.size.edit;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.clothingshop.data.repository.SizeRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Size;
import com.example.clothingshop.domain.usecase.size.UpdateSizeUseCase;
import com.example.clothingshop.ui.common.viewmodel.BaseViewModel;

public class EditSizeViewModel extends BaseViewModel {

    private final UpdateSizeUseCase updateSizeUseCase;
    private final SizeRepository sizeRepository;

    private final MutableLiveData<Size> size = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> updateSuccess = new MutableLiveData<>();

    private final String sizeId;

    public EditSizeViewModel(@NonNull Application application, String sizeId){
        super(application);
        this.sizeId = sizeId;
        sizeRepository = new SizeRepository(application);
        updateSizeUseCase = new UpdateSizeUseCase(sizeRepository);
        loadDetails();
    }

    private void loadDetails(){ sizeRepository.getSizeById(sizeId, new RepositoryCallback<Size>(){
        @Override public void onSuccess(Size result){ updateLiveData(size,result);} @Override public void onError(String message){ updateLiveData(errorMessage,message);} }); }

    public void updateSize(String id, String name){ updateLiveData(isLoading,true);
        updateSizeUseCase.execute(id, name, new UpdateSizeUseCase.UseCaseCallback<Void>(){
            @Override public void onSuccess(Void result){ updateLiveData(isLoading,false); updateLiveData(updateSuccess,true);} @Override public void onError(String message){ updateLiveData(isLoading,false); updateLiveData(errorMessage,message);} }); }

    public LiveData<Size> getSize(){ return size; }
    public LiveData<Boolean> getIsLoading(){ return isLoading; }
    public LiveData<String> getErrorMessage(){ return errorMessage; }
    public LiveData<Boolean> getUpdateSuccess(){ return updateSuccess; }

    public static class Factory implements ViewModelProvider.Factory{
        private final Application app; private final String id;
        public Factory(Application app, String id){ this.app=app; this.id=id; }
        @NonNull @Override public <T extends ViewModel> T create(@NonNull Class<T> modelClass){ return (T) new EditSizeViewModel(app,id); }
    }
} 