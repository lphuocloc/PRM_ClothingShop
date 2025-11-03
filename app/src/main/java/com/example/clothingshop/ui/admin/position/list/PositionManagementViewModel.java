package com.example.clothingshop.ui.admin.position.list;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.clothingshop.data.repository.PositionRepository;
import com.example.clothingshop.data.repository.EmployeeRepository;
import com.example.clothingshop.domain.model.Position;
import com.example.clothingshop.domain.usecase.position.DeletePositionUseCase;
import com.example.clothingshop.domain.usecase.position.GetAllPositionsUseCase;
import com.example.clothingshop.ui.common.viewmodel.BaseViewModel;

import java.util.List;

public class PositionManagementViewModel extends BaseViewModel {

    private final GetAllPositionsUseCase getAllPositionsUseCase;
    private final DeletePositionUseCase deletePositionUseCase;

    private final MutableLiveData<List<Position>> positions = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    public PositionManagementViewModel(@NonNull Application application){
        super(application);
        PositionRepository positionRepository = new PositionRepository(application);
        EmployeeRepository employeeRepository = new EmployeeRepository(application);

        // Khởi tạo các use-case chỉ một lần với đủ tham số cần thiết
        getAllPositionsUseCase = new GetAllPositionsUseCase(positionRepository, employeeRepository);
        deletePositionUseCase = new DeletePositionUseCase(positionRepository);

        loadPositions();
    }

    public void loadPositions(){
        updateLiveData(isLoading,true);
        getAllPositionsUseCase.execute(new GetAllPositionsUseCase.UseCaseCallback<List<Position>>() {
            @Override
            public void onSuccess(List<Position> result) {
                updateLiveData(positions,result);
                updateLiveData(isLoading,false);
            }
            @Override
            public void onError(String message) {
                updateLiveData(errorMessage,message);
                updateLiveData(isLoading,false);
            }
        });
    }

    public void deletePosition(String id){
        updateLiveData(isLoading,true);
        deletePositionUseCase.execute(id, new DeletePositionUseCase.UseCaseCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                loadPositions();
            }
            @Override
            public void onError(String message) {
                updateLiveData(errorMessage,message);
                updateLiveData(isLoading,false);
            }
        });
    }

    public LiveData<List<Position>> getPositions(){
        return positions;
    }
    public LiveData<Boolean> getIsLoading(){
        return isLoading;
    }
    public LiveData<String> getErrorMessage(){
        return errorMessage;
    }
} 