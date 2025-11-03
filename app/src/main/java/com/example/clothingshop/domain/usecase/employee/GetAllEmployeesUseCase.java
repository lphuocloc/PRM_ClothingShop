package com.example.clothingshop.domain.usecase.employee;

import com.example.clothingshop.data.repository.EmployeeRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Employee;

import java.util.List;

public class GetAllEmployeesUseCase {

    private final EmployeeRepository employeeRepository;
    public GetAllEmployeesUseCase(EmployeeRepository repo){ this.employeeRepository = repo; }

    public void execute(final UseCaseCallback<List<Employee>> callback){
        employeeRepository.getAllEmployees(new RepositoryCallback<List<Employee>>() {
            @Override public void onSuccess(List<Employee> result){ callback.onSuccess(result);} @Override public void onError(String message){ callback.onError(message);} });
    }

    public interface UseCaseCallback<T>{ void onSuccess(T result); void onError(String message);} } 