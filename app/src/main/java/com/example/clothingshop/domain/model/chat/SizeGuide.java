package com.example.clothingshop.domain.model.chat;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "size_guide")
public class SizeGuide {
    @PrimaryKey
    private Long productId;
    private String chartJson; // JSON biểu diễn bảng size

    public SizeGuide() {
    }

    public SizeGuide(Long productId, String chartJson) {
        this.productId = productId;
        this.chartJson = chartJson;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getChartJson() {
        return chartJson;
    }

    public void setChartJson(String chartJson) {
        this.chartJson = chartJson;
    }
} 