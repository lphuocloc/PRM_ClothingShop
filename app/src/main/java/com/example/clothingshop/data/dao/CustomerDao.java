package com.example.clothingshop.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.clothingshop.domain.model.Customer;

import java.util.List;

@Dao
public interface CustomerDao {
    @Query("SELECT * FROM CustomerProfiles")
    List<Customer> getAllCustomers();

    @Query("SELECT * FROM CustomerProfiles WHERE Id = :id")
    Customer getCustomerById(String id);

    @Query("SELECT * FROM CustomerProfiles WHERE IdentityId = :identityId")
    Customer getCustomerByIdentityId(String identityId);

    @Insert
    void insert(Customer customer);

    @Update
    void update(Customer customer);

    @Delete
    void delete(Customer customer);
}