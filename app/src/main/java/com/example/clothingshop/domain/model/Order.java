package com.example.clothingshop.domain.model;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Embedded;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.util.Date;
import java.util.UUID;

@Entity(tableName = "Orders",
        foreignKeys = @ForeignKey(
                entity = Customer.class,
                parentColumns = "Id",
                childColumns = "CustomerId",
                onDelete = ForeignKey.CASCADE),
        indices = {@Index("CustomerId")})
public class Order {
    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "Id")
    private String id = "ord_"+ UUID.randomUUID().toString();

    @ColumnInfo(name = "RecipientName")
    private String recipientName;

    @ColumnInfo(name = "RecipientPhone")
    private String recipientPhone;

    @Embedded(prefix = "RecipientAddress_")
    private Address recipientAddress;

    @ColumnInfo(name = "OrderDate")
    private Date orderDate;

    @ColumnInfo(name = "Status")
    private String status;

    @Embedded(prefix = "TotalAmount_")
    private Money totalAmount;

    @ColumnInfo(name = "PaymentMethod")
    private String paymentMethod;

    @ColumnInfo(name = "PaymentStatus")
    private String paymentStatus;

    @ColumnInfo(name = "CustomerId")
    private String customerId;

    @ColumnInfo(name = "CreatedOnUtc")
    private Date createdOn;

    @ColumnInfo(name = "ModifiedOnUtc")
    private Date modifiedOn;

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getRecipientName() { return recipientName; }
    public void setRecipientName(String recipientName) { this.recipientName = recipientName; }

    public String getRecipientPhone() { return recipientPhone; }
    public void setRecipientPhone(String recipientPhone) { this.recipientPhone = recipientPhone; }

    public Address getRecipientAddress() { return recipientAddress; }
    public void setRecipientAddress(Address recipientAddress) { this.recipientAddress = recipientAddress; }

    public Date getOrderDate() { return orderDate; }
    public void setOrderDate(Date orderDate) { this.orderDate = orderDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Money getTotalAmount() { return totalAmount; }
    public void setTotalAmount(Money totalAmount) { this.totalAmount = totalAmount; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }

    public Date getCreatedOn() { return createdOn; }
    public void setCreatedOn(Date createdOn) { this.createdOn = createdOn; }

    public Date getModifiedOn() { return modifiedOn; }
    public void setModifiedOn(Date modifiedOn) { this.modifiedOn = modifiedOn; }
}