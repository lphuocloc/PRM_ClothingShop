package com.example.clothingshop.domain.usecase.color;

import com.example.clothingshop.data.repository.ColorRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Color;

public class DeleteColorUseCase {
    private final ColorRepository colorRepository;

    public DeleteColorUseCase(ColorRepository colorRepository) {
        this.colorRepository = colorRepository;
    }

    public void execute(String id, final UseCaseCallback<Void> callback) {
        colorRepository.getColorById(id, new RepositoryCallback<Color>() {
            @Override
            public void onSuccess(Color color) {
                if (color != null) {
                    colorRepository.deleteColor(color, new RepositoryCallback<Void>() {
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