package com.example.clothingshop.ui.admin.employee.list;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.clothingshop.data.repository.EmployeeRepository;
import com.example.clothingshop.domain.model.Employee;
import com.example.clothingshop.domain.usecase.employee.DeleteEmployeeUseCase;
import com.example.clothingshop.domain.usecase.employee.GetAllEmployeesUseCase;
import com.example.clothingshop.ui.common.viewmodel.BaseViewModel;

import java.util.List;

public class EmployeeManagementViewModel extends BaseViewModel {

    private final GetAllEmployeesUseCase getAllEmployeesUseCase;
    private final DeleteEmployeeUseCase deleteEmployeeUseCase;

    private final MutableLiveData<List<Employee>> employees = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    public EmployeeManagementViewModel(@NonNull Application application){
        super(application);
        EmployeeRepository repo = new EmployeeRepository(application);
        getAllEmployeesUseCase = new GetAllEmployeesUseCase(repo);
        deleteEmployeeUseCase = new DeleteEmployeeUseCase(repo);
        loadEmployees();
    }

    public void loadEmployees(){
        updateLiveData(isLoading,true);
        getAllEmployeesUseCase.execute(new GetAllEmployeesUseCase.UseCaseCallback<List<Employee>>() {
            @Override
            public void onSuccess(List<Employee> result) {
                updateLiveData(employees,result);
                updateLiveData(isLoading,false);
            }
            @Override
            public void onError(String message) {
                updateLiveData(errorMessage,message);
                updateLiveData(isLoading,false);
            }
        });
    }

    public void deleteEmployee(String id){
        updateLiveData(isLoading,true);
        deleteEmployeeUseCase.execute(id, new DeleteEmployeeUseCase.UseCaseCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                loadEmployees();
            }
            @Override
            public void onError(String message) {
                updateLiveData(errorMessage,message);
                updateLiveData(isLoading,false);
            }
        });
    }

    public LiveData<List<Employee>> getEmployees(){
        return employees;
    }
    public LiveData<Boolean> getIsLoading(){
        return isLoading;
    }
    public LiveData<String> getErrorMessage(){
        return errorMessage;
    }
} 