package com.example.clothingshop.domain.usecase.color;

import com.example.clothingshop.data.repository.ColorRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Color;

import java.util.Date;

public class UpdateColorUseCase {
    private final ColorRepository colorRepository;

    public UpdateColorUseCase(ColorRepository colorRepository) {
        this.colorRepository = colorRepository;
    }

    public void execute(String id, String name, String code, final UseCaseCallback<Void> callback) {
        colorRepository.getColorById(id, new RepositoryCallback<Color>() {
            @Override
            public void onSuccess(Color color) {
                if (color != null) {
                    color.setName(name);
                    color.setCode(code);
                    color.setModifiedOn(new Date());

                    colorRepository.updateColor(color, new RepositoryCallback<Void>() {
                        @Override
                        public void onSuccess(Void result) {
                            callback.onSuccess(result);
                        }

                        @Override
                        public void onError(String message) {
                            callback.onError(message);
                        }
                    });
                } else {
                    callback.onError("Color not found");
                }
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