package com.example.clothingshop.data.database;

import androidx.room.TypeConverter;

import com.example.clothingshop.domain.model.UserStatus;
import com.example.clothingshop.domain.model.UserType;

import java.math.BigDecimal;
import java.util.Date;

public class Converters {
    @TypeConverter
    public static Date fromTimestamp(Long value) {
        return value == null ? null : new Date(value);
    }

    @TypeConverter
    public static Long dateToTimestamp(Date date) {
        return date == null ? null : date.getTime();
    }

    @TypeConverter
    public static String fromEnum(Enum<?> value) {
        return value == null ? null : value.name();
    }

    @TypeConverter
    public static String fromBigDecimal(BigDecimal value) {
        return value == null ? null : value.toString();
    }

    @TypeConverter
    public static BigDecimal toBigDecimal(String value) {
        return value == null ? null : new BigDecimal(value);
    }

    @TypeConverter
    public static String fromUserType(UserType userType) {
        return userType == null ? null : userType.getValue();
    }

    @TypeConverter
    public static UserType toUserType(String value) {
        return value == null ? null : UserType.fromValue(value);
    }

    @TypeConverter
    public static String fromUserStatus(UserStatus userStatus) {
        return userStatus == null ? null : userStatus.getValue();
    }

    @TypeConverter
    public static UserStatus toUserStatus(String value) {
        return value == null ? null : UserStatus.fromValue(value);
    }
}