package com.example.clothingshop.domain.usecase.position;

import com.example.clothingshop.data.repository.PositionRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Position;

public class UpdatePositionUseCase {
    private final PositionRepository positionRepository;

    public UpdatePositionUseCase(PositionRepository positionRepository) {
        this.positionRepository = positionRepository;
    }

    /**
     * Cập nhật vị trí công việc
     * @param positionId ID của vị trí công việc cần cập nhật
     * @param name Tên vị trí công việc mới
     * @param description Mô tả vị trí công việc mới
     * @param callback Callback để trả về kết quả
     */
    public void execute(String positionId, String name, String description, final UseCaseCallback<Void> callback) {
        if (positionId == null || positionId.trim().isEmpty()) {
            callback.onError("ID vị trí công việc không hợp lệ");
            return;
        }

        if (name == null || name.trim().isEmpty()) {
            callback.onError("Tên vị trí công việc không được để trống");
            return;
        }

        if (description == null || description.trim().isEmpty()) {
            callback.onError("Mô tả vị trí công việc không được để trống");
            return;
        }

        // Lấy vị trí công việc cần cập nhật
        positionRepository.getPositionById(positionId, new RepositoryCallback<Position>() {
            @Override
            public void onSuccess(Position position) {
                if (position == null) {
                    callback.onError("Không tìm thấy vị trí công việc");
                    return;
                }

                // Kiểm tra xem tên vị trí công việc mới có trùng với vị trí khác không
                if (!position.getName().equalsIgnoreCase(name)) {
                    positionRepository.getAllPositions(new RepositoryCallback<java.util.List<Position>>() {
                        @Override
                        public void onSuccess(java.util.List<Position> positions) {
                            for (Position existingPosition : positions) {
                                if (!existingPosition.getId().equals(positionId) &&
                                        existingPosition.getName().equalsIgnoreCase(name)) {
                                    callback.onError("Tên vị trí công việc này đã tồn tại");
                                    return;
                                }
                            }

                            updatePositionDetails(position, name, description, callback);
                        }

                        @Override
                        public void onError(String message) {
                            callback.onError("Không thể kiểm tra vị trí công việc hiện có: " + message);
                        }
                    });
                } else {
                    updatePositionDetails(position, name, description, callback);
                }
            }

            @Override
            public void onError(String message) {
                callback.onError("Không thể tìm vị trí công việc: " + message);
            }
        });
    }

    /**
     * Cập nhật thông tin chi tiết của vị trí công việc
     */
    private void updatePositionDetails(Position position, String name, String description,
                                       final UseCaseCallback<Void> callback) {
        // Cập nhật thông tin vị trí công việc
        position.setName(name);
        position.setDescription(description);

        // Lưu vào cơ sở dữ liệu
        positionRepository.updatePosition(position, new RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                callback.onSuccess(null);
            }

            @Override
            public void onError(String message) {
                callback.onError("Không thể cập nhật vị trí công việc: " + message);
            }
        });
    }

    public interface UseCaseCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }
}