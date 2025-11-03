package com.example.clothingshop.domain.model;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Embedded;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.util.Date;
import java.util.UUID;

@Entity(tableName = "ProductVariants",
        foreignKeys = {
                @ForeignKey(
                        entity = Product.class,
                        parentColumns = "Id",
                        childColumns = "ProductId",
                        onDelete = ForeignKey.CASCADE),
                @ForeignKey(
                        entity = Color.class,
                        parentColumns = "Id",
                        childColumns = "ColorId",
                        onDelete = ForeignKey.CASCADE),
                @ForeignKey(
                        entity = Size.class,
                        parentColumns = "Id",
                        childColumns = "SizeId",
                        onDelete = ForeignKey.CASCADE)
        },
        indices = {
                @Index("ProductId"),
                @Index("ColorId"),
                @Index("SizeId")
        })
public class ProductVariant {
    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "Id")
    private String id = "pv_"+ UUID.randomUUID().toString();

    @Embedded(prefix = "Price_")
    private Money price;

    @ColumnInfo(name = "Status")
    private String status;

    @ColumnInfo(name = "QuantityInStock")
    private int quantityInStock;

    @ColumnInfo(name = "ProductId")
    private String productId;

    @ColumnInfo(name = "ColorId")
    private String colorId;

    @ColumnInfo(name = "SizeId")
    private String sizeId;
    
    @ColumnInfo(name = "ImageUrl")
    private String imageUrl;

    @ColumnInfo(name = "CreatedOnUtc")
    private Date createdOn;

    @ColumnInfo(name = "ModifiedOnUtc")
    private Date modifiedOn;
    
    // Các trường không được lưu trong cơ sở dữ liệu
    @Ignore
    private Color color;
    
    @Ignore
    private Size size;

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public Money getPrice() { return price; }
    public void setPrice(Money price) { this.price = price; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getQuantityInStock() { return quantityInStock; }
    public void setQuantityInStock(int quantityInStock) { this.quantityInStock = quantityInStock; }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getColorId() { return colorId; }
    public void setColorId(String colorId) { this.colorId = colorId; }

    public String getSizeId() { return sizeId; }
    public void setSizeId(String sizeId) { this.sizeId = sizeId; }
    
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public Date getCreatedOn() { return createdOn; }
    public void setCreatedOn(Date createdOn) { this.createdOn = createdOn; }

    public Date getModifiedOn() { return modifiedOn; }
    public void setModifiedOn(Date modifiedOn) { this.modifiedOn = modifiedOn; }
    
    // Getters và setters cho các trường không được lưu trong cơ sở dữ liệu
    public Color getColor() { return color; }
    public void setColor(Color color) { this.color = color; }
    
    public Size getSize() { return size; }
    public void setSize(Size size) { this.size = size; }
    
    // Phương thức tiện ích
    public String getColorName() {
        return color != null ? color.getName() : "N/A";
    }
    
    public String getSizeName() {
        return size != null ? size.getName() : "N/A";
    }
}