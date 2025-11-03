package com.example.clothingshop.domain.usecase.employee;

import com.example.clothingshop.data.repository.EmployeeRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Employee;

public class GetEmployeeByIdUseCase {
    private final EmployeeRepository employeeRepository;
    public GetEmployeeByIdUseCase(EmployeeRepository repo){ this.employeeRepository=repo; }

    public void execute(String id, final UseCaseCallback<Employee> callback){
        employeeRepository.getEmployeeById(id, new RepositoryCallback<Employee>() {
            @Override public void onSuccess(Employee result){ callback.onSuccess(result);} @Override public void onError(String message){ callback.onError(message);} }); }

    public interface UseCaseCallback<T>{ void onSuccess(T result); void onError(String message);} } 