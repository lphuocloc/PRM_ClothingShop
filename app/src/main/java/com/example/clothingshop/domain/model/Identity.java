package com.example.clothingshop.domain.model;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.util.Date;
import java.util.UUID;

/**
 * Đối tượng Identity quản lý thông tin đăng nhập của người dùng
 * Mỗi Customer, Employee, Admin sẽ liên kết với một Identity
 */
@Entity(tableName = "Identities")
public class Identity {

    public static final String CUSTOMER = "customer";
    public static final String EMPLOYEE = "employee";
    public static final String ADMIN = "admin";

    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "Id")
    private String id = "identity_"+ UUID.randomUUID().toString();

    @ColumnInfo(name = "Email", index = true)
    private String email;

    @ColumnInfo(name = "Username", index = true)
    private String username;

    @ColumnInfo(name = "Password")
    private String password;

    @ColumnInfo(name = "PhoneNumber")
    private String phoneNumber;

    @ColumnInfo(name = "UserType")
    private UserType userType; // customer, employee, admin

    @ColumnInfo(name = "Status")
    private String status; // Active, Inactive, Locked, Banned

    @ColumnInfo(name = "CreatedOnUtc")
    private Date createdOn;

    @ColumnInfo(name = "ModifiedOnUtc")
    private Date modifiedOn;

    @ColumnInfo(name = "LastLoginUtc")
    private Date lastLogin;

    @ColumnInfo(name = "FailedLoginAttempts")
    private int failedLoginAttempts;
    
    // Token không được lưu trong database, chỉ dùng trong quá trình xác thực
    private String token;

    // Getters and Setters
    @NonNull
    public String getId() { 
        return id; 
    }
    
    public void setId(@NonNull String id) { 
        this.id = id; 
    }

    public String getEmail() { 
        return email; 
    }
    
    public void setEmail(String email) { 
        this.email = email; 
    }

    public String getUsername() { 
        return username; 
    }
    
    public void setUsername(String username) { 
        this.username = username; 
    }

    public String getPassword() { 
        return password; 
    }
    
    public void setPassword(String password) { 
        this.password = password; 
    }

    public String getPhoneNumber() { 
        return phoneNumber; 
    }
    
    public void setPhoneNumber(String phoneNumber) { 
        this.phoneNumber = phoneNumber; 
    }

    public UserType getUserType() {
        return userType; 
    }
    
    public void setUserType(UserType userType) {
        this.userType = userType; 
    }

    public String getStatus() { 
        return status; 
    }
    
    public void setStatus(String status) { 
        this.status = status; 
    }

    public Date getCreatedOn() { 
        return createdOn; 
    }
    
    public void setCreatedOn(Date createdOn) { 
        this.createdOn = createdOn; 
    }

    public Date getModifiedOn() { 
        return modifiedOn; 
    }
    
    public void setModifiedOn(Date modifiedOn) { 
        this.modifiedOn = modifiedOn; 
    }

    public Date getLastLogin() { 
        return lastLogin; 
    }
    
    public void setLastLogin(Date lastLogin) { 
        this.lastLogin = lastLogin; 
    }

    public int getFailedLoginAttempts() { 
        return failedLoginAttempts; 
    }
    
    public void setFailedLoginAttempts(int failedLoginAttempts) { 
        this.failedLoginAttempts = failedLoginAttempts; 
    }
    
    /**
     * Lấy token xác thực
     * @return token xác thực
     */
    public String getToken() {
        // Trong môi trường thực tế, token sẽ được tạo và quản lý bởi hệ thống xác thực
        // Ở đây chúng ta giả lập một token đơn giản
        if (token == null) {
            token = "auth_token_" + UUID.randomUUID().toString();
        }
        return token;
    }
    
    /**
     * Đặt token xác thực
     * @param token token xác thực
     */
    public void setToken(String token) {
        this.token = token;
    }

    /**
     * Tăng số lần đăng nhập thất bại
     */
    public void incrementFailedLoginAttempts() {
        this.failedLoginAttempts++;
    }

    /**
     * Reset số lần đăng nhập thất bại
     */
    public void resetFailedLoginAttempts() {
        this.failedLoginAttempts = 0;
    }

    /**
     * Cập nhật thời gian đăng nhập cuối
     */
    public void updateLastLogin() {
        this.lastLogin = new Date();
    }
}