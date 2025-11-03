package com.example.clothingshop.ui.admin.attribute.size.list;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.clothingshop.data.repository.SizeRepository;
import com.example.clothingshop.domain.model.Size;
import com.example.clothingshop.domain.usecase.size.DeleteSizeUseCase;
import com.example.clothingshop.domain.usecase.size.GetAllSizesUseCase;
import com.example.clothingshop.ui.common.viewmodel.BaseViewModel;

import java.util.List;

public class SizeManagementViewModel extends BaseViewModel {

    private final GetAllSizesUseCase getAllSizesUseCase;
    private final DeleteSizeUseCase deleteSizeUseCase;

    private final MutableLiveData<List<Size>> sizes = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    public SizeManagementViewModel(@NonNull Application application){
        super(application);
        SizeRepository repo = new SizeRepository(application);
        getAllSizesUseCase = new GetAllSizesUseCase(repo);
        deleteSizeUseCase = new DeleteSizeUseCase(repo);
        loadSizes();
    }

    public void loadSizes(){
        updateLiveData(isLoading,true);
        getAllSizesUseCase.execute(new GetAllSizesUseCase.UseCaseCallback<List<Size>>() {
            @Override
            public void onSuccess(List<Size> result) {
                updateLiveData(sizes, result);
                updateLiveData(isLoading,false);
            }

            @Override
            public void onError(String message) {
                updateLiveData(errorMessage, message);
                updateLiveData(isLoading,false);
            }
        });
    }

    public void deleteSize(String id){
        updateLiveData(isLoading,true);
        deleteSizeUseCase.execute(id, new DeleteSizeUseCase.UseCaseCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                loadSizes();
            }

            @Override
            public void onError(String message) {
                updateLiveData(errorMessage, message);
                updateLiveData(isLoading,false);
            }
        });
    }

    public LiveData<List<Size>> getSizes(){
        return sizes;
    }

    public LiveData<Boolean> getIsLoading(){
        return isLoading;
    }

    public LiveData<String> getErrorMessage(){
        return errorMessage;
    }
} 