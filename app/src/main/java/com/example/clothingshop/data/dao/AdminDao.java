package com.example.clothingshop.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.clothingshop.domain.model.Admin;

import java.util.List;

@Dao
public interface AdminDao {
    @Query("SELECT * FROM AdminProfiles")
    List<Admin> getAllAdmins();

    @Query("SELECT * FROM AdminProfiles WHERE Id = :id")
    Admin getAdminById(String id);

    @Query("SELECT * FROM AdminProfiles WHERE IdentityId = :identityId")
    Admin getAdminByIdentityId(String identityId);

    @Insert
    void insert(Admin admin);

    @Update
    void update(Admin admin);

    @Delete
    void delete(Admin admin);
}