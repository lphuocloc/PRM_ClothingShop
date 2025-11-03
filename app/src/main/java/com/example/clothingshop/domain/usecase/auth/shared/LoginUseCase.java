package com.example.clothingshop.domain.usecase.auth.shared;

import android.content.Context;

import com.example.clothingshop.data.repository.AdminRepository;
import com.example.clothingshop.data.repository.CustomerRepository;
import com.example.clothingshop.data.repository.EmployeeRepository;
import com.example.clothingshop.data.repository.IdentityRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Admin;
import com.example.clothingshop.domain.model.Customer;
import com.example.clothingshop.domain.model.Employee;
import com.example.clothingshop.domain.model.Identity;
import com.example.clothingshop.domain.model.LoginResult;
import com.example.clothingshop.domain.model.UserType;
import com.example.clothingshop.domain.service.AuthService;

/**
 * UseCase thống nhất cho đăng nhập của tất cả người dùng (Customer, Employee, Admin)
 * Sử dụng Identity để xác thực và trả về thông tin người dùng tương ứng
 */
public class LoginUseCase {
    private final IdentityRepository identityRepository;
    private final CustomerRepository customerRepository;
    private final EmployeeRepository employeeRepository;
    private final AdminRepository adminRepository;
    private final AuthService authService;

    public LoginUseCase(Context context) {
        this.authService = new AuthService(context);
        this.identityRepository = new IdentityRepository(context, authService);
        this.customerRepository = new CustomerRepository(context);
        this.employeeRepository = new EmployeeRepository(context);
        this.adminRepository = new AdminRepository(context);
    }

    /**
     * Thực hiện đăng nhập (Phương thức mới cho ViewModel)
     * @param email Email
     * @param password Mật khẩu
     * @param callback Callback trả về kết quả
     */
    public void login(String email, String password, final LoginCallback callback) {
        execute(email, password, new UseCaseCallback<LoginResult>() {
            @Override
            public void onSuccess(LoginResult result) {
                callback.onSuccess(result);
            }

            @Override
            public void onError(String message) {
                callback.onError(message);
            }
        });
    }

    /**
     * Thực hiện đăng nhập
     * @param email Email
     * @param password Mật khẩu
     * @param callback Callback trả về kết quả
     */
    public void execute(String email, String password, final UseCaseCallback<LoginResult> callback) {
        if (email == null || email.trim().isEmpty()) {
            callback.onError("Email không được để trống");
            return;
        }

        if (password == null || password.trim().isEmpty()) {
            callback.onError("Mật khẩu không được để trống");
            return;
        }

        // Xác thực với Identity
        identityRepository.verifyLogin(email, password, new RepositoryCallback<Identity>() {
            @Override
            public void onSuccess(Identity identity) {
                // Đăng nhập thành công, lấy thông tin người dùng theo userType
                switch (identity.getUserType()) {
                    case CUSTOMER:
                        getCustomerProfile(identity.getId(), callback);
                        break;
                    case EMPLOYEE:
                        getEmployeeProfile(identity.getId(), callback);
                        break;
                    case ADMIN:
                        getAdminProfile(identity.getId(), callback);
                        break;
                    default:
                        callback.onError("Loại tài khoản không hợp lệ");
                        break;
                }
            }

            @Override
            public void onError(String message) {
                callback.onError(message);
            }
        });
    }

    /**
     * Lấy thông tin khách hàng
     */
    private void getCustomerProfile(String identityId, final UseCaseCallback<LoginResult> callback) {
        customerRepository.getCustomerByIdentityId(identityId, new RepositoryCallback<Customer>() {
            @Override
            public void onSuccess(Customer customer) {
                LoginResult result = new LoginResult();
                result.setCustomer(customer);
                result.setUserType(UserType.CUSTOMER);
                result.setUserId(customer.getId());

                // Lưu thông tin đăng nhập
                authService.saveAuthInfo(customer.getId(), "customer");
                callback.onSuccess(result);
            }

            @Override
            public void onError(String message) {
                callback.onError("Không thể lấy thông tin khách hàng: " + message);
            }
        });
    }

    /**
     * Lấy thông tin nhân viên
     */
    private void getEmployeeProfile(String identityId, final UseCaseCallback<LoginResult> callback) {
        employeeRepository.getEmployeeByIdentityId(identityId, new RepositoryCallback<Employee>() {
            @Override
            public void onSuccess(Employee employee) {
                LoginResult result = new LoginResult();
                result.setEmployee(employee);
                result.setUserType(UserType.EMPLOYEE);
                result.setUserId(employee.getId());

                // Lưu thông tin đăng nhập
                authService.saveAuthInfo(employee.getId(), "employee");
                callback.onSuccess(result);
            }

            @Override
            public void onError(String message) {
                callback.onError("Không thể lấy thông tin nhân viên: " + message);
            }
        });
    }

    /**
     * Lấy thông tin quản trị viên
     */
    private void getAdminProfile(String identityId, final UseCaseCallback<LoginResult> callback) {
        adminRepository.getAdminByIdentityId(identityId, new RepositoryCallback<Admin>() {
            @Override
            public void onSuccess(Admin admin) {
                LoginResult result = new LoginResult();
                result.setAdmin(admin);
                result.setUserType(UserType.ADMIN);
                result.setUserId(admin.getId());

                // Lưu thông tin đăng nhập - lưu cả identityId để có thể tìm kiếm theo cả hai cách
                authService.saveAuthInfo(admin.getId(), "admin");
                
                // Đảm bảo SharedPreferencesHelper cũng lưu cùng một ID
                new com.example.clothingshop.data.local.SharedPreferencesHelper(authService.getContext())
                    .saveUserInfo(admin.getId(), UserType.ADMIN);
                
                callback.onSuccess(result);
            }

            @Override
            public void onError(String message) {
                callback.onError("Không thể lấy thông tin quản trị viên: " + message);
            }
        });
    }

    /**
     * Callback cho UseCase
     */
    public interface UseCaseCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }
    
    /**
     * Callback cho ViewModel
     */
    public interface LoginCallback {
        void onSuccess(LoginResult result);
        void onError(String message);
    }
} 