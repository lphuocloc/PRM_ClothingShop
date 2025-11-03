package com.example.clothingshop.domain.model;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.util.Date;
import java.util.UUID;

@Entity(tableName = "Products",
        foreignKeys = @ForeignKey(
                entity = Category.class,
                parentColumns = "Id",
                childColumns = "CategoryId",
                onDelete = ForeignKey.CASCADE),
        indices = {@Index("CategoryId")})
public class Product {
    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "Id")
    private String id = "p_"+ UUID.randomUUID().toString();

    @ColumnInfo(name = "Name")
    private String name;

    @ColumnInfo(name = "Description")
    private String description;

    @ColumnInfo(name = "Status")
    private String status;

    @ColumnInfo(name = "ImageUrl")
    private String imageUrl;

    @ColumnInfo(name = "BrandId")
    private String brandId;

    @ColumnInfo(name = "CategoryId")
    private String categoryId;

    @ColumnInfo(name = "CreatedOnUtc")
    private Date createdOn;

    @ColumnInfo(name = "ModifiedOnUtc")
    private Date modifiedOn;

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getBrandId() { return brandId; }
    public void setBrandId(String brandId) { this.brandId = brandId; }

    public String getCategoryId() { return categoryId; }
    public void setCategoryId(String categoryId) { this.categoryId = categoryId; }

    public Date getCreatedOn() { return createdOn; }
    public void setCreatedOn(Date createdOn) { this.createdOn = createdOn; }

    public Date getModifiedOn() { return modifiedOn; }
    public void setModifiedOn(Date modifiedOn) { this.modifiedOn = modifiedOn; }
}