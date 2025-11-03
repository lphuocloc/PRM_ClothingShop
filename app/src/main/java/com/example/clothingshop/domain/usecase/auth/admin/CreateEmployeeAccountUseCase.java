package com.example.clothingshop.domain.usecase.auth.admin;

import com.example.clothingshop.data.repository.EmployeeRepository;
import com.example.clothingshop.data.repository.PositionRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Employee;
import com.example.clothingshop.domain.model.Position;
import com.example.clothingshop.domain.service.AuthService;

import java.util.Date;
import java.util.regex.Pattern;

public class CreateEmployeeAccountUseCase {
    private final EmployeeRepository employeeRepository;
    private final PositionRepository positionRepository;
    private final AuthService authService;

    public CreateEmployeeAccountUseCase(EmployeeRepository employeeRepository,
                                        PositionRepository positionRepository,
                                        AuthService authService) {
        this.employeeRepository = employeeRepository;
        this.positionRepository = positionRepository;
        this.authService = authService;
    }

    /**
     * Tạo tài khoản nhân viên mới
     * @param email Email (sẽ được sử dụng làm identity)
     * @param password Mật khẩu
     * @param firstName Tên
     * @param lastName Họ
     * @param gender Giới tính
     * @param positionId ID vị trí công việc
     * @param callback Callback để trả về kết quả
     */
    public void execute(String email, String password, String firstName, String lastName,
                        String gender, String positionId, final UseCaseCallback<String> callback) {
        // Kiểm tra đăng nhập admin
        String currentUserId = authService.getCurrentUserId();
        String currentUserType = authService.getCurrentUserType();

        if (currentUserId == null || !"admin".equals(currentUserType)) {
            callback.onError("Bạn không có quyền thực hiện thao tác này");
            return;
        }

        // Kiểm tra dữ liệu đầu vào
        if (!isValidEmail(email)) {
            callback.onError("Email không hợp lệ");
            return;
        }

        if (!isValidPassword(password)) {
            callback.onError("Mật khẩu phải có ít nhất 6 ký tự");
            return;
        }

        if (firstName == null || firstName.trim().isEmpty()) {
            callback.onError("Tên không được để trống");
            return;
        }

        if (lastName == null || lastName.trim().isEmpty()) {
            callback.onError("Họ không được để trống");
            return;
        }

        if (positionId == null || positionId.trim().isEmpty()) {
            callback.onError("Vị trí công việc không hợp lệ");
            return;
        }

        // Kiểm tra vị trí công việc có tồn tại không
        positionRepository.getPositionById(positionId, new RepositoryCallback<Position>() {
            @Override
            public void onSuccess(Position position) {
                if (position == null) {
                    callback.onError("Vị trí công việc không tồn tại");
                    return;
                }

                // Kiểm tra xem email đã tồn tại chưa
                employeeRepository.getAllEmployees(new RepositoryCallback<java.util.List<Employee>>() {
                    @Override
                    public void onSuccess(java.util.List<Employee> employees) {
                        for (Employee employee : employees) {
                            if (email.equalsIgnoreCase(employee.getIdentityId())) {
                                callback.onError("Email này đã được sử dụng");
                                return;
                            }
                        }

                        // Tạo tài khoản nhân viên mới
                        String employeeId = authService.generateNewId();
                        String hashedPassword = authService.hashPassword(password);

                        // Trong thực tế, cần lưu thông tin xác thực vào một bảng riêng
                        // Ở đây chúng ta giả sử email là identityId
                        String identityId = email;

                        // Tạo đối tượng Employee mới
                        Employee newEmployee = new Employee();
                        newEmployee.setId(employeeId);
                        newEmployee.setIdentityId(identityId);
                        newEmployee.setFirstName(firstName);
                        newEmployee.setLastName(lastName);
                        newEmployee.setGender(gender);
                        newEmployee.setPositionId(positionId);
                        newEmployee.setStatus("Active");
                        newEmployee.setCreatedOn(new Date());

                        // Lưu vào cơ sở dữ liệu
                        employeeRepository.insertEmployee(newEmployee, new RepositoryCallback<Void>() {
                            @Override
                            public void onSuccess(Void result) {
                                callback.onSuccess(employeeId);
                            }

                            @Override
                            public void onError(String message) {
                                callback.onError("Không thể tạo tài khoản nhân viên: " + message);
                            }
                        });
                    }

                    @Override
                    public void onError(String message) {
                        callback.onError("Không thể kiểm tra tài khoản hiện có: " + message);
                    }
                });
            }

            @Override
            public void onError(String message) {
                callback.onError("Không thể kiểm tra vị trí công việc: " + message);
            }
        });
    }

    private boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        Pattern emailPattern = Pattern.compile("[a-zA-Z0-9._-]+@[a-z]+\\.+[a-z]+");
        return emailPattern.matcher(email).matches();
    }

    private boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    public interface UseCaseCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }
}