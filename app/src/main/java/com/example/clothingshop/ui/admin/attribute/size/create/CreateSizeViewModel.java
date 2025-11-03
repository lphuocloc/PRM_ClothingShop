package com.example.clothingshop.ui.admin.attribute.size.create;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.clothingshop.data.repository.SizeRepository;
import com.example.clothingshop.domain.usecase.size.CreateSizeUseCase;
import com.example.clothingshop.ui.common.viewmodel.BaseViewModel;

public class CreateSizeViewModel extends BaseViewModel {

    private final CreateSizeUseCase createSizeUseCase;
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> createSuccess = new MutableLiveData<>();

    public CreateSizeViewModel(@NonNull Application application){
        super(application);
        SizeRepository repo = new SizeRepository(application);
        createSizeUseCase = new CreateSizeUseCase(repo);
    }

    public void createSize(String name){ updateLiveData(isLoading,true);
        createSizeUseCase.execute(name, new CreateSizeUseCase.UseCaseCallback<Void>() {
            @Override public void onSuccess(Void result) { updateLiveData(isLoading,false); updateLiveData(createSuccess,true);} @Override public void onError(String msg){ updateLiveData(isLoading,false); updateLiveData(errorMessage,msg);} }); }

    public LiveData<Boolean> getIsLoading(){return isLoading;}
    public LiveData<String> getErrorMessage(){ return errorMessage; }
    public LiveData<Boolean> getCreateSuccess(){ return createSuccess; }
} 