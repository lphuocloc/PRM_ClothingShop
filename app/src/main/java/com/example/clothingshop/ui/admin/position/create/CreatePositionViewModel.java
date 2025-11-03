package com.example.clothingshop.ui.admin.position.create;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.clothingshop.data.repository.PositionRepository;
import com.example.clothingshop.domain.usecase.position.CreatePositionUseCase;
import com.example.clothingshop.ui.common.viewmodel.BaseViewModel;

public class CreatePositionViewModel extends BaseViewModel {

    private final CreatePositionUseCase createPositionUseCase;
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> createSuccess = new MutableLiveData<>();

    public CreatePositionViewModel(@NonNull Application application) {
        super(application);
        PositionRepository repo = new PositionRepository(application);
        createPositionUseCase = new CreatePositionUseCase(repo);
    }

    public void createPosition(String name, String description) {
        updateLiveData(isLoading, true);
        createPositionUseCase.execute(name, description, new CreatePositionUseCase.UseCaseCallback<Void>() {
            @Override public void onSuccess(Void result) { updateLiveData(isLoading, false); updateLiveData(createSuccess, true); }
            @Override public void onError(String message) { updateLiveData(isLoading, false); updateLiveData(errorMessage, message); }
        });
    }

    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getErrorMessage() { return errorMessage; }
    public LiveData<Boolean> getCreateSuccess() { return createSuccess; }
} 