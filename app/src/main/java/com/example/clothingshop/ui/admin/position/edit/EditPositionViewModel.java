package com.example.clothingshop.ui.admin.position.edit;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.clothingshop.data.repository.PositionRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Position;
import com.example.clothingshop.domain.usecase.position.UpdatePositionUseCase;
import com.example.clothingshop.ui.common.viewmodel.BaseViewModel;

public class EditPositionViewModel extends BaseViewModel {

    private final UpdatePositionUseCase updatePositionUseCase;
    private final PositionRepository positionRepository;

    private final MutableLiveData<Position> position = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> updateSuccess = new MutableLiveData<>();

    private final String positionId;

    public EditPositionViewModel(@NonNull Application application, String positionId) {
        super(application);
        this.positionId = positionId;
        positionRepository = new PositionRepository(application);
        updatePositionUseCase = new UpdatePositionUseCase(positionRepository);
        loadPositionDetails();
    }

    private void loadPositionDetails(){
        positionRepository.getPositionById(positionId, new RepositoryCallback<Position>() {
            @Override public void onSuccess(Position result) { updateLiveData(position, result); }
            @Override public void onError(String message) { updateLiveData(errorMessage, message);} });
    }

    public void updatePosition(String id, String name, String description){ updateLiveData(isLoading,true);
        updatePositionUseCase.execute(id, name, description, new UpdatePositionUseCase.UseCaseCallback<Void>() {
            @Override public void onSuccess(Void result) { updateLiveData(isLoading,false); updateLiveData(updateSuccess,true); }
            @Override public void onError(String message) { updateLiveData(isLoading,false); updateLiveData(errorMessage,message); }
        }); }

    public LiveData<Position> getPosition(){ return position; }
    public LiveData<Boolean> getIsLoading(){ return isLoading; }
    public LiveData<String> getErrorMessage(){ return errorMessage; }
    public LiveData<Boolean> getUpdateSuccess(){ return updateSuccess; }

    public static class Factory implements ViewModelProvider.Factory {
        private final Application app; private final String positionId;
        public Factory(Application app, String positionId){ this.app=app; this.positionId=positionId; }
        @NonNull @Override public <T extends ViewModel> T create(@NonNull Class<T> modelClass) { return (T) new EditPositionViewModel(app, positionId); }
    }
} 