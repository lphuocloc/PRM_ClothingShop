package com.example.clothingshop.domain.usecase.employee;

import com.example.clothingshop.data.repository.EmployeeRepository;
import com.example.clothingshop.data.repository.PositionRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Employee;
import com.example.clothingshop.domain.model.Position;
import com.example.clothingshop.domain.model.UserStatus;

import java.util.Date;

public class CreateEmployeeUseCase {
    private final EmployeeRepository employeeRepository;
    private final PositionRepository positionRepository;

    public CreateEmployeeUseCase(EmployeeRepository employeeRepository, PositionRepository positionRepository){
        this.employeeRepository = employeeRepository; this.positionRepository = positionRepository;
    }

    public void execute(String positionId, String firstName, String lastName, String gender, UserStatus status, final UseCaseCallback<Void> callback){
        if(positionId==null||positionId.trim().isEmpty()){ callback.onError("Chưa chọn vị trí"); return; }
        positionRepository.getPositionById(positionId, new RepositoryCallback<Position>() {
            @Override public void onSuccess(Position p){ if(p==null){ callback.onError("Không tìm thấy vị trí"); return;} 
                Employee emp = new Employee();
                emp.setPositionId(positionId);
                emp.setFirstName(firstName);
                emp.setLastName(lastName);
                emp.setGender(gender);
                emp.setStatus(status.getValue());
                emp.setCreatedOn(new Date());
                employeeRepository.insertEmployee(emp, new RepositoryCallback<Void>() {
                    @Override public void onSuccess(Void result){ callback.onSuccess(result); }
                    @Override public void onError(String message){ callback.onError(message);} });
            }
            @Override public void onError(String message){ callback.onError(message);} });
    }

    public interface UseCaseCallback<T>{ void onSuccess(T result); void onError(String message);} } 