package com.example.clothingshop.domain.model;

/**
 * Enum định nghĩa các trạng thái người dùng trong hệ thống
 */
public enum UserStatus {
    ACTIVE("Active"),
    INACTIVE("Inactive"),
    SUSPENDED("Suspended"),
    LOCKED("Locked"),
    BANNED("Banned"),
    ON_LEAVE("On Leave"),      // Chỉ áp dụng cho Employee
    TERMINATED("Terminated");  // Chỉ áp dụng cho Employee

    private final String value;

    UserStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static UserStatus fromValue(String value) {
        for (UserStatus status : values()) {
            if (status.value.equals(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Trạng thái người dùng không hợp lệ: " + value);
    }
}