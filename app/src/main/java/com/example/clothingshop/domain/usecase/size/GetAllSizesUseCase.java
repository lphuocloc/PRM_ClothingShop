package com.example.clothingshop.domain.usecase.size;

import com.example.clothingshop.data.repository.SizeRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Size;

import java.util.List;

public class GetAllSizesUseCase {
    private final SizeRepository sizeRepository;

    public GetAllSizesUseCase(SizeRepository sizeRepository) {
        this.sizeRepository = sizeRepository;
    }

    public void execute(final UseCaseCallback<List<Size>> callback) {
        sizeRepository.getAllSizes(new RepositoryCallback<List<Size>>() {
            @Override
            public void onSuccess(List<Size> sizes) {
                callback.onSuccess(sizes);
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