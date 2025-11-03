package com.example.clothingshop.domain.usecase.size;

import com.example.clothingshop.data.repository.SizeRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Size;

import java.util.Date;

public class CreateSizeUseCase {
    private final SizeRepository sizeRepository;

    public CreateSizeUseCase(SizeRepository sizeRepository) {
        this.sizeRepository = sizeRepository;
    }

    public void execute(String name, final UseCaseCallback<Void> callback) {
        Size size = new Size();
        size.setName(name);
        size.setCreatedOn(new Date());

        sizeRepository.insertSize(size, new RepositoryCallback<Void>() {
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