package com.example.clothingshop.domain.model;

/**
 * Kết quả đăng nhập, chứa thông tin người dùng sau khi đăng nhập thành công
 */
public class LoginResult {
    private String userId;
    private UserType userType; // customer, employee, admin
    private Customer customer;
    private Employee employee;
    private Admin admin;
    private Identity identity;

    // Getters và Setters
    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public UserType getUserType() {
        return userType;
    }

    public void setUserType(UserType userType) {
        this.userType = userType;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    public Admin getAdmin() {
        return admin;
    }

    public void setAdmin(Admin admin) {
        this.admin = admin;
    }

    public Identity getIdentity() {
        return identity;
    }

    public void setIdentity(Identity identity) {
        this.identity = identity;
    }

    /**
     * Lấy tên người dùng hiển thị
     * @return Tên người dùng
     */
    public String getDisplayName() {
        if (customer != null) {
            return customer.getFullName();
        } else if (employee != null) {
            return employee.getFullName();
        } else if (admin != null) {
            return admin.getFullName();
        }
        return "";
    }

    /**
     * Kiểm tra xem kết quả đăng nhập có thành công không
     * @return true nếu đăng nhập thành công
     */
    public boolean isSuccessful() {
        return userId != null && !userId.isEmpty() && userType != null;
    }
}