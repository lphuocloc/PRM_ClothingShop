package com.example.clothingshop.domain.usecase.position;

import com.example.clothingshop.data.repository.PositionRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Position;

public class DeletePositionUseCase {
    private final PositionRepository positionRepository;
    public DeletePositionUseCase(PositionRepository repo){ this.positionRepository = repo; }

    public void execute(String id, final UseCaseCallback<Void> callback){
        positionRepository.getPositionById(id, new RepositoryCallback<Position>() {
            @Override public void onSuccess(Position pos){ if(pos==null){ callback.onError("Không tìm thấy vị trí"); return;} positionRepository.deletePosition(pos, new RepositoryCallback<Void>() {
                @Override public void onSuccess(Void result){ callback.onSuccess(result);} @Override public void onError(String message){ callback.onError(message);} }); }
            @Override public void onError(String message){ callback.onError(message);} }); }

    public interface UseCaseCallback<T>{ void onSuccess(T result); void onError(String message);} } 