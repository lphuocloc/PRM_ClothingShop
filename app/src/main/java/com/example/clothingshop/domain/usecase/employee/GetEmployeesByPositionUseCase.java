package com.example.clothingshop.domain.usecase.employee;

import com.example.clothingshop.data.repository.EmployeeRepository;
import com.example.clothingshop.data.repository.PositionRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Employee;
import com.example.clothingshop.domain.model.Position;

import java.util.List;

public class GetEmployeesByPositionUseCase {
    private final EmployeeRepository employeeRepository;
    private final PositionRepository positionRepository;

    public GetEmployeesByPositionUseCase(EmployeeRepository employeeRepository,
                                         PositionRepository positionRepository) {
        this.employeeRepository = employeeRepository;
        this.positionRepository = positionRepository;
    }

    /**
     * Lấy danh sách nhân viên theo vị trí công việc
     * @param positionId ID của vị trí công việc
     * @param callback Callback để trả về kết quả
     */
    public void execute(String positionId, final UseCaseCallback<EmployeesByPositionResult> callback) {
        if (positionId == null || positionId.trim().isEmpty()) {
            callback.onError("ID vị trí công việc không hợp lệ");
            return;
        }

        // Lấy thông tin vị trí công việc
        positionRepository.getPositionById(positionId, new RepositoryCallback<Position>() {
            @Override
            public void onSuccess(Position position) {
                if (position == null) {
                    callback.onError("Không tìm thấy vị trí công việc");
                    return;
                }

                // Lấy danh sách nhân viên theo vị trí
                employeeRepository.getEmployeesByPosition(positionId, new RepositoryCallback<List<Employee>>() {
                    @Override
                    public void onSuccess(List<Employee> employees) {
                        EmployeesByPositionResult result = new EmployeesByPositionResult(position, employees);
                        callback.onSuccess(result);
                    }

                    @Override
                    public void onError(String message) {
                        callback.onError("Không thể tải danh sách nhân viên: " + message);
                    }
                });
            }

            @Override
            public void onError(String message) {
                callback.onError("Không thể tìm vị trí công việc: " + message);
            }
        });
    }

    /**
     * Lấy danh sách nhân viên theo trạng thái
     * @param status Trạng thái nhân viên cần lọc (Active, Inactive, Suspended, etc.)
     * @param callback Callback để trả về kết quả
     */
    public void executeByStatus(String status, final UseCaseCallback<List<Employee>> callback) {
        if (status == null || status.trim().isEmpty()) {
            callback.onError("Trạng thái không hợp lệ");
            return;
        }

        employeeRepository.getAllEmployees(new RepositoryCallback<List<Employee>>() {
            @Override
            public void onSuccess(List<Employee> allEmployees) {
                // Lọc theo trạng thái
                List<Employee> filteredEmployees = new java.util.ArrayList<>();
                for (Employee employee : allEmployees) {
                    if (status.equals(employee.getStatus())) {
                        filteredEmployees.add(employee);
                    }
                }

                callback.onSuccess(filteredEmployees);
            }

            @Override
            public void onError(String message) {
                callback.onError("Không thể tải danh sách nhân viên: " + message);
            }
        });
    }

    /**
     * Lớp kết quả chứa thông tin vị trí công việc và danh sách nhân viên
     */
    public static class EmployeesByPositionResult {
        private final Position position;
        private final List<Employee> employees;

        public EmployeesByPositionResult(Position position, List<Employee> employees) {
            this.position = position;
            this.employees = employees;
        }

        public Position getPosition() { return position; }
        public List<Employee> getEmployees() { return employees; }
        public int getEmployeeCount() { return employees.size(); }
    }

    public interface UseCaseCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }
}