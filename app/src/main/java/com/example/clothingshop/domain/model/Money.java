package com.example.clothingshop.domain.model;

import androidx.room.ColumnInfo;
import androidx.room.Ignore;
import androidx.room.TypeConverters;

import com.example.clothingshop.data.database.Converters;

import java.math.BigDecimal;

public class Money {
    @ColumnInfo(name = "Amount")
    @TypeConverters(Converters.class)
    private BigDecimal amount;

    @ColumnInfo(name = "Currency")
    private String currency;


    public Money() {
        this(BigDecimal.ZERO, "VND");
    }

    @Ignore
    public Money(BigDecimal amount, String currency) {
        this.amount = amount;
        this.currency = currency;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }
}