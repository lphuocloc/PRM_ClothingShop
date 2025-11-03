package com.example.clothingshop.domain.usecase.position;

import com.example.clothingshop.data.repository.PositionRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Position;

public class CreatePositionUseCase {
    private final PositionRepository positionRepository;

    public CreatePositionUseCase(PositionRepository positionRepository) {
        this.positionRepository = positionRepository;
    }

    /**
     * Tạo vị trí công việc mới
     * @param name Tên vị trí công việc
     * @param description Mô tả vị trí công việc
     * @param callback Callback để trả về kết quả
     */
    public void execute(String name, String description, final UseCaseCallback<Void> callback) {
        // Kiểm tra dữ liệu đầu vào
        if (name == null || name.trim().isEmpty()) {
            callback.onError("Tên vị trí công việc không được để trống");
            return;
        }

        if (description == null || description.trim().isEmpty()) {
            callback.onError("Mô tả vị trí công việc không được để trống");
            return;
        }

        // Kiểm tra xem tên vị trí công việc đã tồn tại chưa
        positionRepository.getAllPositions(new RepositoryCallback<java.util.List<Position>>() {
            @Override
            public void onSuccess(java.util.List<Position> positions) {
                for (Position position : positions) {
                    if (position.getName().equalsIgnoreCase(name)) {
                        callback.onError("Vị trí công việc này đã tồn tại");
                        return;
                    }
                }

                // Tạo đối tượng Position mới
                Position newPosition = new Position();
                newPosition.setName(name);
                newPosition.setDescription(description);

                // Lưu vào cơ sở dữ liệu
                positionRepository.insertPosition(newPosition, new RepositoryCallback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        callback.onSuccess(null);
                    }

                    @Override
                    public void onError(String message) {
                        callback.onError("Không thể tạo vị trí công việc: " + message);
                    }
                });
            }

            @Override
            public void onError(String message) {
                callback.onError("Không thể kiểm tra vị trí công việc hiện có: " + message);
            }
        });
    }

    public interface UseCaseCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }
}