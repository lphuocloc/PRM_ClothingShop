package com.example.clothingshop.domain.usecase.chat;

/**
 * Đưa ra gợi ý size dựa trên chiều cao & cân nặng (đơn giản, có thể cải tiến AI sau).
 */
public class RecommendSizeUseCase {

    public enum Size { XS, S, M, L, XL, XXL }

    public Size execute(float heightCm, float weightKg) {
        float bmi = weightKg / ((heightCm / 100f) * (heightCm / 100f));
        // Quy tắc thô: thấp + nhẹ => S; trung bình => M; cao/nặng => L/XL
        if (bmi < 18) return Size.S;
        if (bmi < 23) return Size.M;
        if (bmi < 27) return Size.L;
        if (bmi < 30) return Size.XL;
        return Size.XXL;
    }
} 