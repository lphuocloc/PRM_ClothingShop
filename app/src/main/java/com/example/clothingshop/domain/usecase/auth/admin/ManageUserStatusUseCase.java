package com.example.clothingshop.domain.usecase.auth.admin;

import com.example.clothingshop.data.repository.AdminRepository;
import com.example.clothingshop.data.repository.CustomerRepository;
import com.example.clothingshop.data.repository.EmployeeRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Admin;
import com.example.clothingshop.domain.model.Customer;
import com.example.clothingshop.domain.model.Employee;
import com.example.clothingshop.domain.model.UserStatus;
import com.example.clothingshop.domain.model.UserType;
import com.example.clothingshop.domain.service.AuthService;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class ManageUserStatusUseCase {
    private final AdminRepository adminRepository;
    private final EmployeeRepository employeeRepository;
    private final CustomerRepository customerRepository;
    private final AuthService authService;

    // Định nghĩa các trạng thái người dùng hợp lệ
    private static final List<UserStatus> VALID_STATUSES = Arrays.asList(
            UserStatus.ACTIVE, UserStatus.INACTIVE, UserStatus.SUSPENDED, UserStatus.LOCKED);

    public ManageUserStatusUseCase(AdminRepository adminRepository,
                                   EmployeeRepository employeeRepository,
                                   CustomerRepository customerRepository,
                                   AuthService authService) {
        this.adminRepository = adminRepository;
        this.employeeRepository = employeeRepository;
        this.customerRepository = customerRepository;
        this.authService = authService;
    }

    /**
     * Cập nhật trạng thái người dùng
     * @param userType Loại người dùng (ADMIN, EMPLOYEE, CUSTOMER)
     * @param userId ID của người dùng
     * @param newStatus Trạng thái mới
     * @param reason Lý do thay đổi trạng thái (có thể null)
     * @param callback Callback để trả về kết quả
     */
    public void execute(UserType userType, String userId, UserStatus newStatus,
                        String reason, final UseCaseCallback<Void> callback) {
        // Kiểm tra đăng nhập admin
        String currentUserId = authService.getCurrentUserId();
        String currentUserType = authService.getCurrentUserType();

        if (currentUserId == null || !"admin".equals(currentUserType)) {
            callback.onError("Bạn không có quyền thực hiện thao tác này");
            return;
        }

        // Kiểm tra người dùng hiện tại có phải admin không và có quyền quản lý người dùng không
        adminRepository.getAdminById(currentUserId, new RepositoryCallback<Admin>() {
            @Override
            public void onSuccess(Admin currentAdmin) {
                if (currentAdmin == null) {
                    callback.onError("Không tìm thấy thông tin quản trị viên");
                    return;
                }

                // Nếu là admin khác và không phải super admin
                if (userType == UserType.ADMIN && !currentAdmin.getId().equals(userId) && !currentAdmin.isSuperAdmin()) {
                    callback.onError("Chỉ Super Admin mới có quyền quản lý tài khoản Admin khác");
                    return;
                }

                // Kiểm tra dữ liệu đầu vào
                if (userId == null || userId.trim().isEmpty()) {
                    callback.onError("ID người dùng không hợp lệ");
                    return;
                }

                if (newStatus == null || !VALID_STATUSES.contains(newStatus)) {
                    callback.onError("Trạng thái không hợp lệ. Trạng thái hợp lệ: "
                            + VALID_STATUSES.stream().map(UserStatus::getValue).collect(Collectors.joining(", ")));
                    return;
                }

                // Cập nhật trạng thái theo loại người dùng
                switch (userType) {
                    case ADMIN:
                        updateAdminStatus(userId, newStatus, reason, currentAdmin.isSuperAdmin(), callback);
                        break;
                    case EMPLOYEE:
                        updateEmployeeStatus(userId, newStatus, reason, callback);
                        break;
                    case CUSTOMER:
                        updateCustomerStatus(userId, newStatus, reason, callback);
                        break;
                    default:
                        callback.onError("Loại người dùng không hợp lệ");
                        break;
                }
            }

            @Override
            public void onError(String message) {
                callback.onError("Không thể xác minh quyền hạn: " + message);
            }
        });
    }

    /**
     * Cập nhật trạng thái quản trị viên
     */
    private void updateAdminStatus(String adminId, UserStatus newStatus, String reason,
                                   boolean isCurrentSuperAdmin, final UseCaseCallback<Void> callback) {
        adminRepository.getAdminById(adminId, new RepositoryCallback<Admin>() {
            @Override
            public void onSuccess(Admin admin) {
                if (admin == null) {
                    callback.onError("Không tìm thấy quản trị viên");
                    return;
                }

                // Ngăn chặn vô hiệu hóa tài khoản Super Admin nếu người thực hiện không phải Super Admin
                if (admin.isSuperAdmin() && !isCurrentSuperAdmin) {
                    callback.onError("Bạn không có quyền thay đổi trạng thái của Super Admin");
                    return;
                }

                // Cập nhật trạng thái
                admin.setStatus(newStatus.getValue());
                admin.setModifiedOn(new Date());

                // Lưu vào cơ sở dữ liệu
                adminRepository.updateAdmin(admin, new RepositoryCallback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        // Lưu lịch sử thay đổi trạng thái (nếu cần)
                        logStatusChange(UserType.ADMIN, adminId, newStatus, reason);
                        callback.onSuccess(null);
                    }

                    @Override
                    public void onError(String message) {
                        callback.onError("Không thể cập nhật trạng thái: " + message);
                    }
                });
            }

            @Override
            public void onError(String message) {
                callback.onError("Không thể tìm quản trị viên: " + message);
            }
        });
    }

    /**
     * Cập nhật trạng thái nhân viên
     */
    private void updateEmployeeStatus(String employeeId, UserStatus newStatus, String reason,
                                      final UseCaseCallback<Void> callback) {
        employeeRepository.getEmployeeById(employeeId, new RepositoryCallback<Employee>() {
            @Override
            public void onSuccess(Employee employee) {
                if (employee == null) {
                    callback.onError("Không tìm thấy nhân viên");
                    return;
                }

                // Cập nhật trạng thái
                employee.setStatus(newStatus.getValue());
                employee.setModifiedOn(new Date());

                // Lưu vào cơ sở dữ liệu
                employeeRepository.updateEmployee(employee, new RepositoryCallback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        // Lưu lịch sử thay đổi trạng thái (nếu cần)
                        logStatusChange(UserType.EMPLOYEE, employeeId, newStatus, reason);
                        callback.onSuccess(null);
                    }

                    @Override
                    public void onError(String message) {
                        callback.onError("Không thể cập nhật trạng thái: " + message);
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
     * Cập nhật trạng thái khách hàng
     */
    private void updateCustomerStatus(String customerId, UserStatus newStatus, String reason,
                                      final UseCaseCallback<Void> callback) {
        customerRepository.getCustomerById(customerId, new RepositoryCallback<Customer>() {
            @Override
            public void onSuccess(Customer customer) {
                if (customer == null) {
                    callback.onError("Không tìm thấy khách hàng");
                    return;
                }

                // Cập nhật trạng thái
                customer.setStatus(newStatus);
                customer.setModifiedOn(new Date());

                // Lưu vào cơ sở dữ liệu
                customerRepository.updateCustomer(customer, new RepositoryCallback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        // Lưu lịch sử thay đổi trạng thái (nếu cần)
                        logStatusChange(UserType.CUSTOMER, customerId, newStatus, reason);
                        callback.onSuccess(null);
                    }

                    @Override
                    public void onError(String message) {
                        callback.onError("Không thể cập nhật trạng thái: " + message);
                    }
                });
            }

            @Override
            public void onError(String message) {
                callback.onError("Không thể tìm khách hàng: " + message);
            }
        });
    }

    /**
     * Ghi log thay đổi trạng thái người dùng
     */
    private void logStatusChange(UserType userType, String userId, UserStatus newStatus, String reason) {
        // Trong thực tế, có thể lưu vào bảng log hoặc bảng lịch sử thay đổi
        System.out.println("Status change log: " + userType + " - " + userId +
                " -> " + newStatus.getValue() + ", Reason: " + reason);
    }

    public interface UseCaseCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }
}