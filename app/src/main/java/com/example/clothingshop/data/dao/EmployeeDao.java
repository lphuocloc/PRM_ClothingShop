package com.example.clothingshop.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.clothingshop.domain.model.Employee;

import java.util.List;

@Dao
public interface EmployeeDao {
    @Query("SELECT * FROM EmployeeProfiles")
    List<Employee> getAllEmployees();

    @Query("SELECT * FROM EmployeeProfiles WHERE Id = :id")
    Employee getEmployeeById(String id);

    @Query("SELECT * FROM EmployeeProfiles WHERE IdentityId = :identityId")
    Employee getEmployeeByIdentityId(String identityId);

    @Query("SELECT * FROM EmployeeProfiles WHERE PositionId = :positionId")
    List<Employee> getEmployeesByPosition(String positionId);

    @Insert
    void insert(Employee employee);

    @Update
    void update(Employee employee);

    @Delete
    void delete(Employee employee);
}