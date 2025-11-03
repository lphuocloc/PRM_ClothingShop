package com.example.clothingshop.ui.admin.attribute.color.list;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.clothingshop.data.repository.ColorRepository;
import com.example.clothingshop.domain.model.Color;
import com.example.clothingshop.domain.usecase.color.DeleteColorUseCase;
import com.example.clothingshop.domain.usecase.color.GetAllColorsUseCase;
import com.example.clothingshop.ui.common.viewmodel.BaseViewModel;

import java.util.List;

public class ColorManagementViewModel extends BaseViewModel {

    private final GetAllColorsUseCase getAllColorsUseCase;
    private final DeleteColorUseCase deleteColorUseCase;

    private final MutableLiveData<List<Color>> colors = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    public ColorManagementViewModel(@NonNull Application application) {
        super(application);
        ColorRepository repo = new ColorRepository(application);
        getAllColorsUseCase = new GetAllColorsUseCase(repo);
        deleteColorUseCase = new DeleteColorUseCase(repo);
        loadColors();
    }

    public void loadColors(){ updateLiveData(isLoading,true);
        getAllColorsUseCase.execute(new GetAllColorsUseCase.UseCaseCallback<List<Color>>() {
            @Override public void onSuccess(List<Color> result) { updateLiveData(colors,result); updateLiveData(isLoading,false);} @Override public void onError(String message) { updateLiveData(errorMessage,message); updateLiveData(isLoading,false);} }); }

    public void deleteColor(String id){ updateLiveData(isLoading,true);
        deleteColorUseCase.execute(id, new DeleteColorUseCase.UseCaseCallback<Void>() {
            @Override public void onSuccess(Void result) { loadColors(); }
            @Override public void onError(String message) { updateLiveData(errorMessage,message); updateLiveData(isLoading,false);} }); }

    public LiveData<List<Color>> getColors(){ return colors; }
    public LiveData<Boolean> getIsLoading(){ return isLoading; }
    public LiveData<String> getErrorMessage(){ return errorMessage; }
} 