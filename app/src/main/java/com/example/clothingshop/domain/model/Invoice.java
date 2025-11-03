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

@Entity(tableName = "Invoices",
        foreignKeys = @ForeignKey(
                entity = Order.class,
                parentColumns = "Id",
                childColumns = "OrderId",
                onDelete = ForeignKey.CASCADE),
        indices = {@Index("OrderId")})
public class Invoice {
    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "Id")
    private String id = "i_"+ UUID.randomUUID().toString();

    @ColumnInfo(name = "InvoiceNumber")
    private String invoiceNumber;

    @ColumnInfo(name = "PaymentStatus")
    private String paymentStatus;

    @ColumnInfo(name = "PaymentDate")
    private Date paymentDate;

    @ColumnInfo(name = "InvoiceDate")
    private Date invoiceDate;

    @Embedded(prefix = "TotalAmount_")
    private Money totalAmount;

    @ColumnInfo(name = "OrderId")
    private String orderId;

    @ColumnInfo(name = "CreatedOnUtc")
    private Date createdOn;

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getInvoiceNumber() { return invoiceNumber; }
    public void setInvoiceNumber(String invoiceNumber) { this.invoiceNumber = invoiceNumber; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public Date getPaymentDate() { return paymentDate; }
    public void setPaymentDate(Date paymentDate) { this.paymentDate = paymentDate; }

    public Date getInvoiceDate() { return invoiceDate; }
    public void setInvoiceDate(Date invoiceDate) { this.invoiceDate = invoiceDate; }

    public Money getTotalAmount() { return totalAmount; }
    public void setTotalAmount(Money totalAmount) { this.totalAmount = totalAmount; }

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public Date getCreatedOn() { return createdOn; }
    public void setCreatedOn(Date createdOn) { this.createdOn = createdOn; }
}