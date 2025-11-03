package com.example.clothingshop.domain.usecase.color;

import com.example.clothingshop.data.repository.ColorRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Color;

import java.util.List;

public class GetAllColorsUseCase {
    private final ColorRepository colorRepository;

    public GetAllColorsUseCase(ColorRepository colorRepository) {
        this.colorRepository = colorRepository;
    }

    public void execute(final UseCaseCallback<List<Color>> callback) {
        colorRepository.getAllColors(new RepositoryCallback<List<Color>>() {
            @Override
            public void onSuccess(List<Color> colors) {
                callback.onSuccess(colors);
            }

            @Override
            public void onError(String message) {
                callback.onError(message);
            }
        });
    }

    public interface UseCaseCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }
}