package com.example.clothingshop.domain.usecase.size;

import com.example.clothingshop.data.repository.SizeRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Size;

import java.util.Date;

public class UpdateSizeUseCase {
    private final SizeRepository sizeRepository;

    public UpdateSizeUseCase(SizeRepository sizeRepository) {
        this.sizeRepository = sizeRepository;
    }

    public void execute(String id, String name, final UseCaseCallback<Void> callback) {
        sizeRepository.getSizeById(id, new RepositoryCallback<Size>() {
            @Override
            public void onSuccess(Size size) {
                if (size != null) {
                    size.setName(name);
                    size.setModifiedOn(new Date());

                    sizeRepository.updateSize(size, new RepositoryCallback<Void>() {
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
                    callback.onError("Size not found");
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