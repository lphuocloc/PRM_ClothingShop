package com.example.clothingshop.domain.model;

import androidx.room.ColumnInfo;
import androidx.room.Ignore;

public class Address {
    @ColumnInfo(name = "HouseNumber")
    private String houseNumber;

    @ColumnInfo(name = "Street")
    private String street;

    @ColumnInfo(name = "Ward")
    private String ward;

    @ColumnInfo(name = "Districts")
    private String district;

    @ColumnInfo(name = "City")
    private String city;

    public Address() {}

    @Ignore
    public Address(String houseNumber, String street, String ward, String district, String city) {
        this.houseNumber = houseNumber;
        this.street = street;
        this.ward = ward;
        this.district = district;
        this.city = city;
    }

    // Getters and Setters
    public String getHouseNumber() { return houseNumber; }
    public void setHouseNumber(String houseNumber) { this.houseNumber = houseNumber; }

    public String getStreet() { return street; }
    public void setStreet(String street) { this.street = street; }

    public String getWard() { return ward; }
    public void setWard(String ward) { this.ward = ward; }

    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    
    // Thêm các phương thức mới
    public String getAddressLine1() {
        return houseNumber + ", " + street;
    }
    
    public String getAddressLine2() {
        return ward;
    }
    
    public String getState() {
        return district;
    }

    @Override
    public String toString() {
        return houseNumber + ", " + street + ", " + ward + ", " + district + ", " + city;
    }
}