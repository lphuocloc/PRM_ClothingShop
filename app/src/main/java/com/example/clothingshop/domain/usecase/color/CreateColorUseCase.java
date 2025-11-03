package com.example.clothingshop.domain.usecase.color;

import com.example.clothingshop.data.repository.ColorRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Color;

import java.util.Date;

public class CreateColorUseCase {
    private final ColorRepository colorRepository;

    public CreateColorUseCase(ColorRepository colorRepository) {
        this.colorRepository = colorRepository;
    }

    public void execute(String name, String code, final UseCaseCallback<Void> callback) {
        Color color = new Color();
        color.setName(name);
        color.setCode(code);
        color.setCreatedOn(new Date());

        colorRepository.insertColor(color, new RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                callback.onSuccess(result);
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