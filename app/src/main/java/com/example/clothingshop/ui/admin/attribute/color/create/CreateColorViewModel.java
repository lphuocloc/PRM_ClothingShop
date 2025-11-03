package com.example.clothingshop.ui.admin.attribute.color.create;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.clothingshop.data.repository.ColorRepository;
import com.example.clothingshop.domain.usecase.color.CreateColorUseCase;
import com.example.clothingshop.ui.common.viewmodel.BaseViewModel;

public class CreateColorViewModel extends BaseViewModel {

    private final CreateColorUseCase createColorUseCase;

    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> createSuccess = new MutableLiveData<>();

    public CreateColorViewModel(@NonNull Application application) {
        super(application);
        ColorRepository repo = new ColorRepository(application);
        createColorUseCase = new CreateColorUseCase(repo);
    }

    public void createColor(String name, String code){ updateLiveData(isLoading,true);
        createColorUseCase.execute(name, code, new CreateColorUseCase.UseCaseCallback<Void>() {
            @Override public void onSuccess(Void result) { updateLiveData(isLoading,false); updateLiveData(createSuccess,true); }
            @Override public void onError(String message) { updateLiveData(isLoading,false); updateLiveData(errorMessage,message); }
        }); }

    public LiveData<Boolean> getIsLoading(){ return isLoading; }
    public LiveData<String> getErrorMessage(){ return errorMessage; }
    public LiveData<Boolean> getCreateSuccess(){ return createSuccess; }
} 