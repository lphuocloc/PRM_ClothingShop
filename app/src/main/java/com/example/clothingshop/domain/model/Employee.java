package com.example.clothingshop.domain.model;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.util.Date;
import java.util.UUID;

@Entity(tableName = "EmployeeProfiles",
        foreignKeys = @ForeignKey(
                entity = Position.class,
                parentColumns = "Id",
                childColumns = "PositionId",
                onDelete = ForeignKey.CASCADE),
        indices = {@Index("PositionId")})
public class Employee {
    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "Id")
    private String id = "emp_"+ UUID.randomUUID().toString();

    @ColumnInfo(name = "PositionId")
    private String positionId;

    @ColumnInfo(name = "FirstName")
    private String firstName;

    @ColumnInfo(name = "LastName")
    private String lastName;

    @ColumnInfo(name = "Status")
    private String status;

    @ColumnInfo(name = "Gender")
    private String gender;

    @ColumnInfo(name = "CreatedOnUtc")
    private Date createdOn;

    @ColumnInfo(name = "ModifiedOnUtc")
    private Date modifiedOn;

    @ColumnInfo(name = "IdentityId")
    private String identityId;

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getPositionId() { return positionId; }
    public void setPositionId(String positionId) { this.positionId = positionId; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public Date getCreatedOn() { return createdOn; }
    public void setCreatedOn(Date createdOn) { this.createdOn = createdOn; }

    public Date getModifiedOn() { return modifiedOn; }
    public void setModifiedOn(Date modifiedOn) { this.modifiedOn = modifiedOn; }

    public String getIdentityId() { return identityId; }
    public void setIdentityId(String identityId) { this.identityId = identityId; }

    public String getFullName() {
        return firstName + " " + lastName;
    }
}