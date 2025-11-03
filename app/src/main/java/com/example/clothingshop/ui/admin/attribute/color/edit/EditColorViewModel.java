package com.example.clothingshop.ui.admin.attribute.color.edit;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.clothingshop.data.repository.ColorRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Color;
import com.example.clothingshop.domain.usecase.color.UpdateColorUseCase;
import com.example.clothingshop.ui.common.viewmodel.BaseViewModel;

public class EditColorViewModel extends BaseViewModel {

    private final UpdateColorUseCase updateColorUseCase;
    private final ColorRepository colorRepository;

    private final MutableLiveData<Color> color = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> updateSuccess = new MutableLiveData<>();

    private final String colorId;

    public EditColorViewModel(@NonNull Application application, String colorId) {
        super(application);
        this.colorId = colorId;
        colorRepository = new ColorRepository(application);
        updateColorUseCase = new UpdateColorUseCase(colorRepository);
        loadColorDetails();
    }

    private void loadColorDetails(){
        colorRepository.getColorById(colorId, new RepositoryCallback<Color>() {
            @Override public void onSuccess(Color result) { updateLiveData(color, result);} @Override public void onError(String message) { updateLiveData(errorMessage, message);} });
    }

    public void updateColor(String id, String name, String code){ updateLiveData(isLoading,true);
        updateColorUseCase.execute(id, name, code, new UpdateColorUseCase.UseCaseCallback<Void>() {
            @Override public void onSuccess(Void result) { updateLiveData(isLoading,false); updateLiveData(updateSuccess,true);} @Override public void onError(String message) { updateLiveData(isLoading,false); updateLiveData(errorMessage,message);} }); }

    public LiveData<Color> getColor(){ return color; }
    public LiveData<Boolean> getIsLoading(){ return isLoading; }
    public LiveData<String> getErrorMessage(){ return errorMessage; }
    public LiveData<Boolean> getUpdateSuccess(){ return updateSuccess; }

    public static class Factory implements ViewModelProvider.Factory{
        private final Application app; private final String colorId;
        public Factory(Application app, String colorId){ this.app=app; this.colorId=colorId; }
        @NonNull @Override public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            return (T) new EditColorViewModel(app, colorId);
        }
    }
} 