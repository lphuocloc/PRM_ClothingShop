package com.example.clothingshop.domain.usecase.employee;

import com.example.clothingshop.data.repository.EmployeeRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Employee;

public class DeleteEmployeeUseCase {
    private final EmployeeRepository employeeRepository;
    public DeleteEmployeeUseCase(EmployeeRepository repo){ this.employeeRepository = repo; }

    public void execute(String id, final UseCaseCallback<Void> callback){
        employeeRepository.getEmployeeById(id, new RepositoryCallback<Employee>() {
            @Override public void onSuccess(Employee emp){ if(emp==null){ callback.onError("Không tìm thấy nhân viên"); return; }
                employeeRepository.deleteEmployee(emp, new RepositoryCallback<Void>() {
                    @Override public void onSuccess(Void result){ callback.onSuccess(result);} @Override public void onError(String message){ callback.onError(message);} }); }
            @Override public void onError(String message){ callback.onError(message);} }); }
    public interface UseCaseCallback<T>{ void onSuccess(T result); void onError(String message);} } 