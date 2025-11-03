package com.example.clothingshop.domain.usecase.position;

import com.example.clothingshop.data.repository.EmployeeRepository;
import com.example.clothingshop.data.repository.PositionRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Employee;
import com.example.clothingshop.domain.model.Position;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;

public class GetAllPositionsUseCase {
    private final PositionRepository positionRepository;
    private final EmployeeRepository employeeRepository;

    public GetAllPositionsUseCase(PositionRepository positionRepository, EmployeeRepository employeeRepository) {
        this.positionRepository = positionRepository;
        this.employeeRepository = employeeRepository;
    }

    /**
     * Lấy danh sách tất cả vị trí công việc
     * @param callback Callback để trả về kết quả
     */
    public void execute(final UseCaseCallback<List<Position>> callback) {
        positionRepository.getAllPositions(new RepositoryCallback<List<Position>>() {
            @Override
            public void onSuccess(List<Position> positions) {
                callback.onSuccess(positions);
            }

            @Override
            public void onError(String message) {
                callback.onError("Không thể tải danh sách vị trí công việc: " + message);
            }
        });
    }

    /**
     * Lấy danh sách tất cả vị trí công việc kèm theo số lượng nhân viên
     * @param callback Callback để trả về kết quả
     */
    public void executeWithEmployeeCount(final UseCaseCallback<List<PositionWithCount>> callback) {
        positionRepository.getAllPositions(new RepositoryCallback<List<Position>>() {
            @Override
            public void onSuccess(List<Position> positions) {
                if (positions.isEmpty()) {
                    callback.onSuccess(new java.util.ArrayList<>());
                    return;
                }

                // Lấy số lượng nhân viên cho mỗi vị trí
                CountDownLatch latch = new CountDownLatch(positions.size());
                AtomicBoolean hasError = new AtomicBoolean(false);

                Map<String, Integer> employeeCountMap = new HashMap<>();

                for (Position position : positions) {
                    employeeRepository.getEmployeesByPosition(position.getId(),
                            new RepositoryCallback<List<Employee>>() {
                                @Override
                                public void onSuccess(List<Employee> employees) {
                                    employeeCountMap.put(position.getId(), employees.size());
                                    latch.countDown();
                                }

                                @Override
                                public void onError(String message) {
                                    hasError.set(true);
                                    latch.countDown();
                                }
                            });
                }

                // Chờ tất cả các lệnh gọi API hoàn thành
                new Thread(() -> {
                    try {
                        latch.await();

                        List<PositionWithCount> result = new java.util.ArrayList<>();
                        for (Position position : positions) {
                            int count = employeeCountMap.getOrDefault(position.getId(), 0);
                            result.add(new PositionWithCount(position, count));
                        }

                        callback.onSuccess(result);
                    } catch (InterruptedException e) {
                        callback.onError("Lỗi khi đếm số lượng nhân viên");
                    }
                }).start();
            }

            @Override
            public void onError(String message) {
                callback.onError("Không thể tải danh sách vị trí công việc: " + message);
            }
        });
    }

    public static class PositionWithCount {
        private final Position position;
        private final int employeeCount;

        public PositionWithCount(Position position, int employeeCount) {
            this.position = position;
            this.employeeCount = employeeCount;
        }

        public Position getPosition() { return position; }
        public int getEmployeeCount() { return employeeCount; }
    }

    public interface UseCaseCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }
}