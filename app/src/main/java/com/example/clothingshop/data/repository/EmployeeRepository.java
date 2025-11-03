package com.example.clothingshop.data.repository;

import android.content.Context;

import com.example.clothingshop.data.dao.EmployeeDao;
import com.example.clothingshop.data.database.ClothingDatabase;
import com.example.clothingshop.data.database.DatabaseProvider;
import com.example.clothingshop.domain.model.Employee;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class EmployeeRepository {
    private final EmployeeDao employeeDao;
    private final Executor executor;

    public EmployeeRepository(Context context) {
        ClothingDatabase database = DatabaseProvider.getInstance(context);
        employeeDao = database.employeeDao();
        executor = Executors.newSingleThreadExecutor();
    }

    public void getAllEmployees(RepositoryCallback<List<Employee>> callback) {
        executor.execute(() -> {
            try {
                List<Employee> employees = employeeDao.getAllEmployees();
                callback.onSuccess(employees);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void getEmployeeById(String id, RepositoryCallback<Employee> callback) {
        executor.execute(() -> {
            try {
                Employee employee = employeeDao.getEmployeeById(id);
                callback.onSuccess(employee);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void getEmployeeByIdentityId(String identityId, RepositoryCallback<Employee> callback) {
        executor.execute(() -> {
            try {
                Employee employee = employeeDao.getEmployeeByIdentityId(identityId);
                callback.onSuccess(employee);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void getEmployeesByPosition(String positionId, RepositoryCallback<List<Employee>> callback) {
        executor.execute(() -> {
            try {
                List<Employee> employees = employeeDao.getEmployeesByPosition(positionId);
                callback.onSuccess(employees);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void insertEmployee(Employee employee, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                if (employee.getId() == null) {
                    employee.setId(UUID.randomUUID().toString());
                }
                employeeDao.insert(employee);
                callback.onSuccess(null);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void updateEmployee(Employee employee, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                employeeDao.update(employee);
                callback.onSuccess(null);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void deleteEmployee(Employee employee, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                employeeDao.delete(employee);
                callback.onSuccess(null);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }
}