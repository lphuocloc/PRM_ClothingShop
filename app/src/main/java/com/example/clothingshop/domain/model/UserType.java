package com.example.clothingshop.domain.model;

/**
 * Enum định nghĩa các loại người dùng trong hệ thống
 */
public enum UserType {
    CUSTOMER("customer"),
    EMPLOYEE("employee"),
    ADMIN("admin");

    private final String value;

    UserType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static UserType fromValue(String value) {
        for (UserType type : values()) {
            if (type.value.equals(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Loại người dùng không hợp lệ: " + value);
    }
}