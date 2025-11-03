package com.example.clothingshop.domain.usecase.employee;

import com.example.clothingshop.data.repository.EmployeeRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Employee;
import com.example.clothingshop.domain.model.UserStatus;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class UpdateEmployeeStatusUseCase {
    private final EmployeeRepository employeeRepository;

    // Định nghĩa các trạng thái nhân viên hợp lệ
    private static final List<UserStatus> VALID_STATUSES = Arrays.asList(
            UserStatus.ACTIVE, UserStatus.INACTIVE, UserStatus.SUSPENDED, 
            UserStatus.ON_LEAVE, UserStatus.TERMINATED);

    public UpdateEmployeeStatusUseCase(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    /**
     * Cập nhật trạng thái nhân viên
     * @param employeeId ID của nhân viên
     * @param newStatus Trạng thái mới
     * @param reason Lý do thay đổi trạng thái (có thể null)
     * @param callback Callback để trả về kết quả
     */
    public void execute(String employeeId, UserStatus newStatus, String reason, final UseCaseCallback<Void> callback) {
        if (employeeId == null || employeeId.trim().isEmpty()) {
            callback.onError("ID nhân viên không hợp lệ");
            return;
        }

        if (newStatus == null || !VALID_STATUSES.contains(newStatus)) {
            callback.onError("Trạng thái không hợp lệ. Trạng thái hợp lệ: "
                    + VALID_STATUSES.stream().map(UserStatus::getValue).collect(Collectors.joining(", ")));
            return;
        }

        employeeRepository.getEmployeeById(employeeId, new RepositoryCallback<Employee>() {
            @Override
            public void onSuccess(Employee employee) {
                if (employee == null) {
                    callback.onError("Không tìm thấy nhân viên");
                    return;
                }

                // Cập nhật trạng thái nhân viên
                employee.setStatus(newStatus.getValue());
                employee.setModifiedOn(new Date());

                // Có thể lưu lý do thay đổi trong một trường mở rộng hoặc log nếu cần
                if (reason != null && !reason.trim().isEmpty()) {
                    addStatusChangeHistory(employee, newStatus, reason);
                }

                employeeRepository.updateEmployee(employee, new RepositoryCallback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        callback.onSuccess(null);
                    }

                    @Override
                    public void onError(String message) {
                        callback.onError("Không thể cập nhật trạng thái nhân viên: " + message);
                    }
                });
            }

            @Override
            public void onError(String message) {
                callback.onError("Không thể tìm nhân viên: " + message);
            }
        });
    }

    /**
     * Thêm lịch sử thay đổi trạng thái của nhân viên
     * (Đây là phương thức mẫu, trong thực tế bạn có thể cần một bảng riêng để lưu lịch sử)
     */
    private void addStatusChangeHistory(Employee employee, UserStatus newStatus, String reason) {
        // Trong thực tế, có thể thêm một bảng riêng để lưu lịch sử thay đổi trạng thái
        // Ví dụ: EmployeeStatusHistory
        System.out.println("Status change history: " + employee.getId() + " -> " + newStatus.getValue() + ", Reason: " + reason);
    }

    public interface UseCaseCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }
}