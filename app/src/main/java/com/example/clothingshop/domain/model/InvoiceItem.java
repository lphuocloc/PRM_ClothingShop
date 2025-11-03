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

@Entity(tableName = "InvoiceItems",
        foreignKeys = {
                @ForeignKey(
                        entity = Invoice.class,
                        parentColumns = "Id",
                        childColumns = "InvoiceId",
                        onDelete = ForeignKey.CASCADE),
                @ForeignKey(
                        entity = ProductVariant.class,
                        parentColumns = "Id",
                        childColumns = "ProductVariantId",
                        onDelete = ForeignKey.CASCADE)
        },
        indices = {
                @Index("InvoiceId"),
                @Index("ProductVariantId")
        })
public class InvoiceItem {
    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "Id")
    private String id = "ii_"+ UUID.randomUUID().toString();

    @ColumnInfo(name = "Quantity")
    private int quantity;

    @Embedded(prefix = "UnitPrice_")
    private Money unitPrice;

    @Embedded(prefix = "TotalPrice_")
    private Money totalPrice;

    @ColumnInfo(name = "InvoiceId")
    private String invoiceId;

    @ColumnInfo(name = "ProductVariantId")
    private String productVariantId;

    @ColumnInfo(name = "CreatedOnUtc")
    private Date createdOn;

    @Ignore
    private ProductVariant variant;

    @Ignore
    private Product product;

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public Money getUnitPrice() { return unitPrice; }
    public void setUnitPrice(Money unitPrice) { this.unitPrice = unitPrice; }

    public Money getTotalPrice() { return totalPrice; }
    public void setTotalPrice(Money totalPrice) { this.totalPrice = totalPrice; }

    public String getInvoiceId() { return invoiceId; }
    public void setInvoiceId(String invoiceId) { this.invoiceId = invoiceId; }

    public String getProductVariantId() { return productVariantId; }
    public void setProductVariantId(String productVariantId) { this.productVariantId = productVariantId; }

    public Date getCreatedOn() { return createdOn; }
    public void setCreatedOn(Date createdOn) { this.createdOn = createdOn; }

    public ProductVariant getVariant() { return variant; }
    public void setVariant(ProductVariant variant) { this.variant = variant; }

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }
}