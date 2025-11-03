package com.example.clothingshop.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.clothingshop.domain.model.Identity;

import java.util.List;

@Dao
public interface IdentityDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Identity identity);

    @Update
    void update(Identity identity);

    @Delete
    void delete(Identity identity);

    @Query("SELECT * FROM Identities WHERE Id = :id")
    Identity getIdentityById(String id);

    @Query("SELECT * FROM Identities WHERE Email = :email")
    Identity getIdentityByEmail(String email);

    @Query("SELECT * FROM Identities WHERE Username = :username")
    Identity getIdentityByUsername(String username);

    @Query("SELECT * FROM Identities WHERE Email = :email OR Username = :username")
    Identity getIdentityByEmailOrUsername(String email, String username);

    @Query("SELECT * FROM Identities WHERE PhoneNumber = :phoneNumber")
    Identity getIdentityByPhoneNumber(String phoneNumber);

    @Query("SELECT * FROM Identities WHERE UserType = :userType")
    List<Identity> getIdentitiesByUserType(String userType);

    @Query("SELECT COUNT(*) FROM Identities WHERE Email = :email")
    int countByEmail(String email);

    @Query("SELECT COUNT(*) FROM Identities WHERE Username = :username")
    int countByUsername(String username);

    @Query("SELECT COUNT(*) FROM Identities WHERE PhoneNumber = :phoneNumber")
    int countByPhoneNumber(String phoneNumber);

    @Query("SELECT * FROM Identities")
    List<Identity> getAllIdentities();

    @Query("UPDATE Identities SET Status = :status WHERE Id = :id")
    void updateStatus(String id, String status);

    @Query("UPDATE Identities SET Password = :newPassword WHERE Id = :id")
    void updatePassword(String id, String newPassword);

    @Query("UPDATE Identities SET FailedLoginAttempts = FailedLoginAttempts + 1 WHERE Id = :id")
    void incrementFailedLoginAttempts(String id);

    @Query("UPDATE Identities SET FailedLoginAttempts = 0 WHERE Id = :id")
    void resetFailedLoginAttempts(String id);

    @Query("UPDATE Identities SET LastLoginUtc = CURRENT_TIMESTAMP WHERE Id = :id")
    void updateLastLogin(String id);
} 